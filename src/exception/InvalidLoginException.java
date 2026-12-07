package exception;

// Represents an error caused by invalid login details.
// It is a checked exception for methods that verify user login.
public class InvalidLoginException extends Exception {
    // Keeps the serialized exception type compatible across versions.
    private static final long serialVersionUID = 1L;

    // Creates the exception with a message describing the problem.
    public InvalidLoginException(String message) {
        super(message);
    }
}
