package banking;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.*;

public class BankManagement {

    static Connection con = DBConnection.getConnection();

    // ================= CREATE ACCOUNT =================
    public static boolean createAccount(String name, int passCode) {
        if (name.isEmpty() || passCode == 0) {
            System.out.println("All fields are required!");
            return false;
        }

        try {
            String sql = "INSERT INTO customer(cname, balance, pass_code) VALUES (?, 1000, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, passCode);

            int rows = ps.executeUpdate();
            if (rows == 1) {
                System.out.println("Account created successfully!");
                return true;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Username already exists!");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================= LOGIN =================
    public static boolean loginAccount(String name, int passCode) {

        try {
            String sql = "SELECT * FROM customer WHERE cname = ? AND pass_code = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, passCode);

            ResultSet rs = ps.executeQuery();
            BufferedReader sc = new BufferedReader(new InputStreamReader(System.in));

            if (rs.next()) {
                int senderAc = rs.getInt("ac_no");

                while (true) {
                    System.out.println("\nHello, " + rs.getString("cname"));
                    System.out.println("1) Transfer Money");
                    System.out.println("2) View Balance");
                    System.out.println("3) Deposit Money");
                    System.out.println("4) Withdraw Money");
                    System.out.println("5) Logout");

                    System.out.print("Enter Choice: ");
                    int ch = Integer.parseInt(sc.readLine());

                    switch (ch) {

                        case 1 -> {
                            System.out.print("Enter Receiver A/c No: ");
                            int receiverAc = Integer.parseInt(sc.readLine());
                            System.out.print("Enter Amount: ");
                            int amt = Integer.parseInt(sc.readLine());

                            if (transferMoney(senderAc, receiverAc, amt))
                                System.out.println("Transaction successful!");
                            else
                                System.out.println("Transaction failed!");
                        }

                        case 2 -> getBalance(senderAc);

                        case 3 -> {
                            System.out.print("Enter Amount to Deposit: ");
                            int amt = Integer.parseInt(sc.readLine());
                            depositMoney(senderAc, amt);
                        }

                        case 4 -> {
                            System.out.print("Enter Amount to Withdraw: ");
                            int amt = Integer.parseInt(sc.readLine());
                            withdrawMoney(senderAc, amt);
                        }

                        case 5 -> {
                            System.out.println("Logged out successfully!");
                            return true;
                        }

                        default -> System.out.println("Invalid choice!");
                    }
                }
            } else {
                System.out.println("Invalid username or password!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================= VIEW BALANCE =================
    public static void getBalance(int acNo) {
        try {
            String sql = "SELECT * FROM customer WHERE ac_no = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, acNo);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n---------------------------------");
                System.out.println("Account No : " + rs.getInt("ac_no"));
                System.out.println("Name       : " + rs.getString("cname"));
                System.out.println("Balance    : " + rs.getInt("balance"));
                System.out.println("---------------------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= TRANSFER MONEY =================
    public static boolean transferMoney(int sender, int receiver, int amount) {

        if (amount <= 0) return false;

        try {
            con.setAutoCommit(false);

            String check = "SELECT balance FROM customer WHERE ac_no = ?";
            PreparedStatement psCheck = con.prepareStatement(check);
            psCheck.setInt(1, sender);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                int balance = rs.getInt("balance");
                if (balance < amount) {
                    System.out.println("Insufficient Balance!");
                    return false;
                }
            }

            PreparedStatement debit = con.prepareStatement(
                    "UPDATE customer SET balance = balance - ? WHERE ac_no = ?");
            debit.setInt(1, amount);
            debit.setInt(2, sender);
            debit.executeUpdate();

            PreparedStatement credit = con.prepareStatement(
                    "UPDATE customer SET balance = balance + ? WHERE ac_no = ?");
            credit.setInt(1, amount);
            credit.setInt(2, receiver);
            credit.executeUpdate();

            con.commit();
            con.setAutoCommit(true);
            return true;

        } catch (Exception e) {
            try {
                con.rollback();
                con.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }

    // ================= DEPOSIT =================
    public static boolean depositMoney(int acNo, int amount) {

        if (amount <= 0) return false;

        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE customer SET balance = balance + ? WHERE ac_no = ?");
            ps.setInt(1, amount);
            ps.setInt(2, acNo);

            int rows = ps.executeUpdate();
            if (rows == 1) {
                System.out.println("Deposit successful!");
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================= WITHDRAW =================
    public static boolean withdrawMoney(int acNo, int amount) {

        if (amount <= 0) return false;

        try {
            con.setAutoCommit(false);

            PreparedStatement psCheck = con.prepareStatement(
                    "SELECT balance FROM customer WHERE ac_no = ?");
            psCheck.setInt(1, acNo);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                int balance = rs.getInt("balance");

                if (balance < amount) {
                    System.out.println("Insufficient Balance!");
                    return false;
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE customer SET balance = balance - ? WHERE ac_no = ?");
                ps.setInt(1, amount);
                ps.setInt(2, acNo);
                ps.executeUpdate();

                con.commit();
                con.setAutoCommit(true);
                System.out.println("Withdrawal successful!");
                return true;
            }

        } catch (Exception e) {
            try {
                con.rollback();
                con.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }
}