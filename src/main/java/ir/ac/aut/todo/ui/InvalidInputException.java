package ir.ac.aut.todo.ui;

/** The typed text could not be understood; the message is shown to the user. */
class InvalidInputException extends RuntimeException {
    InvalidInputException(String message) {
        super(message);
    }
}
