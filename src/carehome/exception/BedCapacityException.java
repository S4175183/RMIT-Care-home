package carehome.exception;

/**
 * Exception thrown when attempting to assign a resident to a bed that is unavailable.
 * Used to enforce bed capacity limits (e.g., isolation bed availability).
 */
public class BedCapacityException extends RuntimeException {
    
    // Constructs a BedCapacityException with the specified detail message
    public BedCapacityException(String message) {
        super(message);
    }
}

