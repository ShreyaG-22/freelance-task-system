package model;

// Represents a task posted in the system.
// It can create a readable line for task reports.
public class Task implements Reportable {
    // Stores the task's database ID and details.
    private int taskId;
    private String title;
    private String description;
    private String category;
    private double budget;
    private String status;
    private int clientId;
    private int freelancerId;
    private String createdDate;

    // Creates a new task with the default OPEN status.
    public Task(String title, String description, String category, double budget,
                int clientId, int freelancerId, String createdDate) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.budget = budget;
        this.status = "OPEN";
        this.clientId = clientId;
        this.freelancerId = freelancerId;
        this.createdDate = createdDate;
    }

    // Creates a task using all its fields.
    public Task(int taskId, String title, String description, String category, double budget,
                String status, int clientId, int freelancerId, String createdDate) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.budget = budget;
        this.status = status;
        this.clientId = clientId;
        this.freelancerId = freelancerId;
        this.createdDate = createdDate;
    }

    // Returns the task's database ID.
    public int getTaskId() {
        return taskId;
    }

    // Changes the task's database ID.
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    // Returns the task title.
    public String getTitle() {
        return title;
    }

    // Changes the task title.
    public void setTitle(String title) {
        this.title = title;
    }

    // Returns the task description.
    public String getDescription() {
        return description;
    }

    // Changes the task description.
    public void setDescription(String description) {
        this.description = description;
    }

    // Returns the task category.
    public String getCategory() {
        return category;
    }

    // Changes the task category.
    public void setCategory(String category) {
        this.category = category;
    }

    // Returns the task budget.
    public double getBudget() {
        return budget;
    }

    // Changes the task budget.
    public void setBudget(double budget) {
        this.budget = budget;
    }

    // Returns the task status.
    public String getStatus() {
        return status;
    }

    // Changes the task status.
    public void setStatus(String status) {
        this.status = status;
    }

    // Returns the ID of the client who posted the task.
    public int getClientId() {
        return clientId;
    }

    // Changes the ID of the client who posted the task.
    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    // Returns the assigned freelancer's ID, or 0 if unassigned.
    public int getFreelancerId() {
        return freelancerId;
    }

    // Changes the assigned freelancer's ID.
    public void setFreelancerId(int freelancerId) {
        this.freelancerId = freelancerId;
    }

    // Returns the task creation date.
    public String getCreatedDate() {
        return createdDate;
    }

    // Changes the task creation date.
    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    // Returns a readable summary of the task for a report.
    @Override
    public String toReportLine() {
        return "ID: " + taskId + ", Title: " + title + ", Category: " + category
                + ", Budget: " + budget + ", Status: " + status;
    }

    // Uses the title when this task is printed.
    @Override
    public String toString() {
        return title;
    }
}
