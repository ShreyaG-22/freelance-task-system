package ui;

// Imports the application database operations.
import dao.ApplicationDAO;
import dao.NotificationDAO;
import dao.ReviewDAO;
// Imports the task database operations.
import dao.TaskDAO;
// Imports the application, user, and task models.
import model.Application;
import model.Notification;
import model.Review;
import model.Task;
import model.User;
// Imports collections used to keep table rows matched to tasks.
import java.util.ArrayList;
// Imports the Swing components used by the dashboard.
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
// Imports layouts for the form, buttons, and tab content.
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
// Imports database error handling.
import java.io.IOException;
import java.sql.SQLException;
// Imports the report writer.
import util.ReportWriter;
import util.NotificationThread;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Displays the client dashboard and task features.
// It lets clients manage tasks, applications, reviews, and notifications.
public class ClientDashboard extends JFrame {
    // Keeps this Swing frame's serialized form compatible.
    private static final long serialVersionUID = 1L;

    // Stores the client who is using this window.
    private final User user;
    // Stores the tasks currently shown in the table.
    private final ArrayList<Task> tasks = new ArrayList<>();
    // Stores the applications currently shown in the table.
    private final ArrayList<Application> applications = new ArrayList<>();
    // Stores the tabs so the notification title can show the unread count.
    private final JTabbedPane tabs = new JTabbedPane();
    private int notificationsTabIndex;
    // Checks for new notifications in the background.
    private NotificationThread notificationThread;

    // Stores the task details entered in the form.
    private final JTextField titleField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField budgetField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(3, 20);
    // Stores the task rows shown in the table.
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"ID", "Title", "Category", "Budget", "Status"}, 0) {
        // Prevents users from editing table cells by typing.
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable taskTable = new JTable(tableModel);
    // Stores application rows and prevents direct editing in the table.
    private final DefaultTableModel applicationTableModel = new DefaultTableModel(
            new Object[] {"App ID", "Task", "Freelancer", "Message", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable applicationTable = new JTable(applicationTableModel);
    // Stores notifications and prevents direct editing in the table.
    private final DefaultTableModel notificationTableModel = new DefaultTableModel(
            new Object[] {"Message", "Date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable notificationTable = new JTable(notificationTableModel);

    // Creates the dashboard for the logged-in client.
    public ClientDashboard(User user) {
        this.user = user;

        // Sets the window title, size, close action, and screen position.
        setTitle(user.getDashboardTitle());
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Shows the logged-in user's name above the tabs.
        JLabel welcomeLabel = new JLabel("Welcome, " + user.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(welcomeLabel, BorderLayout.NORTH);

        // Gives every tab a small amount of empty border space.
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Configures all tables for taller rows and sortable columns.
        taskTable.setRowHeight(25);
        taskTable.setAutoCreateRowSorter(true);
        applicationTable.setRowHeight(25);
        applicationTable.setAutoCreateRowSorter(true);
        notificationTable.setRowHeight(25);
        notificationTable.setAutoCreateRowSorter(true);

        // Creates a tab so another dashboard section can be added later.
        tabs.addTab("My Tasks", createTasksPanel());
        tabs.addTab("Applications", createApplicationsPanel());
        notificationsTabIndex = tabs.getTabCount();
        tabs.addTab("Notifications", createNotificationsPanel());
        add(tabs);

        // Loads this client's tasks, applications, and notifications when it opens.
        loadTasks();
        loadApplications();
        loadNotifications();

        // Starts the notification checker after the dashboard is ready.
        notificationThread =
                new NotificationThread(user.getUserId(), () -> loadNotifications());
        notificationThread.start();

        // Stops the checker whenever the dashboard window closes.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                notificationThread.stopThread();
            }
        });
    }

    // Builds the form, task table, and buttons for the tab.
    private JPanel createTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        // Places the task fields at the top of the tab.
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints labelConstraint = new GridBagConstraints();
        labelConstraint.gridx = 0;
        labelConstraint.insets = new Insets(4, 4, 4, 8);
        labelConstraint.anchor = GridBagConstraints.LINE_END;
        GridBagConstraints fieldConstraint = new GridBagConstraints();
        fieldConstraint.gridx = 1;
        fieldConstraint.insets = new Insets(4, 0, 4, 4);
        fieldConstraint.weightx = 1;
        fieldConstraint.fill = GridBagConstraints.HORIZONTAL;

        labelConstraint.gridy = 0;
        fieldConstraint.gridy = 0;
        formPanel.add(new JLabel("Title:"), labelConstraint);
        formPanel.add(titleField, fieldConstraint);
        labelConstraint.gridy = 1;
        fieldConstraint.gridy = 1;
        formPanel.add(new JLabel("Category:"), labelConstraint);
        formPanel.add(categoryField, fieldConstraint);
        labelConstraint.gridy = 2;
        fieldConstraint.gridy = 2;
        formPanel.add(new JLabel("Budget:"), labelConstraint);
        formPanel.add(budgetField, fieldConstraint);
        labelConstraint.gridy = 3;
        fieldConstraint.gridy = 3;
        formPanel.add(new JLabel("Description:"), labelConstraint);
        formPanel.add(new JScrollPane(descriptionArea), fieldConstraint);
        // Keeps the form compact instead of stretching it across the window.
        JPanel formContainer =
                new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        formContainer.add(formPanel);
        panel.add(formContainer, BorderLayout.NORTH);

        // Adds the table in the middle and fills the form when a row is selected.
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelectedTask();
            }
        });
        panel.add(new JScrollPane(taskTable), BorderLayout.CENTER);

        // Adds the task actions along the bottom of the tab.
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addButton = new JButton("Add Task");
        JButton updateButton = new JButton("Update Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton completeButton = new JButton("Mark Completed");
        JButton feedbackButton = new JButton("Give Feedback");
        JButton exportButton = new JButton("Export Report");
        JButton clearButton = new JButton("Clear");
        JButton logoutButton = new JButton("Logout");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(completeButton);
        buttonPanel.add(feedbackButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(logoutButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Connects each button to its action.
        addButton.addActionListener(event -> addTask());
        updateButton.addActionListener(event -> updateTask());
        deleteButton.addActionListener(event -> deleteTask());
        completeButton.addActionListener(event -> markSelectedTaskCompleted());
        feedbackButton.addActionListener(event -> giveFeedback());
        exportButton.addActionListener(event -> exportTaskReport());
        clearButton.addActionListener(event -> clearForm());
        logoutButton.addActionListener(event -> {
            notificationThread.stopThread();
            dispose();
            new LoginFrame().setVisible(true);
        });

        return panel;
    }

    // Builds the applications table and its action buttons.
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        // Shows applications in a table that cannot be edited by typing.
        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(applicationTable), BorderLayout.CENTER);

        // Places application actions below the table.
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton acceptButton = new JButton("Accept");
        JButton rejectButton = new JButton("Reject");
        JButton refreshButton = new JButton("Refresh");
        buttonPanel.add(acceptButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Connects each button to its action.
        acceptButton.addActionListener(event -> acceptApplication());
        rejectButton.addActionListener(event -> rejectApplication());
        refreshButton.addActionListener(event -> loadApplications());

        return panel;
    }

    // Builds the notifications table and its buttons.
    private JPanel createNotificationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(new JScrollPane(notificationTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton markReadButton = new JButton("Mark All As Read");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(refreshButton);
        buttonPanel.add(markReadButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(event -> loadNotifications());
        markReadButton.addActionListener(event -> markNotificationsAsRead());
        return panel;
    }

    // Loads the client's tasks and displays them in the table.
    private void loadTasks() {
        tableModel.setRowCount(0);
        tasks.clear();

        try {
            tasks.addAll(new TaskDAO().getTasks(user.getUserId()));
            for (Task task : tasks) {
                tableModel.addRow(new Object[] {
                    task.getTaskId(),
                    task.getTitle(),
                    task.getCategory(),
                    task.getBudget(),
                    task.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Loads this client's applications into the table.
    private void loadApplications() {
        applicationTableModel.setRowCount(0);
        applications.clear();

        try {
            applications.addAll(
                    new ApplicationDAO().getApplicationsForClient(user.getUserId()));
            for (Application application : applications) {
                applicationTableModel.addRow(new Object[] {
                    application.getApplicationId(),
                    application.getTaskTitle(),
                    application.getFreelancerName(),
                    application.getMessage(),
                    application.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Loads notifications and updates the tab title with the unread count.
    private void loadNotifications() {
        notificationTableModel.setRowCount(0);

        try {
            NotificationDAO notificationDAO = new NotificationDAO();
            ArrayList<Notification> notifications =
                    notificationDAO.getNotifications(user.getUserId());
            for (Notification notification : notifications) {
                notificationTableModel.addRow(new Object[] {
                    notification.getMessage(),
                    notification.getCreatedDate(),
                    notification.isRead() ? "Read" : "New"
                });
            }

            int unreadCount = notificationDAO.getUnreadCount(user.getUserId());
            String title = unreadCount == 0
                    ? "Notifications" : "Notifications (" + unreadCount + ")";
            tabs.setTitleAt(notificationsTabIndex, title);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Marks all notifications as read and refreshes the table.
    private void markNotificationsAsRead() {
        try {
            new NotificationDAO().markAllAsRead(user.getUserId());
            loadNotifications();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Exports this client's tasks to a text report.
    private void exportTaskReport() {
        try {
            ArrayList<Task> taskList = new TaskDAO().getTasks(user.getUserId());
            if (taskList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tasks to export");
                return;
            }

            String path = ReportWriter.exportTasks(
                    "Tasks posted by " + user.getName(), taskList);
            JOptionPane.showMessageDialog(this, "Report saved to: " + path);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export report: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Copies the selected task's details into the form.
    private void fillFormFromSelectedTask() {
        int viewRow = taskTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= tasks.size()) {
            return;
        }
        int selectedRow = taskTable.convertRowIndexToModel(viewRow);

        Task task = tasks.get(selectedRow);
        titleField.setText(task.getTitle());
        categoryField.setText(task.getCategory());
        budgetField.setText(String.valueOf(task.getBudget()));
        descriptionArea.setText(task.getDescription() == null ? "" : task.getDescription());
    }

    // Checks the task fields before adding or updating a task.
    private boolean validateTaskFields() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title cannot be empty.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (title.length() > 100) {
            JOptionPane.showMessageDialog(this, "Task title cannot exceed 100 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String category = categoryField.getText().trim();
        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category cannot be empty.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (category.length() > 50) {
            JOptionPane.showMessageDialog(this, "Category cannot exceed 50 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String description = descriptionArea.getText().trim();
        if (description.length() > 500) {
            JOptionPane.showMessageDialog(this,
                    "Description cannot exceed 500 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            double budget = Double.parseDouble(budgetField.getText().trim());
            if (!Double.isFinite(budget) || budget <= 0) {
                JOptionPane.showMessageDialog(this, "Budget must be a positive number.",
                        "Invalid Information", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Budget must be a positive number.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    // Adds a new task for this client.
    private void addTask() {
        if (!validateTaskFields()) {
            return;
        }

        double budget = Double.parseDouble(budgetField.getText().trim());
        Task task = new Task(titleField.getText().trim(),
                descriptionArea.getText().trim(),
                categoryField.getText().trim(),
                budget, user.getUserId(), 0, null);

        try {
            if (new TaskDAO().addTask(task)) {
                JOptionPane.showMessageDialog(this, "Task added successfully!");
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Task could not be added.",
                        "Task Error", JOptionPane.ERROR_MESSAGE);
            }
            loadTasks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Updates the selected task if it is still open.
    private void updateTask() {
        int viewRow = taskTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task first.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = taskTable.convertRowIndexToModel(viewRow);

        Task selectedTask = tasks.get(selectedRow);
        if (!"OPEN".equals(selectedTask.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only OPEN tasks can be edited",
                    "Task Cannot Be Edited", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateTaskFields()) {
            return;
        }

        double budget = Double.parseDouble(budgetField.getText().trim());
        Task updatedTask = new Task(selectedTask.getTaskId(),
                titleField.getText().trim(),
                descriptionArea.getText().trim(),
                categoryField.getText().trim(),
                budget,
                selectedTask.getStatus(),
                selectedTask.getClientId(),
                selectedTask.getFreelancerId(),
                selectedTask.getCreatedDate());

        try {
            if (new TaskDAO().updateTask(updatedTask)) {
                JOptionPane.showMessageDialog(this, "Task updated successfully!");
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Task could not be updated.",
                        "Task Error", JOptionPane.ERROR_MESSAGE);
            }
            loadTasks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Confirms and deletes the selected task.
    private void deleteTask() {
        int viewRow = taskTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task first.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = taskTable.convertRowIndexToModel(viewRow);
        Task selectedTask = tasks.get(selectedRow);
        if (!"OPEN".equals(selectedTask.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "Only OPEN tasks can be deleted",
                    "Task Cannot Be Deleted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this task?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (new TaskDAO().deleteTask(tasks.get(selectedRow).getTaskId())) {
                JOptionPane.showMessageDialog(this, "Task deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Task could not be deleted.",
                        "Task Error", JOptionPane.ERROR_MESSAGE);
            }
            clearForm();
            loadTasks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Marks the selected assigned task as completed.
    private void markSelectedTaskCompleted() {
        int viewRow = taskTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task first.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = taskTable.convertRowIndexToModel(viewRow);

        Task task = tasks.get(selectedRow);
        if (!"ASSIGNED".equals(task.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "Only ASSIGNED tasks can be marked completed",
                    "Task Cannot Be Completed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Mark this task as completed?",
                "Confirm Completion", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (new TaskDAO().markCompleted(task.getTaskId())) {
                new NotificationDAO().addNotification(task.getFreelancerId(),
                        "Task completed: " + task.getTitle()
                                + ". Please wait for client feedback.");
                JOptionPane.showMessageDialog(this, "Task marked as completed");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Task could not be marked completed.",
                        "Task Error", JOptionPane.ERROR_MESSAGE);
            }
            loadTasks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Adds feedback for a completed task.
    private void giveFeedback() {
        int viewRow = taskTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task first.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = taskTable.convertRowIndexToModel(viewRow);

        Task task = tasks.get(selectedRow);
        if (!"COMPLETED".equals(task.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "You can give feedback only for COMPLETED tasks",
                    "Feedback Not Available", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ReviewDAO reviewDAO = new ReviewDAO();
            if (reviewDAO.hasReviewed(task.getTaskId(), user.getUserId())) {
                JOptionPane.showMessageDialog(this,
                        "You already gave feedback for this task",
                        "Feedback Already Added", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JComboBox<Integer> ratingBox =
                    new JComboBox<>(new Integer[] {1, 2, 3, 4, 5});
            JTextField commentField = new JTextField(20);
            JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 8));
            formPanel.add(new JLabel("Rating:"));
            formPanel.add(ratingBox);
            formPanel.add(new JLabel("Comment:"));
            formPanel.add(commentField);

            int answer = JOptionPane.showConfirmDialog(this, formPanel,
                    "Give Feedback", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }

            int rating = (Integer) ratingBox.getSelectedItem();
            String comment = commentField.getText().trim();
            if (comment.length() > 300) {
                JOptionPane.showMessageDialog(this,
                        "Review comment cannot exceed 300 characters.",
                        "Invalid Information", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Review review = new Review(task.getTaskId(), user.getUserId(),
                    task.getFreelancerId(), rating, comment);
            if (reviewDAO.addReview(review)) {
                new NotificationDAO().addNotification(task.getFreelancerId(),
                        "You received a " + rating + "-star review for: "
                                + task.getTitle());
                JOptionPane.showMessageDialog(this, "Thank you for your feedback!");
            } else {
                JOptionPane.showMessageDialog(this, "Feedback could not be added.",
                        "Feedback Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Accepts the selected pending application if its task is still open.
    private void acceptApplication() {
        int viewRow = applicationTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= applications.size()) {
            JOptionPane.showMessageDialog(this, "Select an application first.",
                    "No Application Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = applicationTable.convertRowIndexToModel(viewRow);

        Application application = applications.get(selectedRow);
        if (!"PENDING".equals(application.getStatus())) {
            JOptionPane.showMessageDialog(this, "This application is already processed",
                    "Application Processed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!isTaskOpen(application.getTaskId())) {
                JOptionPane.showMessageDialog(this, "This task is no longer open.",
                        "Task Not Open", JOptionPane.WARNING_MESSAGE);
                loadApplications();
                loadTasks();
                return;
            }

            if (new ApplicationDAO().acceptApplication(application.getApplicationId(),
                    application.getTaskId(), application.getFreelancerId())) {
                new NotificationDAO().addNotification(application.getFreelancerId(),
                        "Your application for " + application.getTaskTitle()
                                + " was accepted");
                JOptionPane.showMessageDialog(this, "Application accepted successfully!");
            }
            loadApplications();
            loadTasks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            loadApplications();
            loadTasks();
        }
    }

    // Rejects the selected pending application if its task is still open.
    private void rejectApplication() {
        int viewRow = applicationTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= applications.size()) {
            JOptionPane.showMessageDialog(this, "Select an application first.",
                    "No Application Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = applicationTable.convertRowIndexToModel(viewRow);

        Application application = applications.get(selectedRow);
        if (!"PENDING".equals(application.getStatus())) {
            JOptionPane.showMessageDialog(this, "This application is already processed",
                    "Application Processed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!isTaskOpen(application.getTaskId())) {
                JOptionPane.showMessageDialog(this, "This task is no longer open.",
                        "Task Not Open", JOptionPane.WARNING_MESSAGE);
                loadApplications();
                return;
            }

            if (new ApplicationDAO().rejectApplication(application.getApplicationId())) {
                new NotificationDAO().addNotification(application.getFreelancerId(),
                        "Your application for " + application.getTaskTitle()
                                + " was rejected");
                JOptionPane.showMessageDialog(this, "Application rejected.");
            } else {
                JOptionPane.showMessageDialog(this, "Application could not be rejected.",
                        "Application Error", JOptionPane.ERROR_MESSAGE);
            }
            loadApplications();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            loadApplications();
        }
    }

    // Checks the latest task list to make sure the task is still open.
    private boolean isTaskOpen(int taskId) throws SQLException {
        for (Task task : new TaskDAO().getTasks(user.getUserId())) {
            if (task.getTaskId() == taskId) {
                return "OPEN".equals(task.getStatus());
            }
        }
        return false;
    }

    // Clears the form fields and removes the table selection.
    private void clearForm() {
        titleField.setText("");
        categoryField.setText("");
        budgetField.setText("");
        descriptionArea.setText("");
        taskTable.clearSelection();
    }
}
