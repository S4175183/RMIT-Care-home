package carehome.exception;

/**
 * Exception thrown when a user attempts an unauthorized action.
 * Used to enforce role-based access control.
 */
public class AuthorizationException extends RuntimeException {
    
    // Constructs an AuthorizationException with the specified detail message
    public AuthorizationException(String message) {
        super(message);
    }
}

