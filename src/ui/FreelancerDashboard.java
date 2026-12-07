package ui;

// Imports the task and application database operations.
import dao.ApplicationDAO;
import dao.NotificationDAO;
import dao.ReviewDAO;
import dao.TaskDAO;
// Imports the task, application, and user models.
import model.Application;
import model.Notification;
import model.Review;
import model.Task;
import model.User;
// Imports lists used to match table rows to model objects.
import java.util.ArrayList;
// Imports Swing components used by the dashboard.
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
// Imports layouts for the dashboard panels.
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
// Imports database error handling.
import java.io.IOException;
import java.sql.SQLException;
// Imports the report writer.
import util.ReportWriter;
import util.NotificationThread;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Displays the freelancer dashboard and its work areas.
// It lets freelancers find tasks, apply, review work, and read notifications.
public class FreelancerDashboard extends JFrame {
    // Keeps this Swing frame's serialized form compatible.
    private static final long serialVersionUID = 1L;

    // Stores the freelancer who is using this window.
    private final User user;
    // Stores the items currently displayed in each table.
    private final ArrayList<Task> availableTasks = new ArrayList<>();
    private final ArrayList<Application> applications = new ArrayList<>();
    private final ArrayList<Task> workTasks = new ArrayList<>();
    // Stores the tabs so the notification title can show the unread count.
    private final JTabbedPane tabs = new JTabbedPane();
    private int notificationsTabIndex;
    // Checks for new notifications in the background.
    private NotificationThread notificationThread;

    // Stores the text used to search for open tasks.
    private final JTextField searchField = new JTextField(25);
    // Stores available tasks and prevents direct editing.
    private final DefaultTableModel availableTableModel = new DefaultTableModel(
            new Object[] {"ID", "Title", "Category", "Budget", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable availableTable = new JTable(availableTableModel);
    // Stores this freelancer's applications and prevents direct editing.
    private final DefaultTableModel applicationTableModel = new DefaultTableModel(
            new Object[] {"Task", "Message", "Status", "Date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable applicationTable = new JTable(applicationTableModel);
    // Stores assigned and completed work and prevents direct editing.
    private final DefaultTableModel workTableModel = new DefaultTableModel(
            new Object[] {"ID", "Title", "Category", "Budget", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable workTable = new JTable(workTableModel);
    // Stores the average rating and reviews displayed on the My Reviews tab.
    private final JLabel averageRatingLabel = new JLabel();
    private final DefaultTableModel reviewTableModel = new DefaultTableModel(
            new Object[] {"Task ID", "Rating", "Comment"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable reviewTable = new JTable(reviewTableModel);
    // Stores notifications and prevents direct editing in the table.
    private final DefaultTableModel notificationTableModel = new DefaultTableModel(
            new Object[] {"Message", "Date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable notificationTable = new JTable(notificationTableModel);

    // Creates the dashboard for the logged-in freelancer.
    public FreelancerDashboard(User user) {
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
        availableTable.setRowHeight(25);
        availableTable.setAutoCreateRowSorter(true);
        applicationTable.setRowHeight(25);
        applicationTable.setAutoCreateRowSorter(true);
        workTable.setRowHeight(25);
        workTable.setAutoCreateRowSorter(true);
        reviewTable.setRowHeight(25);
        reviewTable.setAutoCreateRowSorter(true);
        notificationTable.setRowHeight(25);
        notificationTable.setAutoCreateRowSorter(true);

        // Adds the three freelancer sections as tabs.
        tabs.addTab("Available Tasks", createAvailableTasksPanel());
        tabs.addTab("My Applications", createApplicationsPanel());
        tabs.addTab("My Work", createWorkPanel());
        tabs.addTab("My Reviews", createReviewsPanel());
        notificationsTabIndex = tabs.getTabCount();
        tabs.addTab("Notifications", createNotificationsPanel());
        add(tabs, BorderLayout.CENTER);

        // Places logout outside the tabs at the bottom of the window.
        JButton logoutButton = new JButton("Logout");
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.add(logoutButton);
        add(logoutPanel, BorderLayout.SOUTH);
        logoutButton.addActionListener(event -> {
            notificationThread.stopThread();
            dispose();
            new LoginFrame().setVisible(true);
        });

        // Loads each tab's data when the window opens.
        loadAvailableTasks();
        loadApplications();
        loadWorkTasks();
        loadReviews();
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

    // Builds the available tasks search, table, and apply button.
    private JPanel createAvailableTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        // Adds the search field and its buttons above the table.
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Shows available tasks without allowing table edits.
        availableTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(availableTable), BorderLayout.CENTER);

        // Adds the button for applying to the selected task.
        JButton applyButton = new JButton("Apply");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(applyButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Connects the buttons to their actions.
        searchButton.addActionListener(event -> loadAvailableTasks(searchField.getText().trim()));
        showAllButton.addActionListener(event -> {
            searchField.setText("");
            loadAvailableTasks();
        });
        applyButton.addActionListener(event -> applyToSelectedTask());

        return panel;
    }

    // Builds the applications table and refresh button.
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        applicationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(applicationTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        refreshButton.addActionListener(event -> loadApplications());

        return panel;
    }

    // Builds the work table and refresh button.
    private JPanel createWorkPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        workTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(workTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton exportButton = new JButton("Export Report");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        refreshButton.addActionListener(event -> loadWorkTasks());
        exportButton.addActionListener(event -> exportWorkReport());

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

    // Builds the My Reviews table and refresh button.
    private JPanel createReviewsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(averageRatingLabel);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(reviewTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        refreshButton.addActionListener(event -> loadReviews());
        return panel;
    }

    // Loads all open tasks into the available tasks table.
    private void loadAvailableTasks() {
        loadAvailableTasks(null);
    }

    // Loads open tasks matching the search text, or all if it is blank.
    private void loadAvailableTasks(String keyword) {
        availableTableModel.setRowCount(0);
        availableTasks.clear();

        try {
            TaskDAO taskDAO = new TaskDAO();
            if (keyword == null || keyword.isEmpty()) {
                availableTasks.addAll(taskDAO.getOpenTasks());
            } else {
                availableTasks.addAll(taskDAO.searchOpenTasks(keyword));
            }

            for (Task task : availableTasks) {
                availableTableModel.addRow(new Object[] {
                    task.getTaskId(),
                    task.getTitle(),
                    task.getCategory(),
                    task.getBudget(),
                    task.getDescription()
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Loads this freelancer's applications into the table.
    private void loadApplications() {
        applicationTableModel.setRowCount(0);
        applications.clear();

        try {
            applications.addAll(
                    new ApplicationDAO().getApplicationsByFreelancer(user.getUserId()));
            for (Application application : applications) {
                applicationTableModel.addRow(new Object[] {
                    application.getTaskTitle(),
                    application.getMessage(),
                    application.getStatus(),
                    application.getAppliedDate()
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Loads this freelancer's assigned and completed tasks into the table.
    private void loadWorkTasks() {
        workTableModel.setRowCount(0);
        workTasks.clear();

        try {
            workTasks.addAll(new TaskDAO().getTasksByFreelancer(user.getUserId()));
            for (Task task : workTasks) {
                workTableModel.addRow(new Object[] {
                    task.getTaskId(),
                    task.getTitle(),
                    task.getCategory(),
                    task.getBudget(),
                    task.getStatus()
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Exports this freelancer's assigned and completed tasks.
    private void exportWorkReport() {
        try {
            ArrayList<Task> taskList =
                    new TaskDAO().getTasksByFreelancer(user.getUserId());
            if (taskList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tasks to export");
                return;
            }

            String path = ReportWriter.exportTasks(
                    "Work of " + user.getName(), taskList);
            JOptionPane.showMessageDialog(this, "Report saved to: " + path);
        } catch (SQLException e) {
            showDatabaseError(e);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export report: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Loads the freelancer's average rating and review list.
    private void loadReviews() {
        reviewTableModel.setRowCount(0);

        try {
            ReviewDAO reviewDAO = new ReviewDAO();
            double average = reviewDAO.getAverageRating(user.getUserId());
            averageRatingLabel.setText(
                    "Average Rating: " + String.format("%.1f", average) + " / 5");

            for (Review review : reviewDAO.getReviewsForUser(user.getUserId())) {
                reviewTableModel.addRow(new Object[] {
                    review.getTaskId(),
                    review.getRating(),
                    review.getComment()
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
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
            showDatabaseError(e);
        }
    }

    // Marks all notifications as read and refreshes the table.
    private void markNotificationsAsRead() {
        try {
            new NotificationDAO().markAllAsRead(user.getUserId());
            loadNotifications();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Applies to the selected open task.
    private void applyToSelectedTask() {
        int viewRow = availableTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= availableTasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task first.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = availableTable.convertRowIndexToModel(viewRow);

        Task task = availableTasks.get(selectedRow);
        ApplicationDAO applicationDAO = new ApplicationDAO();
        try {
            if (applicationDAO.hasApplied(task.getTaskId(), user.getUserId())) {
                JOptionPane.showMessageDialog(this, "You already applied for this task",
                        "Already Applied", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String message = JOptionPane.showInputDialog(this,
                    "Enter a short message with your application:");
            if (message == null) {
                return;
            }
            message = message.trim();
            if (message.length() > 300) {
                JOptionPane.showMessageDialog(this,
                        "Application message cannot exceed 300 characters.",
                        "Invalid Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (applicationDAO.applyForTask(new Application(
                    task.getTaskId(), user.getUserId(), message, null))) {
                new NotificationDAO().addNotification(task.getClientId(),
                        user.getName() + " applied for your task: " + task.getTitle());
                JOptionPane.showMessageDialog(this, "Application sent!");
                loadApplications();
            } else {
                JOptionPane.showMessageDialog(this, "Application could not be sent.",
                        "Application Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            showDatabaseError(e);
            loadAvailableTasks();
        }
    }

    // Displays a database error message.
    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
