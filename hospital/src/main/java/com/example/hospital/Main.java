package com.example.hospital;

import com.example.hospital.config.DatabaseConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        DatabaseConfig.testConnection();
        System.out.println("Starting Hospital Management System...");

        Parent root = FXMLLoader.load(getClass().getResource("views/login.fxml"));

        primaryStage.setTitle("Hospital Management System - Login");

        Scene scene = new Scene(root, 600, 800);
        primaryStage.setScene(scene);

        try {
            primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/com/example/hospital/images/hospital-icon.png")));
        } catch (Exception e) {
            System.out.println("Icon not found, using default window icon");
        }

        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void openSignupWindow() {
        try {
            Stage signupStage = new Stage();
            Parent root = FXMLLoader.load(Main.class.getResource("views/signup.fxml"));

            Scene scene = new Scene(root, 900, 1000);
            signupStage.setScene(scene);
            signupStage.setTitle("Hospital Management System - Sign Up");
            signupStage.setResizable(true);
            signupStage.centerOnScreen();

            try {
                signupStage.getIcons().add(new Image(Main.class.getResourceAsStream("/com/example/hospital/images/hospital-icon.png")));
            } catch (Exception e) {
                System.out.println("Icon not found");
            }

            signupStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        System.out.println("Shutting down application...");
        DatabaseConfig.shutdown();
        System.out.println("Application stopped gracefully");
    }

    public static void main(String[] args) {
        launch(args);
    }
}