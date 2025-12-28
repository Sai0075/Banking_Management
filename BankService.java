import java.sql.*;
import java.util.Scanner;

public class BankService {

    Scanner sc = new Scanner(System.in);

    public void createAccount(int userId) throws Exception {
        System.out.print("Enter Initial Balance: ");
        double balance = sc.nextDouble();

        Connection con = DBConnection.getConnection();
        PreparedStatement ps =
                con.prepareStatement("INSERT INTO accounts(user_id,balance) VALUES (?,?)");

        ps.setInt(1, userId);
        ps.setDouble(2, balance);
        ps.executeUpdate();

        System.out.println("✅ Bank Account Created");
    }

    public void deposit(int accNo) throws Exception {
        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();

        Connection con = DBConnection.getConnection();
        con.prepareStatement(
                "UPDATE accounts SET balance = balance + " + amount + " WHERE acc_no = " + accNo
        ).executeUpdate();

        recordTransaction(accNo, "DEPOSIT", amount);
        System.out.println("✅ Deposit Successful");
    }

    public void withdraw(int accNo) throws Exception {
        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE acc_no = ? AND balance >= ?"
        );

        ps.setDouble(1, amount);
        ps.setInt(2, accNo);
        ps.setDouble(3, amount);

        if (ps.executeUpdate() > 0) {
            recordTransaction(accNo, "WITHDRAW", amount);
            System.out.println("✅ Withdrawal Successful");
        } else {
            System.out.println("❌ Insufficient Balance");
        }
    }

    public void transfer(int fromAcc, int toAcc) throws Exception {
        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();

        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);

        PreparedStatement withdraw =
                con.prepareStatement("UPDATE accounts SET balance=balance-? WHERE acc_no=? AND balance>=?");
        PreparedStatement deposit =
                con.prepareStatement("UPDATE accounts SET balance=balance+? WHERE acc_no=?");

        withdraw.setDouble(1, amount);
        withdraw.setInt(2, fromAcc);
        withdraw.setDouble(3, amount);

        if (withdraw.executeUpdate() > 0) {
            deposit.setDouble(1, amount);
            deposit.setInt(2, toAcc);
            deposit.executeUpdate();

            recordTransaction(fromAcc, "TRANSFER_OUT", amount);
            recordTransaction(toAcc, "TRANSFER_IN", amount);

            con.commit();
            System.out.println("✅ Transfer Successful");
        } else {
            con.rollback();
            System.out.println("❌ Transfer Failed");
        }
    }

    public void viewTransactions(int accNo) throws Exception {
        Connection con = DBConnection.getConnection();
        ResultSet rs = con.createStatement()
                .executeQuery("SELECT * FROM transactions WHERE acc_no=" + accNo);

        System.out.println("\n--- TRANSACTION HISTORY ---");
        while (rs.next()) {
            System.out.println(
                    rs.getString("type") + " | " +
                    rs.getDouble("amount") + " | " +
                    rs.getTimestamp("tx_date")
            );
        }
    }

    private void recordTransaction(int accNo, String type, double amount) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps =
                con.prepareStatement("INSERT INTO transactions(acc_no,type,amount) VALUES (?,?,?)");

        ps.setInt(1, accNo);
        ps.setString(2, type);
        ps.setDouble(3, amount);
        ps.executeUpdate();
    }
}
