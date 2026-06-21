package com.ecopickup;

import com.ecopickup.util.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // This triggers HikariCP initialization and auto-table verification checks
            DatabaseConnection.getConnection();
            
            // Load main frame
            java.net.URL fxmlUrl = com.ecopickup.util.ResourceLoader.getResource("/fxml/MainLayout.fxml");
            if (fxmlUrl == null) {
                throw new java.io.FileNotFoundException("Gagal menemukan file FXML: /fxml/MainLayout.fxml. Mohon lakukan Rebuilt/Compile project di IntelliJ anda via Maven!");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 1100, 720);
            
            primaryStage.setTitle("EcoPickup — Bank Sampah Logistics System");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.show();
            
        } catch (IOException e) {
            System.err.println("Fatal: Could not load MainLayout FXML!");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Fatal: Database Connection check failed. Make sure MySQL database 'ecopickup_db' exists on localhost:3306");
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        // Shutdown connection pooling safely
        DatabaseConnection.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
