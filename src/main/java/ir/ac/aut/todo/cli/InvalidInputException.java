package ir.ac.aut.todo.cli;

/** The typed text could not be understood; the message is shown to the user. */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
