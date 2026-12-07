package dao;

// Imports JDBC classes used to access the database.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
// Imports a list for returning multiple reviews.
import java.util.ArrayList;
// Imports the review model and database connection helper.
import database.DBConnection;
import model.Review;

// Reads and writes review records in the database.
// It also calculates whether a review already exists and the average rating.
public class ReviewDAO {
    // Adds a review for a completed task.
    public boolean addReview(Review review) throws SQLException {
        String sql = "INSERT INTO reviews "
                + "(task_id, reviewer_id, reviewee_id, rating, comment) "
                + "VALUES (?,?,?,?,?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, review.getTaskId());
            statement.setInt(2, review.getReviewerId());
            statement.setInt(3, review.getRevieweeId());
            statement.setInt(4, review.getRating());
            statement.setString(5, review.getComment());

            return statement.executeUpdate() == 1;
        }
    }

    // Checks whether a user already reviewed this task.
    public boolean hasReviewed(int taskId, int reviewerId) throws SQLException {
        String sql = "SELECT review_id FROM reviews "
                + "WHERE task_id = ? AND reviewer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            statement.setInt(2, reviewerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    // Returns all reviews for one user, newest first.
    public ArrayList<Review> getReviewsForUser(int revieweeId) throws SQLException {
        String sql = "SELECT * FROM reviews "
                + "WHERE reviewee_id = ? ORDER BY review_id DESC";
        ArrayList<Review> reviews = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, revieweeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reviews.add(new Review(
                            resultSet.getInt("review_id"),
                            resultSet.getInt("task_id"),
                            resultSet.getInt("reviewer_id"),
                            resultSet.getInt("reviewee_id"),
                            resultSet.getInt("rating"),
                            resultSet.getString("comment")));
                }
            }
        }

        return reviews;
    }

    // Returns the average rating received by a user.
    public double getAverageRating(int userId) throws SQLException {
        String sql = "SELECT AVG(rating) FROM reviews WHERE reviewee_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getDouble(1);
            }
        }
    }
}
