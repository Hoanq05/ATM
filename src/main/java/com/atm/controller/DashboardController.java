package com.atm.controller;

import com.atm.Main;
import com.atm.exception.*;
import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.service.FileDatabase;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML private Label lblCardNumber;
    @FXML private Label lblCardName;

    // Navigation buttons
    @FXML private Button btnNavBalance;
    @FXML private Button btnNavWithdraw;
    @FXML private Button btnNavTransfer;
    @FXML private Button btnNavHistory;
    @FXML private Button btnLogout;

    // Content Panels
    @FXML private VBox paneBalance;
    @FXML private VBox paneWithdraw;
    @FXML private VBox paneTransfer;
    @FXML private VBox paneHistory;
    @FXML private VBox paneReceipt;

    // Balance view elements
    @FXML private Label lblBalanceAmount;
    @FXML private Button btnToggleBalance;
    private boolean isBalanceVisible = true;
    private double balanceValue = 0.0;

    // Withdraw view elements
    @FXML private TextField txtWithdrawAmount;
    @FXML private Label lblWithdrawError;
    @FXML private Label lblWithdrawSuccess;

    // Transfer view elements
    @FXML private TextField txtRecipientAcc;
    @FXML private Label lblRecipientName;
    @FXML private TextField txtTransferAmount;
    @FXML private TextField txtTransferDesc;
    @FXML private Label lblTransferError;
    @FXML private Label lblTransferSuccess;

    // History view elements
    @FXML private TableView<Transaction> tblHistory;
    @FXML private TableColumn<Transaction, String> colTime;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colDetails;
    @FXML private TableColumn<Transaction, String> colDesc;

    @FXML private Button btnFilterAll;
    @FXML private Button btnFilterWithdraw;
    @FXML private Button btnFilterTransfer;

    // Receipt view elements
    @FXML private TextArea txtReceiptContent;

    private final DecimalFormat formatter = new DecimalFormat("#,###");

    @FXML
    public void initialize() {
        // Load account info onto card UI
        Account acc = Main.getAtmService().getCurrentAccount();
        if (acc != null) {
            String accNum = acc.getAccountNumber();
            // Mask card number: "•••• •••• •••• 9012"
            String masked = "•••• •••• •••• " + (accNum.length() > 4 ? accNum.substring(accNum.length() - 4) : accNum);
            lblCardNumber.setText(masked);
            lblCardName.setText(acc.getFullName().toUpperCase());
            balanceValue = acc.getBalance();
            updateBalanceDisplay();
        }

        // Initialize TableView columns
        colTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTimestamp()));
        
        colType.setCellValueFactory(cellData -> {
            String type = cellData.getValue().getType();
            if ("WITHDRAW".equals(type)) return new SimpleStringProperty("Rút tiền");
            if ("TRANSFER".equals(type)) {
                String sender = cellData.getValue().getFromAccount();
                String myAcc = Main.getAtmService().getCurrentAccount().getAccountNumber();
                return new SimpleStringProperty(myAcc.equals(sender) ? "Chuyển tiền" : "Nhận tiền");
            }
            return new SimpleStringProperty(type);
        });
        
        colAmount.setCellValueFactory(cellData -> {
            double amt = cellData.getValue().getAmount();
            String prefix = "";
            String type = cellData.getValue().getType();
            if ("WITHDRAW".equals(type)) {
                prefix = "-";
            } else if ("TRANSFER".equals(type)) {
                String sender = cellData.getValue().getFromAccount();
                String myAcc = Main.getAtmService().getCurrentAccount().getAccountNumber();
                prefix = myAcc.equals(sender) ? "-" : "+";
            }
            return new SimpleStringProperty(prefix + formatter.format(amt));
        });
        
        colDetails.setCellValueFactory(cellData -> {
            Transaction t = cellData.getValue();
            String myAcc = Main.getAtmService().getCurrentAccount().getAccountNumber();
            if ("WITHDRAW".equals(t.getType())) {
                return new SimpleStringProperty("ATM");
            } else {
                if (myAcc.equals(t.getFromAccount())) {
                    return new SimpleStringProperty("Đến: " + t.getToAccount());
                } else {
                    return new SimpleStringProperty("Từ: " + t.getFromAccount());
                }
            }
        });
        
        colDesc.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDescription()));

        // Apply clean styling for TableView rows depending on debit/credit
        colAmount.setCellFactory(column -> new TableCell<Transaction, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.startsWith("-")) {
                        setStyle("-fx-text-fill: #ff4757; -fx-font-weight: bold;"); // Red for deduct
                    } else {
                        setStyle("-fx-text-fill: #2ed573; -fx-font-weight: bold;"); // Green for credit
                    }
                }
            }
        });

        // Set default panel
        showBalancePanel();
    }

    // --- PANEL NAVIGATION ---
    private void hideAllPanels() {
        paneBalance.setVisible(false);
        paneWithdraw.setVisible(false);
        paneTransfer.setVisible(false);
        paneHistory.setVisible(false);
        paneReceipt.setVisible(false);

        // Reset active nav button styling
        btnNavBalance.getStyleClass().remove("nav-button-active");
        btnNavWithdraw.getStyleClass().remove("nav-button-active");
        btnNavTransfer.getStyleClass().remove("nav-button-active");
        btnNavHistory.getStyleClass().remove("nav-button-active");
    }

    private void setActiveNavButton(Button activeBtn) {
        activeBtn.getStyleClass().add("nav-button-active");
    }

    @FXML
    void showBalancePanel() {
        hideAllPanels();
        setActiveNavButton(btnNavBalance);
        paneBalance.setVisible(true);

        // Update balance value in real-time
        try {
            balanceValue = Main.getAtmService().getBalance();
            updateBalanceDisplay();
        } catch (ATMException e) {
            showAlert("Lỗi", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void showWithdrawPanel() {
        hideAllPanels();
        setActiveNavButton(btnNavWithdraw);
        paneWithdraw.setVisible(true);
        
        // Reset fields
        txtWithdrawAmount.clear();
        lblWithdrawError.setText("");
        lblWithdrawSuccess.setText("");
    }

    @FXML
    void showTransferPanel() {
        hideAllPanels();
        setActiveNavButton(btnNavTransfer);
        paneTransfer.setVisible(true);

        // Reset fields
        txtRecipientAcc.clear();
        lblRecipientName.setText("Tên người nhận: (Vui lòng nhập và kiểm tra)");
        txtTransferAmount.clear();
        txtTransferDesc.clear();
        lblTransferError.setText("");
        lblTransferSuccess.setText("");
    }

    @FXML
    void showHistoryPanel() {
        hideAllPanels();
        setActiveNavButton(btnNavHistory);
        paneHistory.setVisible(true);
        loadHistoryTable("ALL");
    }

    // --- BALANCE ACTIONS ---
    @FXML
    void toggleBalanceVisibility() {
        isBalanceVisible = !isBalanceVisible;
        updateBalanceDisplay();
        if (isBalanceVisible) {
            btnToggleBalance.setText("👁️ Ẩn số dư");
        } else {
            btnToggleBalance.setText("👁️ Xem số dư");
        }
    }

    private void updateBalanceDisplay() {
        if (isBalanceVisible) {
            lblBalanceAmount.setText(formatter.format(balanceValue));
        } else {
            lblBalanceAmount.setText("*,***,***");
        }
    }

    // --- WITHDRAW ACTIONS ---
    @FXML
    void handleFastWithdraw(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String text = btn.getText().replace("đ", "").replace(",", "");
        try {
            double amount = Double.parseDouble(text);
            executeWithdrawal(amount);
        } catch (NumberFormatException e) {
            lblWithdrawError.setText("Số tiền không hợp lệ.");
        }
    }

    @FXML
    void handleCustomWithdraw() {
        lblWithdrawError.setText("");
        lblWithdrawSuccess.setText("");
        String text = txtWithdrawAmount.getText().trim();
        if (text.isEmpty()) {
            lblWithdrawError.setText("Vui lòng nhập số tiền cần rút.");
            return;
        }

        try {
            double amount = Double.parseDouble(text);
            executeWithdrawal(amount);
        } catch (NumberFormatException e) {
            lblWithdrawError.setText("Số tiền phải là một con số nguyên hợp lệ.");
        }
    }

    private void executeWithdrawal(double amount) {
        try {
            Transaction trans = Main.getAtmService().withdraw(amount);
            balanceValue = Main.getAtmService().getCurrentAccount().getBalance();
            
            lblWithdrawSuccess.setText("Rút tiền thành công!");
            txtWithdrawAmount.clear();
            
            // Show print slip
            showReceipt(trans);
        } catch (ATMException e) {
            lblWithdrawError.setText(e.getMessage());
        }
    }

    // --- TRANSFER ACTIONS ---
    @FXML
    void checkRecipientAccount() {
        lblTransferError.setText("");
        String recAcc = txtRecipientAcc.getText().trim();
        if (recAcc.isEmpty()) {
            lblTransferError.setText("Vui lòng nhập số tài khoản nhận.");
            return;
        }

        if (recAcc.equals(Main.getAtmService().getCurrentAccount().getAccountNumber())) {
            lblTransferError.setText("Không thể chuyển khoản tới chính tài khoản của bạn.");
            return;
        }

        // Search recipient in database
        FileDatabase db = new FileDatabase();
        Map<String, Account> accounts = db.loadAccounts();
        Account recipient = accounts.get(recAcc);

        if (recipient == null) {
            lblRecipientName.setText("Tên người nhận: KHÔNG TÌM THẤY");
            lblTransferError.setText("Số tài khoản nhận không tồn tại trên hệ thống.");
        } else {
            lblRecipientName.setText("Tên người nhận: " + recipient.getFullName().toUpperCase());
        }
    }

    @FXML
    void handleTransfer() {
        lblTransferError.setText("");
        lblTransferSuccess.setText("");
        
        String recAcc = txtRecipientAcc.getText().trim();
        String amountText = txtTransferAmount.getText().trim();
        String description = txtTransferDesc.getText().trim();

        if (recAcc.isEmpty() || amountText.isEmpty()) {
            lblTransferError.setText("Vui lòng nhập số tài khoản nhận và số tiền.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);
            Transaction trans = Main.getAtmService().transfer(recAcc, amount, description);
            
            balanceValue = Main.getAtmService().getCurrentAccount().getBalance();
            lblTransferSuccess.setText("Chuyển khoản thành công!");
            
            // Clear inputs
            txtRecipientAcc.clear();
            lblRecipientName.setText("Tên người nhận: (Vui lòng nhập và kiểm tra)");
            txtTransferAmount.clear();
            txtTransferDesc.clear();

            // Display receipt
            showReceipt(trans);
        } catch (NumberFormatException e) {
            lblTransferError.setText("Số tiền chuyển phải là một số nguyên hợp lệ.");
        } catch (ATMException e) {
            lblTransferError.setText(e.getMessage());
        }
    }

    // --- TRANSACTION HISTORY FILTERS ---
    private void loadHistoryTable(String filterType) {
        try {
            List<Transaction> list = Main.getAtmService().getTransactionHistory();
            if ("WITHDRAW".equalsIgnoreCase(filterType)) {
                list = list.stream().filter(t -> "WITHDRAW".equals(t.getType())).collect(Collectors.toList());
            } else if ("TRANSFER".equalsIgnoreCase(filterType)) {
                list = list.stream().filter(t -> "TRANSFER".equals(t.getType())).collect(Collectors.toList());
            }

            ObservableList<Transaction> obList = FXCollections.observableArrayList(list);
            tblHistory.setItems(obList);
        } catch (ATMException e) {
            showAlert("Lỗi", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void handleFilterAll() {
        setFilterButtonActive(btnFilterAll);
        loadHistoryTable("ALL");
    }

    @FXML
    void handleFilterWithdraw() {
        setFilterButtonActive(btnFilterWithdraw);
        loadHistoryTable("WITHDRAW");
    }

    @FXML
    void handleFilterTransfer() {
        setFilterButtonActive(btnFilterTransfer);
        loadHistoryTable("TRANSFER");
    }

    private void setFilterButtonActive(Button activeBtn) {
        btnFilterAll.getStyleClass().remove("filter-btn-active");
        btnFilterWithdraw.getStyleClass().remove("filter-btn-active");
        btnFilterTransfer.getStyleClass().remove("filter-btn-active");
        
        activeBtn.getStyleClass().add("filter-btn-active");
    }

    // --- RECEIPT SYSTEM ---
    private void showReceipt(Transaction trans) {
        hideAllPanels();
        paneReceipt.setVisible(true);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("MÃ GD:      %s\n", trans.getId()));
        sb.append(String.format("THỜI GIAN:  %s\n", trans.getTimestamp()));
        
        if ("WITHDRAW".equals(trans.getType())) {
            sb.append("LOẠI GD:    RÚT TIỀN MẶT\n");
            sb.append(String.format("TÀI KHOẢN:  %s\n", trans.getFromAccount()));
            sb.append(String.format("SỐ TIỀN:    -%s VNĐ\n", formatter.format(trans.getAmount())));
        } else {
            sb.append("LOẠI GD:    CHUYỂN KHOẢN NỘI BỘ\n");
            sb.append(String.format("NGUỒN:      %s\n", trans.getFromAccount()));
            sb.append(String.format("ĐÍCH:       %s\n", trans.getToAccount()));
            sb.append(String.format("SỐ TIỀN:    -%s VNĐ\n", formatter.format(trans.getAmount())));
            sb.append(String.format("NỘI DUNG:   %s\n", trans.getDescription()));
        }
        
        // Add new balance info
        sb.append(String.format("SỐ DƯ MỚI:  %s VNĐ\n", formatter.format(balanceValue)));
        
        txtReceiptContent.setText(sb.toString());
    }

    @FXML
    void printReceiptMock() {
        showAlert("In biên lai", "Biên lai đang được xử lý in từ máy in nhiệt cây ATM...", Alert.AlertType.INFORMATION);
    }

    @FXML
    void closeReceipt() {
        showBalancePanel();
    }

    // --- LOGOUT & GENERAL ---
    @FXML
    void handleLogout() {
        Main.getAtmService().logout();
        try {
            Main.showLogin();
        } catch (IOException e) {
            showAlert("Lỗi", "Không thể quay lại màn hình đăng nhập.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
