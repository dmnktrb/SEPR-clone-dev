package at.ac.tuwien.sepr.groupphase.backend.exception;

public class BannFailedException extends RuntimeException {
    public BannFailedException() {
    }

    public BannFailedException(String message) {
        super(message);
    }

    public BannFailedException(String message, Throwable cause) {
        super(message, cause);
    }

    public BannFailedException(Exception e) {
        super(e);
    }
}
