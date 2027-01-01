package ir.ac.aut.todo.model;

/** Title of a task: 1 to 80 characters after trimming. */
public record TaskTitle(String value) {
    public static final int MAX_LENGTH = 80;

    public static TaskTitle of(String raw) {
        String value = raw.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > MAX_LENGTH) {
            throw new TodoException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        return new TaskTitle(value);
    }
}
