package model;

// Stores information shared by every system user.
// Subclasses provide the role-specific dashboard title.
public abstract class User {
    // Identifies this user in the database.
    private int userId;
    // Stores the user's name, email, password, and role.
    private String name;
    private String email;
    private String password;
    private String role;

    // Creates a user who has not yet been saved to the database.
    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Creates a user using information read from the database.
    public User(int userId, String name, String email, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Returns the user's database ID.
    public int getUserId() {
        return userId;
    }

    // Changes the user's database ID.
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Returns the user's name.
    public String getName() {
        return name;
    }

    // Changes the user's name.
    public void setName(String name) {
        this.name = name;
    }

    // Returns the user's email.
    public String getEmail() {
        return email;
    }

    // Changes the user's email.
    public void setEmail(String email) {
        this.email = email;
    }

    // Returns the user's password.
    public String getPassword() {
        return password;
    }

    // Changes the user's password.
    public void setPassword(String password) {
        this.password = password;
    }

    // Returns the user's role.
    public String getRole() {
        return role;
    }

    // Changes the user's role.
    public void setRole(String role) {
        this.role = role;
    }

    // Each user type provides its own dashboard title.
    public abstract String getDashboardTitle();

    // Returns a short description of this user.
    public String getDisplayInfo() {
        return name + " (" + role + ")";
    }

    // Uses the display description when this user is printed.
    @Override
    public String toString() {
        return getDisplayInfo();
    }
}
