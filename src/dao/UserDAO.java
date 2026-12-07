package dao;

// Imports JDBC classes used to query and update the database.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Imports the class that creates database connections.
import database.DBConnection;
// Imports the checked exception raised when login details are invalid.
import exception.InvalidLoginException;
// Imports the user types returned by login.
import model.Admin;
import model.Client;
import model.Freelancer;
import model.User;

// Reads and writes user records in the database.
// It handles registration and user login operations.
public class UserDAO {
    // Checks whether the users table already contains this email.
    public boolean emailExists(String email) throws SQLException {
        // Selects a matching user ID without loading the full user record.
        String sql = "SELECT user_id FROM users WHERE email = ?";

        // Opens the connection and query resources, closing them automatically.
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Fills the email placeholder in the SQL query.
            statement.setString(1, email);

            // Runs the query and checks whether it returned a row.
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    // Adds a new user and reports whether one row was inserted.
    public boolean registerUser(User user) throws SQLException {
        // Inserts the user's details into the users table.
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?,?,?,?)";

        // Opens the connection and statement, closing them automatically.
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Fills each SQL placeholder with a value from the user object.
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole());

            // Returns true only if the database inserted one row.
            return statement.executeUpdate() == 1;
        }
    }

    // Finds a user by email and password, or reports an invalid login.
    public User login(String email, String password)
            throws SQLException, InvalidLoginException {
        // Looks for a user whose email and password match.
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";

        // Opens the connection and statement, closing them automatically.
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Fills the email and password placeholders.
            statement.setString(1, email);
            statement.setString(2, password);

            // Runs the query and reads the matching user, if one exists.
            try (ResultSet resultSet = statement.executeQuery()) {
                // Stops login when the query returned no matching user.
                if (!resultSet.next()) {
                    throw new InvalidLoginException("Invalid email or password");
                }

                // Reads the user's saved details from the result.
                int userId = resultSet.getInt("user_id");
                String name = resultSet.getString("name");
                String savedEmail = resultSet.getString("email");
                String savedPassword = resultSet.getString("password");
                String role = resultSet.getString("role");

                // Creates the correct user type based on the saved role.
                if ("CLIENT".equals(role)) {
                    return new Client(userId, name, savedEmail, savedPassword);
                } else if ("FREELANCER".equals(role)) {
                    return new Freelancer(userId, name, savedEmail, savedPassword);
                } else if ("ADMIN".equals(role)) {
                    return new Admin(userId, name, savedEmail, savedPassword);
                }

                // Reports a database role that has no matching user class.
                throw new SQLException("Unknown user role: " + role);
            }
        }
    }

    // Returns all users in order of their database IDs.
    public ArrayList<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY user_id";
        ArrayList<User> users = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int userId = resultSet.getInt("user_id");
                String name = resultSet.getString("name");
                String email = resultSet.getString("email");
                String password = resultSet.getString("password");
                String role = resultSet.getString("role");

                // Creates the matching user type for each database row.
                if ("CLIENT".equals(role)) {
                    users.add(new Client(userId, name, email, password));
                } else if ("FREELANCER".equals(role)) {
                    users.add(new Freelancer(userId, name, email, password));
                } else if ("ADMIN".equals(role)) {
                    users.add(new Admin(userId, name, email, password));
                } else {
                    throw new SQLException("Unknown user role: " + role);
                }
            }
        }

        return users;
    }
}
