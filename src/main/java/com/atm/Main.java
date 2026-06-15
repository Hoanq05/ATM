package com.atm;

import com.atm.service.ATMService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static Stage primaryStage;
    private static ATMService atmService;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        atmService = new ATMService();
        
        // Disable resize to keep ATM terminal layout consistent
        primaryStage.setResizable(false);
        
        showLogin();
        primaryStage.show();
    }

    public static ATMService getAtmService() {
        return atmService;
    }

    public static void showLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/atm/view/login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 900, 600);
        
        primaryStage.setTitle("Đăng nhập ATM - Ngân hàng Số");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void showDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/atm/view/dashboard.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1000, 650);
        
        primaryStage.setTitle("Hệ thống giao dịch ATM - Ngân hàng Số");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
