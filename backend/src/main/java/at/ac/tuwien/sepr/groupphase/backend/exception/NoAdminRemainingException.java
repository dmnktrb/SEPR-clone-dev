package at.ac.tuwien.sepr.groupphase.backend.exception;

public class NoAdminRemainingException extends RuntimeException {
    public NoAdminRemainingException() {
    }

    public NoAdminRemainingException(String message) {
        super(message);
    }

    public NoAdminRemainingException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoAdminRemainingException(Exception e) {
        super(e);
    }
}
