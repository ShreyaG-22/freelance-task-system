package ui;

// Imports the user database operations.
import dao.UserDAO;
// Imports the database error type.
import java.sql.SQLException;
// Imports the model classes used to represent registered users.
import model.Client;
import model.Freelancer;
import model.User;
// Imports Swing components used to build the window.
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
// Imports layout and font components for the registration form.
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;

// Displays the account registration screen.
// It validates details and creates a client or freelancer account.
public class RegisterFrame extends JFrame {
    // Keeps this Swing frame's serialized form compatible.
    private static final long serialVersionUID = 1L;

    // Stores the registration details entered by the user.
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> roleBox =
            new JComboBox<>(new String[] {"CLIENT", "FREELANCER"});

    // Creates and lays out the registration window.
    public RegisterFrame() {
        // Sets the window title, size, close action, and screen position.
        setTitle("Register");
        setSize(400, 350);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Adds a centered title across the top of the registration window.
        JLabel titleLabel = new JLabel("Create Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // Creates the register and back buttons.
        JButton registerButton = new JButton("Register");
        JButton backButton = new JButton("Back");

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
        panel.add(new JLabel("Name:"), labelConstraint);
        panel.add(nameField, fieldConstraint);
        labelConstraint.gridy = 1;
        fieldConstraint.gridy = 1;
        panel.add(new JLabel("Email:"), labelConstraint);
        panel.add(emailField, fieldConstraint);
        labelConstraint.gridy = 2;
        fieldConstraint.gridy = 2;
        panel.add(new JLabel("Password:"), labelConstraint);
        panel.add(passwordField, fieldConstraint);
        labelConstraint.gridy = 3;
        fieldConstraint.gridy = 3;
        panel.add(new JLabel("Role:"), labelConstraint);
        panel.add(roleBox, fieldConstraint);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        GridBagConstraints buttonConstraint = new GridBagConstraints();
        buttonConstraint.gridx = 0;
        buttonConstraint.gridy = 4;
        buttonConstraint.gridwidth = 2;
        buttonConstraint.insets = new Insets(5, 10, 10, 10);
        panel.add(buttonPanel, buttonConstraint);
        add(panel, BorderLayout.CENTER);

        // Connects each button to its action.
        registerButton.addActionListener(event -> register());
        backButton.addActionListener(event -> dispose());
    }

    // Checks each required field and displays a message if it is invalid.
    private boolean validateInput() {
        // Requires a name.
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (name.length() > 50) {
            JOptionPane.showMessageDialog(this, "Name cannot exceed 50 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Checks that the email contains an at sign and a dot.
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (email.length() > 80) {
            JOptionPane.showMessageDialog(this, "Email cannot exceed 80 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Requires a password with at least four characters.
        String password = new String(passwordField.getPassword()).trim();
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (password.length() > 50) {
            JOptionPane.showMessageDialog(this, "Password cannot exceed 50 characters.",
                    "Invalid Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    // Checks for an existing email and saves the new user.
    private void register() {
        // Stops if any entered information is invalid.
        if (!validateInput()) {
            return;
        }

        // Reads the registration values from the form.
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Checks the database and saves the selected user type.
        try {
            UserDAO userDAO = new UserDAO();
            if (userDAO.emailExists(email)) {
                JOptionPane.showMessageDialog(this, "Email already registered",
                        "Registration Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Creates a user object based on the selected role.
            User user;
            if ("CLIENT".equals(roleBox.getSelectedItem())) {
                user = new Client(name, email, password);
            } else {
                user = new Freelancer(name, email, password);
            }

            // Shows success only when the database inserts the user.
            if (userDAO.registerUser(user)) {
                JOptionPane.showMessageDialog(this, "Registration successful!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Please try again.",
                        "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            // Displays any database error.
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
