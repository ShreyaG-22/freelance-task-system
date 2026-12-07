package model;

// Represents a freelancer who applies for tasks.
// It uses the FREELANCER role and a freelancer dashboard title.
public class Freelancer extends User {
    // Creates a freelancer who has not yet been saved to the database.
    public Freelancer(String name, String email, String password) {
        super(name, email, password, "FREELANCER");
    }

    // Creates a freelancer using information read from the database.
    public Freelancer(int userId, String name, String email, String password) {
        super(userId, name, email, password, "FREELANCER");
    }

    // Returns the title for this freelancer's dashboard.
    @Override
    public String getDashboardTitle() {
        return "Freelancer Dashboard - " + getName();
    }
}
