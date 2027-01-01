package ir.ac.aut.todo.model;

/** Title of a task: 1 to 80 characters after trimming. */
public record TaskTitle(String value) {
    public static final int MAX_LENGTH = 80;

    public static TaskTitle of(String raw) {
        String value = raw.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > MAX_LENGTH) {
            throw new TodoException(ErrorCode.INVALID_TASK_TITLE);
        }
        return new TaskTitle(value);
    }
}
