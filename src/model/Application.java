package model;

// Represents a freelancer's application for a task.
// It also stores task and freelancer names for display.
public class Application {
    // Stores the application details and optional display information.
    private int applicationId;
    private int taskId;
    private int freelancerId;
    private String message;
    private String status;
    private String appliedDate;
    private String taskTitle;
    private String freelancerName;

    // Creates a new application with the default PENDING status.
    public Application(int taskId, int freelancerId, String message, String appliedDate) {
        this.taskId = taskId;
        this.freelancerId = freelancerId;
        this.message = message;
        this.status = "PENDING";
        this.appliedDate = appliedDate;
    }

    // Creates an application using all its main fields.
    public Application(int applicationId, int taskId, int freelancerId, String message,
                       String status, String appliedDate) {
        this.applicationId = applicationId;
        this.taskId = taskId;
        this.freelancerId = freelancerId;
        this.message = message;
        this.status = status;
        this.appliedDate = appliedDate;
    }

    // Returns the application's database ID.
    public int getApplicationId() {
        return applicationId;
    }

    // Changes the application's database ID.
    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    // Returns the ID of the task being applied for.
    public int getTaskId() {
        return taskId;
    }

    // Changes the ID of the task being applied for.
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    // Returns the ID of the applying freelancer.
    public int getFreelancerId() {
        return freelancerId;
    }

    // Changes the ID of the applying freelancer.
    public void setFreelancerId(int freelancerId) {
        this.freelancerId = freelancerId;
    }

    // Returns the application message.
    public String getMessage() {
        return message;
    }

    // Changes the application message.
    public void setMessage(String message) {
        this.message = message;
    }

    // Returns the application status.
    public String getStatus() {
        return status;
    }

    // Changes the application status.
    public void setStatus(String status) {
        this.status = status;
    }

    // Returns the application date.
    public String getAppliedDate() {
        return appliedDate;
    }

    // Changes the application date.
    public void setAppliedDate(String appliedDate) {
        this.appliedDate = appliedDate;
    }

    // Returns the task title for display.
    public String getTaskTitle() {
        return taskTitle;
    }

    // Sets the task title for display.
    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    // Returns the freelancer name for display.
    public String getFreelancerName() {
        return freelancerName;
    }

    // Sets the freelancer name for display.
    public void setFreelancerName(String freelancerName) {
        this.freelancerName = freelancerName;
    }

    // Returns a short application description when printed.
    @Override
    public String toString() {
        return "Application #" + applicationId + " for task " + taskId;
    }
}
