package util;

// Imports the notification database operations.
import dao.NotificationDAO;
// Imports JDBC error handling.
import java.sql.SQLException;
// Imports Swing tools for running UI updates safely.
import javax.swing.SwingUtilities;

// Checks unread notifications in a background thread.
// It calls a Swing callback when the unread count changes.
public class NotificationThread extends Thread {
    // Stores the user whose unread notifications should be checked.
    private final int userId;
    // Stores the UI code that should run when the count changes.
    private final Runnable onChange;
    // Stores the most recently observed unread count.
    private int lastCount = -1;
    // Controls whether the background loop should continue running.
    private volatile boolean running = true;

    // Creates a daemon notification checker for one user.
    public NotificationThread(int userId, Runnable onChange) {
        this.userId = userId;
        this.onChange = onChange;
        setDaemon(true);
    }

    // Checks the unread count regularly while this thread is running.
    @Override
    public void run() {
        // Continues checking until stopThread() sets running to false.
        while (running) {
            try {
                // Gets the latest unread notification count from the database.
                int count = new NotificationDAO().getUnreadCount(userId);

                // Runs the UI callback only when the count has changed.
                if (count != lastCount) {
                    lastCount = count;
                    SwingUtilities.invokeLater(onChange);
                }
            } catch (SQLException e) {
                // Reports database errors but keeps the loop running.
                System.err.println(e.getMessage());
            }

            try {
                // Waits five seconds before checking the count again.
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                // Stops the loop when this thread is interrupted.
                running = false;
            }
        }
    }

    // Stops this background notification checker.
    public void stopThread() {
        running = false;
        interrupt();
    }
}
