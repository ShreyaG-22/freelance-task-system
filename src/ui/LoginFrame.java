package ui;

// Imports the user database operations.
import dao.UserDAO;
// Imports the login error and database error types.
import exception.InvalidLoginException;
import java.sql.SQLException;
// Imports the user type returned by the database.
import model.User;
// Imports Swing components used to build the window.
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
// Imports layout and font components for the login form.
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import java.awt.FlowLayout;

// Displays the login screen for existing users.
// It validates input and opens the matching role dashboard.
public class LoginFrame extends JFrame {
    // Keeps this Swing frame's serialized form compatible.
    private static final long serialVersionUID = 1L;

    // Stores the email and password entered by the user.
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    // Creates and lays out the login window.
    public LoginFrame() {
        // Sets the window title, size, close action, and screen position.
        setTitle("Freelance Task System - Login");
        setSize(400, 300);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Adds a centered title across the top of the login window.
        JLabel titleLabel = new JLabel("Freelance Task System",
                JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // Creates the login and registration buttons.
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        // Aligns labels and fields neatly in a GridBagLayout.
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints labelConstraint = new GridBagConstraints();
        labelConstraint.gridx = 0;
        labelConstraint.insets = new Insets(8, 10, 8, 8);
        labelConstraint.anchor = GridBagConstraints.LINE_END;
        GridBagConstraints fieldConstraint = new GridBagConstraints();
        fieldConstraint.gridx = 1;
        fieldConstraint.insets = new Insets(8, 0, 8, 10);
        fieldConstraint.weightx = 1;
        fieldConstraint.fill = GridBagConstraints.HORIZONTAL;

        labelConstraint.gridy = 0;
        fieldConstraint.gridy = 0;
        panel.add(new JLabel("Email:"), labelConstraint);
        panel.add(emailField, fieldConstraint);
        labelConstraint.gridy = 1;
        fieldConstraint.gridy = 1;
        panel.add(new JLabel("Password:"), labelConstraint);
        panel.add(passwordField, fieldConstraint);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        GridBagConstraints buttonConstraint = new GridBagConstraints();
        buttonConstraint.gridx = 0;
        buttonConstraint.gridy = 2;
        buttonConstraint.gridwidth = 2;
        buttonConstraint.insets = new Insets(5, 10, 10, 10);
        panel.add(buttonPanel, buttonConstraint);
        add(panel, BorderLayout.CENTER);

        // Connects each button to its action.
        loginButton.addActionListener(event -> login());
        registerButton.addActionListener(event -> new RegisterFrame().setVisible(true));
        getRootPane().setDefaultButton(loginButton);
    }

    // Checks the entered details and attempts to log in.
    private void login() {
        // Reads the entered email and password.
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Requires both fields before contacting the database.
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your email and password.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Looks up the user and shows any login or database error.
        try {
            User user = new UserDAO().login(email.trim(), password);
            openDashboard(user);
        } catch (InvalidLoginException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Shows a welcome message for the signed-in user.
    private void openDashboard(User user) {
        // Opens the client dashboard for client accounts.
        if (user instanceof model.Client) {
            new ClientDashboard(user).setVisible(true);
            dispose();
        } else if (user instanceof model.Freelancer) {
            // Opens the freelancer dashboard for freelancer accounts.
            new FreelancerDashboard(user).setVisible(true);
            dispose();
        } else if (user instanceof model.Admin) {
            // Opens the admin dashboard for administrator accounts.
            new AdminDashboard(user).setVisible(true);
            dispose();
        }
    }
}
