package database;

// Imports the JDBC type used for a database connection.
import java.sql.Connection;
// Imports the class that creates JDBC connections.
import java.sql.DriverManager;
// Imports the JDBC error type.
import java.sql.SQLException;

// Creates connections to the MySQL database.
// It keeps the database URL and login settings in one place.
public class DBConnection {
    // Stores the URL of the local MySQL database.
    private static final String URL = "jdbc:mysql://localhost:3306/freelance_db";
    // Stores the MySQL username.
    private static final String USER = "root";
    // Stores the MySQL password; change this placeholder to your password.
    private static final String PASSWORD = "1234";

    // Opens and returns a new connection to the database.
    public static Connection getConnection() throws SQLException {
        // Uses the database details to create a JDBC connection.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
