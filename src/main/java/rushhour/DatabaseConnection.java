package rushhour;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/rushhour";

    private static final String USER = "postgres";

    public static Connection getConnection() throws SQLException {

        String password = System.getenv("RUSHHOUR_DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            throw new SQLException("Database password is not configured!");
        }

        return DriverManager.getConnection(URL, USER, password);
    }
}
