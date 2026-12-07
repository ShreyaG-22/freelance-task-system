package model;

// Represents feedback given after a completed task.
// It stores the reviewer, reviewee, rating, and comment.
public class Review {
    // Stores the review details.
    private int reviewId;
    private int taskId;
    private int reviewerId;
    private int revieweeId;
    private int rating;
    private String comment;

    // Creates a review that has not yet been saved to the database.
    public Review(int taskId, int reviewerId, int revieweeId, int rating, String comment) {
        this.taskId = taskId;
        this.reviewerId = reviewerId;
        this.revieweeId = revieweeId;
        this.rating = rating;
        this.comment = comment;
    }

    // Creates a review using information read from the database.
    public Review(int reviewId, int taskId, int reviewerId, int revieweeId,
                  int rating, String comment) {
        this.reviewId = reviewId;
        this.taskId = taskId;
        this.reviewerId = reviewerId;
        this.revieweeId = revieweeId;
        this.rating = rating;
        this.comment = comment;
    }

    // Returns the review's database ID.
    public int getReviewId() {
        return reviewId;
    }

    // Changes the review's database ID.
    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    // Returns the ID of the reviewed task.
    public int getTaskId() {
        return taskId;
    }

    // Changes the ID of the reviewed task.
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    // Returns the ID of the user who wrote the review.
    public int getReviewerId() {
        return reviewerId;
    }

    // Changes the ID of the user who wrote the review.
    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }

    // Returns the ID of the user being reviewed.
    public int getRevieweeId() {
        return revieweeId;
    }

    // Changes the ID of the user being reviewed.
    public void setRevieweeId(int revieweeId) {
        this.revieweeId = revieweeId;
    }

    // Returns the review rating.
    public int getRating() {
        return rating;
    }

    // Changes the review rating.
    public void setRating(int rating) {
        this.rating = rating;
    }

    // Returns the review comment.
    public String getComment() {
        return comment;
    }

    // Changes the review comment.
    public void setComment(String comment) {
        this.comment = comment;
    }
}
