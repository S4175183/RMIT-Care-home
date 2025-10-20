package carehome.exception;

/**
 * Exception thrown when a staff member attempts an action while not rostered.
 * Used to enforce shift compliance and roster validation.
 */
public class RosterException extends RuntimeException {
    
    // Constructs a RosterException with the specified detail message
    public RosterException(String message) {
        super(message);
    }
}

