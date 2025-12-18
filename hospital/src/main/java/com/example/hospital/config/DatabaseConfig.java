package com.example.hospital.config;

import java.sql.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/health_management_system";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final int POOL_SIZE = 10;
    private static BlockingQueue<Connection> connectionPool;

    static {
        initializeConnectionPool();
        initializeDatabase();
        upgradeDatabaseTables();
    }

    private static void initializeConnectionPool() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connectionPool = new ArrayBlockingQueue<>(POOL_SIZE);

            for (int i = 0; i < POOL_SIZE; i++) {
                Connection conn = createNewConnection();
                if (conn != null) {
                    connectionPool.offer(conn);
                }
            }

            System.out.println("✓ Connection pool initialized with " + connectionPool.size() + " connections");
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("✗ Failed to initialize connection pool: " + e.getMessage());
        }
    }

    private static Connection createNewConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            conn.setAutoCommit(true);
            return conn;
        } catch (SQLException e) {
            System.err.println("✗ Failed to create new connection: " + e.getMessage());
            throw e;
        }
    }

    private static void upgradeDatabaseTables() {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = createConnectionDirectly();
            if (conn == null) {
                System.err.println("✗ Cannot connect to database for upgrade");
                return;
            }

            stmt = conn.createStatement();

            stmt.executeUpdate("USE health_management_system");

            System.out.println("Checking and upgrading database tables...");

            if (tableExists(stmt, "users")) {

                addColumnIfNotExists(stmt, "users", "email", "VARCHAR(100)");
                addColumnIfNotExists(stmt, "users", "full_name", "VARCHAR(100)");
                addColumnIfNotExists(stmt, "users", "phone", "VARCHAR(20)");
                addColumnIfNotExists(stmt, "users", "address", "TEXT");
                addColumnIfNotExists(stmt, "users", "gender", "VARCHAR(10)");
                addColumnIfNotExists(stmt, "users", "date_of_birth", "DATE");
                addColumnIfNotExists(stmt, "users", "registration_date", "TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
                addColumnIfNotExists(stmt, "users", "last_login", "TIMESTAMP NULL");
                addColumnIfNotExists(stmt, "users", "is_active", "BOOLEAN DEFAULT TRUE");
                addColumnIfNotExists(stmt, "users", "profile_picture", "VARCHAR(255)");

                try {
                    stmt.execute("ALTER TABLE users ADD UNIQUE (email)");
                } catch (SQLException e) {
                }
            }

            checkAndCreateTables(stmt);

            System.out.println("✓ Database upgrade completed successfully");

        } catch (SQLException e) {
            System.err.println("✗ Error upgrading database: " + e.getMessage());
        } finally {
            closeResources(stmt, conn);
        }
    }

    private static boolean tableExists(Statement stmt, String tableName) throws SQLException {
        String query = "SHOW TABLES LIKE '" + tableName + "'";
        ResultSet rs = stmt.executeQuery(query);
        boolean exists = rs.next();
        rs.close();
        return exists;
    }

    private static void addColumnIfNotExists(Statement stmt, String table, String column, String definition) throws SQLException {
        try {
            String query = "SHOW COLUMNS FROM " + table + " LIKE '" + column + "'";
            ResultSet rs = stmt.executeQuery(query);
            if (!rs.next()) {
                String alterQuery = "ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition;
                stmt.executeUpdate(alterQuery);
                System.out.println("  ✓ Added column '" + column + "' to table '" + table + "'");
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("  ✗ Error checking/adding column " + column + ": " + e.getMessage());
        }
    }

    private static void checkAndCreateTables(Statement stmt) throws SQLException {
        String createUsersTable =
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT," +
                        "username VARCHAR(50) UNIQUE NOT NULL," +
                        "password VARCHAR(255) NOT NULL," +
                        "email VARCHAR(100) UNIQUE NOT NULL," +
                        "role VARCHAR(20) DEFAULT 'PATIENT'," +
                        "full_name VARCHAR(100) NOT NULL," +
                        "phone VARCHAR(20)," +
                        "address TEXT," +
                        "gender VARCHAR(10)," +
                        "date_of_birth DATE," +
                        "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "last_login TIMESTAMP NULL," +
                        "is_active BOOLEAN DEFAULT TRUE," +
                        "profile_picture VARCHAR(255))";
        stmt.executeUpdate(createUsersTable);

        String[] createTables = {
                "CREATE TABLE IF NOT EXISTS patients (" +
                        "patient_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "user_id INT UNIQUE," +
                        "first_name VARCHAR(50) NOT NULL," +
                        "last_name VARCHAR(50) NOT NULL," +
                        "gender VARCHAR(10) NOT NULL," +
                        "date_of_birth DATE NOT NULL," +
                        "phone VARCHAR(20) NOT NULL," +
                        "email VARCHAR(100)," +
                        "address TEXT," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

                "CREATE TABLE IF NOT EXISTS doctors (" +
                        "doctor_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "user_id INT UNIQUE," +
                        "first_name VARCHAR(50) NOT NULL," +
                        "last_name VARCHAR(50) NOT NULL," +
                        "specialization VARCHAR(100)," +
                        "phone VARCHAR(20)," +
                        "email VARCHAR(100)," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

                "CREATE TABLE IF NOT EXISTS appointments (" +
                        "appointment_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "patient_id INT," +
                        "doctor_id INT," +
                        "appointment_date DATE," +
                        "appointment_time TIME," +
                        "reason TEXT," +
                        "status VARCHAR(20) DEFAULT 'SCHEDULED'," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

                "CREATE TABLE IF NOT EXISTS medicines (" +
                        "medicine_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "medicine_name VARCHAR(100) NOT NULL," +
                        "quantity INT DEFAULT 0," +
                        "unit_price DECIMAL(10,2)," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
        };

        for (String query : createTables) {
            try {
                stmt.executeUpdate(query);
            } catch (SQLException e) {
                System.err.println("Error creating table: " + e.getMessage());
            }
        }
    }

    public static Connection getConnection() {
        if (connectionPool == null || connectionPool.isEmpty()) {
            return createConnectionDirectly();
        }

        try {
            Connection conn = connectionPool.poll(5000, java.util.concurrent.TimeUnit.MILLISECONDS);
            if (conn == null) {
                return createConnectionDirectly();
            }

            if (conn.isClosed() || !conn.isValid(2)) {
                closeConnection(conn);
                return createConnectionDirectly();
            }

            return conn;
        } catch (Exception e) {
            return createConnectionDirectly();
        }
    }

    private static Connection createConnectionDirectly() {
        try {
            return createNewConnection();
        } catch (SQLException e) {
            System.err.println("✗ Cannot create database connection. Please check if MySQL is running.");
            return null;
        }
    }

    public static void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed() && connectionPool != null && connectionPool.remainingCapacity() > 0) {
                    if (conn.isValid(2)) {
                        connectionPool.offer(conn);
                    } else {
                        closeConnection(conn);
                    }
                } else {
                    closeConnection(conn);
                }
            } catch (SQLException e) {
                closeConnection(conn);
            }
        }
    }

    private static void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {

        }
    }

    private static void initializeDatabase() {
        Connection connection = null;
        Statement stmt = null;

        try {
            connection = createConnectionDirectly();
            if (connection == null) {
                System.err.println("✗ Cannot connect to database. Please ensure MySQL is running.");
                return;
            }

            stmt = connection.createStatement();

            try {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS health_management_system");
                System.out.println("✓ Database checked/created successfully");
            } catch (SQLException e) {
                System.err.println("Note: " + e.getMessage());
            }

            stmt.executeUpdate("USE health_management_system");

            System.out.println("✓ Database initialization completed");

        } catch (SQLException e) {
            System.err.println("✗ Database initialization failed: " + e.getMessage());
        } finally {
            closeResources(stmt, connection);
        }
    }

    public static void closeResources(Statement stmt, Connection conn) {
        try {
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException e) {

        }
        releaseConnection(conn);
    }

    public static void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {

        }
        closeResources(stmt, conn);
    }

    public static boolean isConnectionValid(Connection conn) {
        if (conn == null) return false;
        try {
            return !conn.isClosed() && conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    public static void shutdown() {
        if (connectionPool != null) {
            for (Connection conn : connectionPool) {
                closeConnection(conn);
            }
            connectionPool.clear();
            System.out.println("✓ Database connections closed");
        }
    }

    public static String getPoolStats() {
        if (connectionPool == null) return "Connection pool not initialized";
        return String.format("Pool size: %d, Available: %d", POOL_SIZE, connectionPool.size());
    }

    public static boolean testConnection() {
        System.out.println("Testing database connection...");
        try (Connection conn = createConnectionDirectly()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✓ Database connection successful");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed: " + e.getMessage());
            System.err.println("Please ensure:");
            System.err.println("1. MySQL is installed and running");
            System.err.println("2. Database 'health_management_system' exists");
            System.err.println("3. Username: root, Password: (empty)");
        }
        return false;
    }

    public static void resetDatabase() {
        System.out.println("⚠  WARNING: Resetting entire database...");
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = createConnectionDirectly();
            if (conn == null) return;

            stmt = conn.createStatement();
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");

            // Drop all tables
            String[] tables = {"appointments", "medicines", "patients", "doctors", "users"};
            for (String table : tables) {
                try {
                    stmt.execute("DROP TABLE IF EXISTS " + table);
                } catch (SQLException e) {
                    // Ignore
                }
            }

            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");

            System.out.println("✓ Database reset complete");

            // Reinitialize
            initializeDatabase();
            upgradeDatabaseTables();

        } catch (SQLException e) {
            System.err.println("✗ Error resetting database: " + e.getMessage());
        } finally {
            closeResources(stmt, conn);
        }
    }
}