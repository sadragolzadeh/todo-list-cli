package ir.ac.aut.todo.model;

import java.time.LocalDate;

/** Day by which a task should be done. */
public record Deadline(LocalDate date) {
    /** Creates a deadline that is being set today, so it may not be in the past. */
    public static Deadline onOrAfter(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new TodoException("مهلت نمی‌تواند پیش از امروز باشد.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
