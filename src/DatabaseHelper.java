import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/gadgetlend_db";
        String username = "root";
        String password = "";
        return DriverManager.getConnection(url, username, password);
    }
}