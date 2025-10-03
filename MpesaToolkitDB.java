import java.sql.*;
import java.util.Scanner;

public class MpesaToolkitDB {
    private static final String URL = "jdbc:postgresql://localhost:5432/mpesa_toolkit";
    private static final String USER = "postgres"; // change to your postgres user
    private static final String PASSWORD = "cp7kvt"; // change to your postgres password
    
    private static int loggedInUserId = -1;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        if (!login(scanner)) {
            System.out.println("❌ Invalid phone number or PIN. Exiting...");
            return;
        }

        int choice;
        do {
            System.out.println("\n===== M-PESA TOOLKIT =====");
            System.out.println("1. Send Money");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            choice = scanner.nextInt();

            switch (choice) {
                case 1 -> sendMoney(scanner);
                case 2 -> withdraw(scanner);
                case 3 -> deposit(scanner);
                case 4 -> checkBalance();
                case 5 -> System.out.println("Exiting... Thank you for using M-PESA.");
                default -> System.out.println("Invalid option. Try again.");
            }
        } while (choice != 5);

        scanner.close();
    }

    // ✅ Login Function
    private static boolean login(Scanner scanner) {
        System.out.print("Enter phone number: ");
        String phone = scanner.next();
        System.out.print("Enter PIN: ");
        String pin = scanner.next();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT id FROM users WHERE phone_number = ? AND pin = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, phone);
            stmt.setString(2, pin);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                loggedInUserId = rs.getInt("id");
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ✅ Send Money
    private static void sendMoney(Scanner scanner) {
        System.out.print("Enter recipient phone number: ");
        String phone = scanner.next();
        System.out.print("Enter amount to send: ");
        double amount = scanner.nextDouble();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false); // Start transaction

            // Get sender balance
            PreparedStatement stmt1 = conn.prepareStatement("SELECT balance FROM users WHERE id = ?");
            stmt1.setInt(1, loggedInUserId);
            ResultSet rs1 = stmt1.executeQuery();
            if (!rs1.next()) return;
            double senderBalance = rs1.getDouble("balance");

            if (amount > senderBalance) {
                System.out.println("❌ Insufficient balance.");
                return;
            }

            // Get recipient ID
            PreparedStatement stmt2 = conn.prepareStatement("SELECT id FROM users WHERE phone_number = ?");
            stmt2.setString(1, phone);
            ResultSet rs2 = stmt2.executeQuery();
            if (!rs2.next()) {
                System.out.println("❌ Recipient not found.");
                return;
            }
            int recipientId = rs2.getInt("id");

            // Deduct from sender
            PreparedStatement stmt3 = conn.prepareStatement("UPDATE users SET balance = balance - ? WHERE id = ?");
            stmt3.setDouble(1, amount);
            stmt3.setInt(2, loggedInUserId);
            stmt3.executeUpdate();

            // Add to recipient
            PreparedStatement stmt4 = conn.prepareStatement("UPDATE users SET balance = balance + ? WHERE id = ?");
            stmt4.setDouble(1, amount);
            stmt4.setInt(2, recipientId);
            stmt4.executeUpdate();

            // Record transaction
            PreparedStatement stmt5 = conn.prepareStatement(
                "INSERT INTO transactions (from_user_id, to_user_id, amount, transaction_type) VALUES (?, ?, ?, 'SEND')");
            stmt5.setInt(1, loggedInUserId);
            stmt5.setInt(2, recipientId);
            stmt5.setDouble(3, amount);
            stmt5.executeUpdate();

            conn.commit(); // Commit transaction
            System.out.println("✅ Sent " + amount + " to " + phone);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ Withdraw
    private static void withdraw(Scanner scanner) {
        System.out.print("Enter amount to withdraw: ");
        double amount = scanner.nextDouble();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            PreparedStatement stmt1 = conn.prepareStatement("SELECT balance FROM users WHERE id = ?");
            stmt1.setInt(1, loggedInUserId);
            ResultSet rs = stmt1.executeQuery();

            if (rs.next() && rs.getDouble("balance") >= amount) {
                PreparedStatement stmt2 = conn.prepareStatement("UPDATE users SET balance = balance - ? WHERE id = ?");
                stmt2.setDouble(1, amount);
                stmt2.setInt(2, loggedInUserId);
                stmt2.executeUpdate();

                PreparedStatement stmt3 = conn.prepareStatement(
                    "INSERT INTO transactions (from_user_id, amount, transaction_type) VALUES (?, ?, 'WITHDRAW')");
                stmt3.setInt(1, loggedInUserId);
                stmt3.setDouble(2, amount);
                stmt3.executeUpdate();

                System.out.println("✅ Withdrawn " + amount);
            } else {
                System.out.println("❌ Insufficient balance.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ Deposit
    private static void deposit(Scanner scanner) {
        System.out.print("Enter amount to deposit: ");
        double amount = scanner.nextDouble();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            PreparedStatement stmt = conn.prepareStatement("UPDATE users SET balance = balance + ? WHERE id = ?");
            stmt.setDouble(1, amount);
            stmt.setInt(2, loggedInUserId);
            stmt.executeUpdate();

            PreparedStatement stmt2 = conn.prepareStatement(
                "INSERT INTO transactions (to_user_id, amount, transaction_type) VALUES (?, ?, 'DEPOSIT')");
            stmt2.setInt(1, loggedInUserId);
            stmt2.setDouble(2, amount);
            stmt2.executeUpdate();

            System.out.println("✅ Deposited " + amount);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ✅ Check Balance
    private static void checkBalance() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            PreparedStatement stmt = conn.prepareStatement("SELECT balance FROM users WHERE id = ?");
            stmt.setInt(1, loggedInUserId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("💰 Your balance is: " + rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
