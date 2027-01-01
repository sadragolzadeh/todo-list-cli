package ir.ac.aut.todo.cli;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.TaskStatus;
import ir.ac.aut.todo.model.TodoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Set;

/** Turns typed text into values. Business rules are left to the services. */
public final class InputParser {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final Set<String> YES = Set.of("بله", "y", "yes");

    private InputParser() {
    }

    public static long id(String text) {
        String digits = option(text);
        if (!digits.matches("-?[0-9]+")) {
            throw new InvalidInputException("شناسه باید یک عدد صحیح باشد.");
        }
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException tooLarge) {
            throw new TodoException(ErrorCode.NOT_FOUND);
        }
    }

    public static Priority priority(String text) {
        return switch (option(text)) {
            case "1", "کم" -> Priority.LOW;
            case "2", "متوسط" -> Priority.MEDIUM;
            case "3", "زیاد" -> Priority.HIGH;
            default -> throw new InvalidInputException("اولویت باید کم، متوسط یا زیاد باشد.");
        };
    }

    public static TaskStatus status(String text) {
        return switch (option(text)) {
            case "1", "انجام‌شده" -> TaskStatus.DONE;
            case "2", "انجام‌نشده" -> TaskStatus.NOT_DONE;
            default -> throw new InvalidInputException("وضعیت باید انجام‌شده یا انجام‌نشده باشد.");
        };
    }

    public static LocalDate date(String text) {
        try {
            return LocalDate.parse(option(text), DATE);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("مهلت باید یک تاریخ معتبر میلادی به شکل YYYY-MM-DD باشد.");
        }
    }

    /** Only a clear yes counts as one. */
    public static boolean isYes(String text) {
        return YES.contains(text.strip().toLowerCase());
    }

    /** Trims the text and lets users type numbers with a Persian or Arabic keyboard. */
    static String option(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }
}
