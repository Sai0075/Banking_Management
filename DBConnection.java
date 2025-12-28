import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() throws Exception {
        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "YOUR_MYSQL_PASSWORD"; // change this

        return DriverManager.getConnection(url, user, password);
    }
}
