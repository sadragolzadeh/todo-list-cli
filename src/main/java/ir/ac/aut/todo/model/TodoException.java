package ir.ac.aut.todo.model;

/** A request was rejected; the code tells why. */
public class TodoException extends RuntimeException {
    private final ErrorCode code;

    public TodoException(ErrorCode code) {
        this(code, null);
    }

    public TodoException(ErrorCode code, Throwable cause) {
        super(code.name(), cause);
        this.code = code;
    }

    public ErrorCode code() {
        return code;
    }
}
