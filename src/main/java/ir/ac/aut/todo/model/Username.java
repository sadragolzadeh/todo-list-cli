package ir.ac.aut.todo.model;

/** Account name, without surrounding whitespace. */
public record Username(String value) {
    public static Username of(String raw) {
        String value = raw.strip();
        if (value.isEmpty()) {
            throw new TodoException("نام کاربری الزامی است.");
        }
        return new Username(value);
    }
}
