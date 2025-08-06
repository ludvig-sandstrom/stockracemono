package exceptions;

public class UserLoginAlreadyExistsException extends RuntimeException{
    public UserLoginAlreadyExistsException(String message) {
        super(message);
    }
    public UserLoginAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
