package dao;

// Imports JDBC classes used to access the database.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
// Imports a list for returning multiple applications.
import java.util.ArrayList;
// Imports the application model and database connection helper.
import database.DBConnection;
import model.Application;

// Reads and writes task application records in the database.
// It also handles application acceptance and rejection.
public class ApplicationDAO {
    // Returns applications for tasks owned by the given client.
    public ArrayList<Application> getApplicationsForClient(int clientId) throws SQLException {
        String sql = "SELECT a.*, t.title AS task_title, u.name AS freelancer_name "
                + "FROM applications a "
                + "JOIN tasks t ON a.task_id = t.task_id "
                + "JOIN users u ON a.freelancer_id = u.user_id "
                + "WHERE t.client_id = ? ORDER BY a.application_id DESC";
        ArrayList<Application> applications = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Application application = new Application(
                            resultSet.getInt("application_id"),
                            resultSet.getInt("task_id"),
                            resultSet.getInt("freelancer_id"),
                            resultSet.getString("message"),
                            resultSet.getString("status"),
                            resultSet.getString("applied_date"));
                    application.setTaskTitle(resultSet.getString("task_title"));
                    application.setFreelancerName(resultSet.getString("freelancer_name"));
                    applications.add(application);
                }
            }
        }

        return applications;
    }

    // Marks one application as rejected.
    public boolean rejectApplication(int applicationId) throws SQLException {
        String sql = "UPDATE applications SET status = 'REJECTED' WHERE application_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, applicationId);
            return statement.executeUpdate() == 1;
        }
    }

    // Accepts an application and updates its task in one transaction.
    public boolean acceptApplication(int applicationId, int taskId, int freelancerId)
            throws SQLException {
        String taskStatusSql = "SELECT status FROM tasks WHERE task_id = ?";
        String acceptSql = "UPDATE applications SET status = 'ACCEPTED' "
                + "WHERE application_id = ?";
        String assignSql = "UPDATE tasks SET status = 'ASSIGNED', freelancer_id = ? "
                + "WHERE task_id = ?";
        String rejectOthersSql = "UPDATE applications SET status = 'REJECTED' "
                + "WHERE task_id = ? AND application_id != ?";

        try (Connection connection = DBConnection.getConnection()) {
            try {
                connection.setAutoCommit(false);

                // Stops the transaction if the task is no longer open.
                try (PreparedStatement statement =
                             connection.prepareStatement(taskStatusSql)) {
                    statement.setInt(1, taskId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()
                                || !"OPEN".equals(resultSet.getString("status"))) {
                            throw new SQLException("Task is not open");
                        }
                    }
                }

                // Accepts the selected application.
                try (PreparedStatement statement = connection.prepareStatement(acceptSql)) {
                    statement.setInt(1, applicationId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("The application could not be accepted.");
                    }
                }

                // Assigns the task to the selected freelancer.
                try (PreparedStatement statement = connection.prepareStatement(assignSql)) {
                    statement.setInt(1, freelancerId);
                    statement.setInt(2, taskId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("The task could not be assigned.");
                    }
                }

                // Rejects the other applications for this task.
                try (PreparedStatement statement =
                             connection.prepareStatement(rejectOthersSql)) {
                    statement.setInt(1, taskId);
                    statement.setInt(2, applicationId);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (SQLException e) {
                // Reverts the transaction if any database step fails.
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                // Restores the connection's normal transaction setting.
                connection.setAutoCommit(true);
            }
        }
    }

    // Checks whether a freelancer already applied to a task.
    public boolean hasApplied(int taskId, int freelancerId) throws SQLException {
        String sql = "SELECT application_id FROM applications "
                + "WHERE task_id = ? AND freelancer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            statement.setInt(2, freelancerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    // Saves a new application with the database's default PENDING status.
    public boolean applyForTask(Application app) throws SQLException {
        String statusSql = "SELECT status FROM tasks WHERE task_id = ?";
        String sql = "INSERT INTO applications (task_id, freelancer_id, message) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statusStatement =
                     connection.prepareStatement(statusSql)) {
            statusStatement.setInt(1, app.getTaskId());
            try (ResultSet resultSet = statusStatement.executeQuery()) {
                if (!resultSet.next()
                        || !"OPEN".equals(resultSet.getString("status"))) {
                    throw new SQLException("This task is no longer open");
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, app.getTaskId());
                statement.setInt(2, app.getFreelancerId());
                statement.setString(3, app.getMessage());
                return statement.executeUpdate() == 1;
            }
        }
    }

    // Returns applications submitted by one freelancer, newest first.
    public ArrayList<Application> getApplicationsByFreelancer(int freelancerId)
            throws SQLException {
        String sql = "SELECT a.*, t.title AS task_title "
                + "FROM applications a "
                + "JOIN tasks t ON a.task_id = t.task_id "
                + "WHERE a.freelancer_id = ? ORDER BY a.application_id DESC";
        ArrayList<Application> applications = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, freelancerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Application application = new Application(
                            resultSet.getInt("application_id"),
                            resultSet.getInt("task_id"),
                            resultSet.getInt("freelancer_id"),
                            resultSet.getString("message"),
                            resultSet.getString("status"),
                            resultSet.getString("applied_date"));
                    application.setTaskTitle(resultSet.getString("task_title"));
                    applications.add(application);
                }
            }
        }

        return applications;
    }
}
