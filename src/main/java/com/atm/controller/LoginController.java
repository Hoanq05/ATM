package com.atm.controller;

import com.atm.Main;
import com.atm.exception.AuthenticationException;
import com.atm.model.Account;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField txtAccountNumber;

    @FXML
    private PasswordField txtPin;

    @FXML
    private Label lblError;

    @FXML
    private Button btnLogin;

    // Track which field was focused last so virtual keypad typing goes there
    private TextInputControl activeField;

    @FXML
    public void initialize() {
        // Default active field is account number
        activeField = txtAccountNumber;

        // Set listeners to track focus
        txtAccountNumber.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) activeField = txtAccountNumber;
        });

        txtPin.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) activeField = txtPin;
        });

        lblError.setText("");
    }

    @FXML
    void handleKeypadPress(ActionEvent event) {
        if (activeField == null) return;
        
        Button sourceButton = (Button) event.getSource();
        String number = sourceButton.getText();
        
        // Validation: Account number is max 10 digits, PIN is max 6 digits
        if (activeField == txtAccountNumber && txtAccountNumber.getText().length() >= 10) {
            return; 
        }
        if (activeField == txtPin && txtPin.getText().length() >= 6) {
            return;
        }
        
        activeField.appendText(number);
    }

    @FXML
    void handleClear(ActionEvent event) {
        if (activeField != null) {
            activeField.setText("");
        }
    }

    @FXML
    void handleCancel(ActionEvent event) {
        txtAccountNumber.setText("");
        txtPin.setText("");
        lblError.setText("");
        activeField = txtAccountNumber;
        txtAccountNumber.requestFocus();
    }

    @FXML
    void handleLogin(ActionEvent event) {
        String accountNumber = txtAccountNumber.getText().trim();
        String pin = txtPin.getText().trim();

        if (accountNumber.isEmpty() || pin.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ số tài khoản và mã PIN.");
            return;
        }

        try {
            // Authenticate through the main service instance
            Account acc = Main.getAtmService().login(accountNumber, pin);
            lblError.setText("");
            
            // Switch scene to dashboard
            Main.showDashboard();
        } catch (AuthenticationException e) {
            lblError.setText(e.getMessage());
        } catch (IOException e) {
            lblError.setText("Lỗi tải màn hình hệ thống: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            lblError.setText("Đã xảy ra lỗi không xác định.");
            e.printStackTrace();
        }
    }
}
