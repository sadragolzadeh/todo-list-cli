package ir.ac.aut.todo.model;

/** A password chosen at registration, before it is hashed. */
public record RawPassword(String value) {
    public static final int MIN_LENGTH = 8;

    public static RawPassword of(String raw) {
        if (raw.isEmpty()) {
            throw new TodoException("رمز عبور الزامی است.");
        }
        if (raw.codePointCount(0, raw.length()) < MIN_LENGTH) {
            throw new TodoException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        return new RawPassword(raw);
    }

    /** Keeps the password out of logs and error messages. */
    @Override
    public String toString() {
        return "RawPassword[hidden]";
    }
}
