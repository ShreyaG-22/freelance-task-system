package model;

// Represents a client who creates tasks.
// It uses the CLIENT role and a client dashboard title.
public class Client extends User {
    // Creates a client who has not yet been saved to the database.
    public Client(String name, String email, String password) {
        super(name, email, password, "CLIENT");
    }

    // Creates a client using information read from the database.
    public Client(int userId, String name, String email, String password) {
        super(userId, name, email, password, "CLIENT");
    }

    // Returns the title for this client's dashboard.
    @Override
    public String getDashboardTitle() {
        return "Client Dashboard - " + getName();
    }
}
