import java.sql.*;
import java.util.Scanner;

public class AuthService {

    Scanner sc = new Scanner(System.in);

    public void register() throws Exception {
        System.out.print("Enter Username: ");
        String username = sc.next();
        System.out.print("Enter Password: ");
        String password = sc.next();

        Connection con = DBConnection.getConnection();
        PreparedStatement ps =
                con.prepareStatement("INSERT INTO users(username,password) VALUES (?,?)");

        ps.setString(1, username);
        ps.setString(2, password);
        ps.executeUpdate();

        System.out.println("✅ Registration Successful");
    }

    public int login() throws Exception {
        System.out.print("Enter Username: ");
        String username = sc.next();
        System.out.print("Enter Password: ");
        String password = sc.next();

        Connection con = DBConnection.getConnection();
        PreparedStatement ps =
                con.prepareStatement("SELECT user_id FROM users WHERE username=? AND password=?");

        ps.setString(1, username);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("✅ Login Successful");
            return rs.getInt("user_id");
        } else {
            System.out.println("❌ Invalid Credentials");
            return -1;
        }
    }
}
