package com.atm;

import com.atm.exception.ATMException;
import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.service.FileDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("========== BẮT ĐẦU KIỂM THỬ NGHIỆP VỤ ATM ==========\n");

        // 1. Reset dữ liệu kiểm thử
        System.out.println("[1] Reset dữ liệu file accounts.json...");
        FileDatabase db = new FileDatabase();
        Map<String, Account> mockAccounts = new HashMap<>();
        mockAccounts.put("1234567890", new Account("1234567890", "123456", "NGUYEN VAN A", 5000000.0, "active"));
        mockAccounts.put("0987654321", new Account("0987654321", "654321", "TRAN THI B", 10000000.0, "active"));
        mockAccounts.put("1111111111", new Account("1111111111", "111111", "LE VAN C", 200000.0, "locked"));
        db.saveAccounts(mockAccounts);
        
        // Reset transactions
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("data/transactions.json"), "[]");
        } catch (Exception e) {
            System.err.println("Không thể reset transactions.json: " + e.getMessage());
        }

        ATMService service = new ATMService();

        // 2. Kiểm thử đăng nhập
        System.out.println("\n[2] Kiểm thử ĐĂNG NHẬP:");
        
        // Đăng nhập đúng
        try {
            Account acc = service.login("1234567890", "123456");
            System.out.println("   => THÀNH CÔNG: Đăng nhập thành công tài khoản: " + acc.getFullName());
        } catch (Exception e) {
            System.err.println("   => THẤT BẠI: " + e.getMessage());
        }

        // Đăng nhập sai PIN
        try {
            service.login("1234567890", "999999");
            System.err.println("   => THẤT BẠI: Không phát hiện sai PIN!");
        } catch (Exception e) {
            System.out.println("   => THÀNH CÔNG (Ném Exception đúng): " + e.getMessage());
        }

        // Đăng nhập tài khoản bị khóa
        try {
            service.login("1111111111", "111111");
            System.err.println("   => THẤT BẠI: Đăng nhập được vào tài khoản bị khóa!");
        } catch (Exception e) {
            System.out.println("   => THÀNH CÔNG (Ném Exception đúng): " + e.getMessage());
        }

        // 3. Kiểm thử rút tiền
        System.out.println("\n[3] Kiểm thử RÚT TIỀN:");
        try {
            service.login("1234567890", "123456");
            double currentBalance = service.getBalance();
            System.out.println("   Số dư ban đầu: " + currentBalance + " VNĐ");

            // Rút tiền đúng (bội số của 50.000)
            Transaction t1 = service.withdraw(200000);
            System.out.println("   => THÀNH CÔNG: Đã rút 200.000 VNĐ. Số dư mới: " + service.getBalance() + " VNĐ");
            System.out.println("      Mã giao dịch: " + t1.getId());

            // Rút số tiền không phải bội của 50k
            try {
                service.withdraw(125000);
                System.err.println("   => THẤT BẠI: Cho phép rút tiền không phải bội số của 50k!");
            } catch (ATMException e) {
                System.out.println("   => THÀNH CÔNG (Ném Exception đúng): " + e.getMessage());
            }

            // Rút vượt quá số dư
            try {
                service.withdraw(10000000);
                System.err.println("   => THẤT BẠI: Cho phép rút vượt quá số dư!");
            } catch (ATMException e) {
                System.out.println("   => THÀNH CÔNG (Ném Exception đúng): " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("   => Lỗi trong quá trình rút tiền: " + e.getMessage());
        }

        // 4. Kiểm thử chuyển tiền
        System.out.println("\n[4] Kiểm thử CHUYỂN KHOẢN:");
        try {
            service.login("1234567890", "123456");
            double balanceA_before = service.getBalance();
            
            // Lấy số dư tài khoản B trực tiếp từ file
            double balanceB_before = db.loadAccounts().get("0987654321").getBalance();
            System.out.println("   Số dư A trước chuyển: " + balanceA_before + " VNĐ");
            System.out.println("   Số dư B trước nhận:  " + balanceB_before + " VNĐ");

            // Chuyển khoản đúng
            Transaction t2 = service.transfer("0987654321", 1000000, "Nguyen Van A chuyen tien");
            double balanceA_after = service.getBalance();
            double balanceB_after = db.loadAccounts().get("0987654321").getBalance();
            System.out.println("   => THÀNH CÔNG: Đã chuyển 1.000.000 VNĐ.");
            System.out.println("      Số dư A sau chuyển: " + balanceA_after + " VNĐ");
            System.out.println("      Số dư B sau nhận:  " + balanceB_after + " VNĐ");

            // Chuyển khoản tới tài khoản không tồn tại
            try {
                service.transfer("9999999999", 500000, "Chuyen tien");
                System.err.println("   => THẤT BẠI: Cho phép chuyển tới tài khoản không tồn tại!");
            } catch (ATMException e) {
                System.out.println("   => THÀNH CÔNG (Ném Exception đúng): " + e.getMessage());
            }

            // Chuyển khoản tới chính mình
            try {
                service.transfer("1234567890", 500000, "Tu chuyen");
                System.err.println("   => THẤT BẠI: Cho phép chuyển tới chính mình!");
            } catch (ATMException e) {
                System.out.println("   => THÀNH CÔNG (Ném Exception đúng): " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("   => Lỗi trong quá trình chuyển tiền: " + e.getMessage());
        }

        // 5. Kiểm thử lịch sử giao dịch
        System.out.println("\n[5] Kiểm thử LỊCH SỬ GIAO DỊCH:");
        try {
            service.login("1234567890", "123456");
            List<Transaction> history = service.getTransactionHistory();
            System.out.println("   Số lượng giao dịch tìm thấy: " + history.size());
            for (Transaction t : history) {
                System.out.println(String.format("      - [%s] %s %s VNĐ, Nội dung: %s",
                        t.getTimestamp(),
                        t.getType(),
                        t.getAmount(),
                        t.getDescription()));
            }
        } catch (Exception e) {
            System.err.println("   => Lỗi khi xem lịch sử: " + e.getMessage());
        }

        System.out.println("\n========== KẾT THÚC KIỂM THỬ ==========");
    }
}
