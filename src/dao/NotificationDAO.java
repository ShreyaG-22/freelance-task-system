package dao;

// Imports JDBC classes used to access the database.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
// Imports a list for returning multiple notifications.
import java.util.ArrayList;
// Imports the notification model and database connection helper.
import database.DBConnection;
import model.Notification;

// Reads and writes notification records in the database.
// It also counts unread notifications and marks them as read.
public class NotificationDAO {
    // Adds a notification for a user.
    public boolean addNotification(int userId, String message) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, message) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, message);
            return statement.executeUpdate() == 1;
        }
    }

    // Returns a user's notifications, newest first.
    public ArrayList<Notification> getNotifications(int userId) throws SQLException {
        String sql = "SELECT * FROM notifications "
                + "WHERE user_id = ? ORDER BY notification_id DESC";
        ArrayList<Notification> notifications = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    notifications.add(new Notification(
                            resultSet.getInt("notification_id"),
                            resultSet.getInt("user_id"),
                            resultSet.getString("message"),
                            resultSet.getBoolean("is_read"),
                            resultSet.getString("created_date")));
                }
            }
        }

        return notifications;
    }

    // Counts a user's unread notifications.
    public int getUnreadCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications "
                + "WHERE user_id = ? AND is_read = FALSE";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    // Marks all of a user's notifications as read.
    public boolean markAllAsRead(int userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
            return true;
        }
    }
}
