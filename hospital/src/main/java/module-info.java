module com.example.hospital {
        requires javafx.controls;
        requires javafx.fxml;
        requires java.sql;
    requires commons.dbcp2; // if your database uses JDBC

        opens com.example.hospital.controllers to javafx.fxml;
        exports com.example.hospital;
}

