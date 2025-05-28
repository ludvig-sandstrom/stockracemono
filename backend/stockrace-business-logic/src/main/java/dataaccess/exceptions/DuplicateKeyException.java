package dataaccess.exceptions;

public class DuplicateKeyException extends DataAccessException {
    public DuplicateKeyException(String message) {
        super(message);
    }
    public DuplicateKeyException(String message, Throwable cause) {
        super(message, cause);
    }
}
