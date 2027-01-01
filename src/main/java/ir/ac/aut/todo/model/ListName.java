package ir.ac.aut.todo.model;

/** Name of a task list: 1 to 40 characters after trimming. */
public record ListName(String value) {
    public static final int MAX_LENGTH = 40;

    public static ListName of(String raw) {
        String value = raw.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > MAX_LENGTH) {
            throw new TodoException(ErrorCode.INVALID_LIST_NAME);
        }
        return new ListName(value);
    }
}
