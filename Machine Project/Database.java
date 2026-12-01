import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database{

    // Format: jdbc:mysql://<host>:<port>/<database_name>
    private static String url = "jdbc:mysql://localhost:3306/vehicleblocktracker";
    private static String username = "root"; 
    private static String password = "Miggy328#@*!";

    public static Connection connectDB() {
        // Modern JDBC automatically registers the driver if it's on the classpath
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            return connection;
        } catch (SQLException e) {
            System.err.println("Connection failed!");
            e.printStackTrace();
        }
        return null;
    }
}
