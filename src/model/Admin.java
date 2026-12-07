package model;

// Represents an administrator of the system.
// It uses the ADMIN role and an admin dashboard title.
public class Admin extends User {
    // Creates an admin who has not yet been saved to the database.
    public Admin(String name, String email, String password) {
        super(name, email, password, "ADMIN");
    }

    // Creates an admin using information read from the database.
    public Admin(int userId, String name, String email, String password) {
        super(userId, name, email, password, "ADMIN");
    }

    // Returns the title for this admin's dashboard.
    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard - " + getName();
    }
}
