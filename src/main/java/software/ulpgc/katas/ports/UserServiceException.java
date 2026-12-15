package software.ulpgc.katas.ports;

public class UserServiceException extends Exception {
    public enum Reason { HTTP_ERROR, CONNECTION_FAILED, TIMEOUT, INVALID_JSON }

    private final Reason reason;

    public UserServiceException(Reason reason, String message) {
        this(reason, message, null);
    }

    public UserServiceException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
