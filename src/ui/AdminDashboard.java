package ui;

// Imports the database access classes.
import dao.TaskDAO;
import dao.UserDAO;
// Imports the models displayed in the tables.
import model.Task;
import model.User;
// Imports a list for matching table rows to task objects.
import java.util.ArrayList;
// Imports Swing components for the dashboard.
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
// Imports layouts for the dashboard panels.
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
// Imports database error handling.
import java.io.IOException;
import java.sql.SQLException;
// Imports the report writer.
import util.ReportWriter;

// Displays the administrator dashboard and system tables.
// It lets admins view users and manage tasks and reports.
public class AdminDashboard extends JFrame {
    // Keeps this Swing frame's serialized form compatible.
    private static final long serialVersionUID = 1L;

    // Stores the administrator who is using this window.
    private final User user;
    // Stores tasks shown in the table so the selected row can be identified.
    private final ArrayList<Task> tasks = new ArrayList<>();
    // Stores the most recently exported report path.
    private String lastReportPath;

    // Stores users and prevents direct editing in the table.
    private final DefaultTableModel usersTableModel = new DefaultTableModel(
            new Object[] {"ID", "Name", "Email", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable usersTable = new JTable(usersTableModel);

    // Stores tasks and prevents direct editing in the table.
    private final DefaultTableModel tasksTableModel = new DefaultTableModel(
            new Object[] {"ID", "Title", "Category", "Budget", "Status", "Client ID"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tasksTable = new JTable(tasksTableModel);

    // Creates the dashboard for the logged-in administrator.
    public AdminDashboard(User user) {
        this.user = user;

        // Sets the window title, size, close action, and screen position.
        setTitle(user.getDashboardTitle());
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Shows the logged-in administrator's name above the tabs.
        JLabel welcomeLabel = new JLabel("Welcome, " + user.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(welcomeLabel, BorderLayout.NORTH);

        // Adds the user and task management tabs.
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabs.addTab("All Users", createUsersPanel());
        tabs.addTab("All Tasks", createTasksPanel());
        add(tabs, BorderLayout.CENTER);

        // Configures both tables for taller rows and sortable columns.
        usersTable.setRowHeight(25);
        usersTable.setAutoCreateRowSorter(true);
        tasksTable.setRowHeight(25);
        tasksTable.setAutoCreateRowSorter(true);

        // Places logout outside the tabs at the bottom of the window.
        JButton logoutButton = new JButton("Logout");
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.add(logoutButton);
        add(logoutPanel, BorderLayout.SOUTH);
        logoutButton.addActionListener(event -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        // Loads both tables when the dashboard opens.
        loadUsers();
        loadTasks();
    }

    // Builds the users table and its refresh button.
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);
        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        refreshButton.addActionListener(event -> loadUsers());

        return panel;
    }

    // Builds the tasks table and its delete and refresh buttons.
    private JPanel createTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        tasksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(tasksTable), BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete Task");
        JButton exportButton = new JButton("Export Report");
        JButton viewButton = new JButton("View Last Report");
        JButton refreshButton = new JButton("Refresh");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(deleteButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(event -> deleteSelectedTask());
        exportButton.addActionListener(event -> exportAllTasksReport());
        viewButton.addActionListener(event -> viewLastReport());
        refreshButton.addActionListener(event -> loadTasks());

        return panel;
    }

    // Loads all users into the users table.
    private void loadUsers() {
        usersTableModel.setRowCount(0);

        try {
            for (User currentUser : new UserDAO().getAllUsers()) {
                usersTableModel.addRow(new Object[] {
                    currentUser.getUserId(),
                    currentUser.getName(),
                    currentUser.getEmail(),
                    currentUser.getRole()
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Loads all tasks into the tasks table.
    private void loadTasks() {
        tasksTableModel.setRowCount(0);
        tasks.clear();

        try {
            tasks.addAll(new TaskDAO().getTasks());
            for (Task task : tasks) {
                tasksTableModel.addRow(new Object[] {
                    task.getTaskId(),
                    task.getTitle(),
                    task.getCategory(),
                    task.getBudget(),
                    task.getStatus(),
                    task.getClientId()
                });
            }
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Confirms and deletes the selected task.
    private void deleteSelectedTask() {
        int viewRow = tasksTable.getSelectedRow();
        if (viewRow < 0 || viewRow >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task first.",
                    "No Task Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = tasksTable.convertRowIndexToModel(viewRow);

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
            loadTasks();
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Exports every task and remembers the report path.
    private void exportAllTasksReport() {
        try {
            ArrayList<Task> taskList = new TaskDAO().getTasks();
            if (taskList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tasks to export");
                return;
            }

            lastReportPath = ReportWriter.exportTasks(taskList);
            JOptionPane.showMessageDialog(this,
                    "Report saved to: " + lastReportPath);
        } catch (SQLException e) {
            showDatabaseError(e);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export report: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Reads and displays the most recently exported report.
    private void viewLastReport() {
        if (lastReportPath == null) {
            JOptionPane.showMessageDialog(this, "Please export a report first");
            return;
        }

        try {
            String reportText = ReportWriter.readReport(lastReportPath);
            JTextArea textArea = new JTextArea(reportText);
            textArea.setEditable(false);
            textArea.setRows(15);
            textArea.setColumns(50);
            JScrollPane scrollPane = new JScrollPane(textArea);

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Last Task Report", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not read report: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Displays a database error message.
    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
