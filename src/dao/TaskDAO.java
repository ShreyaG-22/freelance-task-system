package dao;

// Imports JDBC classes used to access the database.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
// Imports a list for returning multiple tasks.
import java.util.ArrayList;
// Imports the task model.
import model.Task;
// Imports the shared database connection helper.
import database.DBConnection;

// Reads and writes task records in the database.
// It also provides task searches and status updates.
public class TaskDAO {
    // Adds a task and lets the database use its default OPEN status.
    public boolean addTask(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (title, description, category, budget, client_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getCategory());
            statement.setDouble(4, task.getBudget());
            statement.setInt(5, task.getClientId());

            return statement.executeUpdate() == 1;
        }
    }

    // Returns all tasks, with the newest tasks first.
    public ArrayList<Task> getTasks() throws SQLException {
        String sql = "SELECT * FROM tasks ORDER BY created_date DESC";
        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                tasks.add(extractTask(resultSet));
            }
        }

        return tasks;
    }

    // Returns the tasks posted by one client, newest first.
    public ArrayList<Task> getTasks(int clientId) throws SQLException {
        String sql = "SELECT * FROM tasks WHERE client_id = ? ORDER BY created_date DESC";
        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tasks.add(extractTask(resultSet));
                }
            }
        }

        return tasks;
    }

    // Updates the editable details of a task.
    public boolean updateTask(Task task) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, description = ?, category = ?, budget = ? "
                + "WHERE task_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getCategory());
            statement.setDouble(4, task.getBudget());
            statement.setInt(5, task.getTaskId());

            return statement.executeUpdate() == 1;
        }
    }

    // Deletes a task using its database ID.
    public boolean deleteTask(int taskId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE task_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);

            return statement.executeUpdate() == 1;
        }
    }

    // Marks an assigned task as completed.
    public boolean markCompleted(int taskId) throws SQLException {
        String sql = "UPDATE tasks SET status = 'COMPLETED' "
                + "WHERE task_id = ? AND status = 'ASSIGNED'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            return statement.executeUpdate() == 1;
        }
    }

    // Returns open tasks, with the newest tasks first.
    public ArrayList<Task> getOpenTasks() throws SQLException {
        String sql = "SELECT * FROM tasks WHERE status = 'OPEN' ORDER BY created_date DESC";
        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                tasks.add(extractTask(resultSet));
            }
        }

        return tasks;
    }

    // Searches open tasks by title or category.
    public ArrayList<Task> searchOpenTasks(String keyword) throws SQLException {
        String sql = "SELECT * FROM tasks WHERE status = 'OPEN' "
                + "AND (title LIKE ? OR category LIKE ?) ORDER BY created_date DESC";
        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tasks.add(extractTask(resultSet));
                }
            }
        }

        return tasks;
    }

    // Returns tasks assigned to a freelancer, newest first.
    public ArrayList<Task> getTasksByFreelancer(int freelancerId) throws SQLException {
        String sql = "SELECT * FROM tasks WHERE freelancer_id = ? ORDER BY created_date DESC";
        ArrayList<Task> tasks = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, freelancerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tasks.add(extractTask(resultSet));
                }
            }
        }

        return tasks;
    }

    // Builds a task object from the current database row.
    private Task extractTask(ResultSet resultSet) throws SQLException {
        int taskId = resultSet.getInt("task_id");
        String title = resultSet.getString("title");
        String description = resultSet.getString("description");
        String category = resultSet.getString("category");
        double budget = resultSet.getDouble("budget");
        String status = resultSet.getString("status");
        int clientId = resultSet.getInt("client_id");
        int freelancerId = resultSet.getInt("freelancer_id");
        String createdDate = resultSet.getString("created_date");

        return new Task(taskId, title, description, category, budget,
                status, clientId, freelancerId, createdDate);
    }
}
