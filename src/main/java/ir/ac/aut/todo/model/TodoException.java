package ir.ac.aut.todo.model;

/** A request was rejected; the message explains why to the user. */
public class TodoException extends RuntimeException {
    public TodoException(String message) {
        super(message);
    }
}
