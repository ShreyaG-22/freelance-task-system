// Imports Swing tools for starting the window safely.
import javax.swing.SwingUtilities;
// Imports Swing tools for changing the application style.
import javax.swing.UIManager;
// Imports the font class used for default component fonts.
import java.awt.Font;
// Imports the login window.
import ui.LoginFrame;

// Starts the Freelance Task System application.
// Opens the login window on Swing's event thread.
public class Main {
    // Starts the login window on Swing's event thread.
    public static void main(String[] args) {
        // Uses the operating system's Swing appearance when it is available.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Prints a simple message if the system style cannot be applied.
            System.err.println(e.getMessage());
        }

        // Sets a clear default font for common Swing components.
        UIManager.put("Button.font",
                new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("Label.font",
                new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TextField.font",
                new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.font",
                new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TableHeader.font",
                new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TabbedPane.font",
                new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TextArea.font",
                new Font("Segoe UI", Font.PLAIN, 13));

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
