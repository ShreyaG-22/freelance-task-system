package model;

// Represents one message sent to a system user.
// It stores whether the user has read the notification.
public class Notification {
    // Stores the notification details.
    private int notificationId;
    private int userId;
    private String message;
    private boolean read;
    private String createdDate;

    // Creates a notification that has not yet been saved to the database.
    public Notification(int userId, String message, boolean read, String createdDate) {
        this.userId = userId;
        this.message = message;
        this.read = read;
        this.createdDate = createdDate;
    }

    // Creates a notification using information read from the database.
    public Notification(int notificationId, int userId, String message,
                        boolean read, String createdDate) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.message = message;
        this.read = read;
        this.createdDate = createdDate;
    }

    // Returns the notification's database ID.
    public int getNotificationId() {
        return notificationId;
    }

    // Changes the notification's database ID.
    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    // Returns the ID of the user receiving the notification.
    public int getUserId() {
        return userId;
    }

    // Changes the ID of the user receiving the notification.
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Returns the notification message.
    public String getMessage() {
        return message;
    }

    // Changes the notification message.
    public void setMessage(String message) {
        this.message = message;
    }

    // Returns whether the notification has been read.
    public boolean isRead() {
        return read;
    }

    // Changes whether the notification has been read.
    public void setRead(boolean read) {
        this.read = read;
    }

    // Returns the notification creation date.
    public String getCreatedDate() {
        return createdDate;
    }

    // Changes the notification creation date.
    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }
}
