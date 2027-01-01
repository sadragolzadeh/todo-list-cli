package ir.ac.aut.todo.ui;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.model.TaskStatus;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.service.TodoService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Set;

/** Numbered text menu. Option numbers match the user story numbers. */
public class ConsoleUi {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final Set<String> YES = Set.of("بله", "y", "yes");

    private final TodoService service;
    private final BufferedReader in;
    private final PrintWriter out;

    public ConsoleUi(TodoService service, BufferedReader in, PrintWriter out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("به برنامهٔ مدیریت کارهای روزانه خوش آمدید.");
        try {
            while (true) {
                printMenu();
                String choice = latinDigits(ask("انتخاب شما: ")).strip();
                if (choice.equals("0")) {
                    break;
                }
                try {
                    handle(choice);
                } catch (TodoException e) {
                    out.println("خطا: " + Texts.error(e.code()));
                } catch (InvalidInputException e) {
                    out.println("خطا: " + e.getMessage());
                }
            }
        } catch (EndOfInput e) {
            out.println();
        }
        out.println("خدانگهدار.");
        out.flush();
    }

    private void printMenu() {
        out.println();
        if (service.isLoggedIn()) {
            out.println("--- کاربر: " + service.currentUser().username().value() + " ---");
            out.println(" 3) خروج از حساب");
            out.println(" 4) ایجاد فهرست");
            out.println(" 5) مشاهدهٔ فهرست‌ها");
            out.println(" 6) حذف فهرست");
            out.println(" 7) افزودن کار");
            out.println(" 8) مشاهدهٔ کارهای یک فهرست");
            out.println(" 9) ویرایش کار");
            out.println("10) تغییر وضعیت کار");
            out.println("11) حذف کار");
            out.println("12) مشاهدهٔ کارهای عقب‌افتاده");
        } else {
            out.println("--- مهمان ---");
            out.println(" 1) ثبت‌نام");
            out.println(" 2) ورود");
        }
        out.println(" 0) پایان برنامه");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> createList();
            case "5" -> showLists();
            case "6" -> deleteList();
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdueTasks();
            default -> throw new InvalidInputException("گزینهٔ نامعتبر است.");
        }
    }

    private void register() {
        requireGuest();
        User user = service.register(ask("نام کاربری: "), ask("رمز عبور (دست‌کم ۸ نویسه): "));
        out.println("حساب «" + user.username().value() + "» ساخته شد. اکنون می‌توانید وارد شوید.");
    }

    private void login() {
        requireGuest();
        service.login(ask("نام کاربری: "), ask("رمز عبور: "));
        out.println("خوش آمدید، " + service.currentUser().username().value() + ".");
    }

    private void logout() {
        requireUser();
        service.logout();
        out.println("از حساب خارج شدید.");
    }

    private void createList() {
        requireUser();
        TaskList list = service.createList(ask("نام فهرست: "));
        out.println("فهرست «" + list.name().value() + "» با شناسهٔ " + list.id() + " ساخته شد.");
    }

    private void showLists() {
        requireUser();
        List<TaskList> lists = service.myLists();
        if (lists.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
            return;
        }
        for (TaskList list : lists) {
            out.println("شناسه: " + list.id() + " | نام: " + list.name().value()
                    + " | کارهای انجام‌نشده: " + service.countRemaining(list.id()));
        }
    }

    private void deleteList() {
        requireUser();
        long id = askId("شناسهٔ فهرست: ");
        service.deleteList(id);
        out.println("فهرست حذف شد.");
    }

    private void addTask() {
        requireUser();
        TaskList list = service.getList(askId("شناسهٔ فهرست: "));
        String title = ask("عنوان کار: ");
        Priority priority = parsePriority(ask("اولویت (1: کم، 2: متوسط، 3: زیاد): "));
        String deadlineText = ask("مهلت به میلادی YYYY-MM-DD (خالی: بدون مهلت): ");
        LocalDate deadline = deadlineText.isBlank() ? null : parseDate(deadlineText);
        Task task = service.addTask(list.id(), title, priority, deadline);
        out.println("کار با شناسهٔ " + task.id() + " به فهرست «" + list.name().value() + "» اضافه شد.");
    }

    private void showTasks() {
        requireUser();
        TaskList list = service.getList(askId("شناسهٔ فهرست: "));
        List<Task> tasks = service.tasksOf(list.id());
        out.println("فهرست «" + list.name().value() + "»:");
        if (tasks.isEmpty()) {
            out.println("این فهرست خالی است.");
            return;
        }
        for (Task task : tasks) {
            out.println(describe(task) + " | وضعیت: " + statusText(task.status()));
        }
    }

    private void editTask() {
        requireUser();
        Task task = service.getEditableTask(askId("شناسهٔ کار: "));
        out.println(describe(task));
        String title = ask("عنوان جدید (خالی: بدون تغییر): ");
        String priorityText = ask("اولویت جدید (1: کم، 2: متوسط، 3: زیاد، خالی: بدون تغییر): ");
        Priority priority = priorityText.isBlank() ? null : parsePriority(priorityText);
        String deadlineText = ask("مهلت جدید YYYY-MM-DD (خالی: بدون تغییر، -: حذف مهلت): ");
        boolean removeDeadline = deadlineText.strip().equals("-");
        LocalDate deadline = deadlineText.isBlank() || removeDeadline ? null : parseDate(deadlineText);
        service.editTask(task.id(), title.isEmpty() ? null : title, priority, deadline, removeDeadline);
        out.println("کار ویرایش شد.");
    }

    private void changeStatus() {
        requireUser();
        Task task = service.getTask(askId("شناسهٔ کار: "));
        out.println("کار «" + task.title().value() + "» اکنون " + statusText(task.status()) + " است.");
        TaskStatus status = parseStatus(ask("وضعیت جدید (1: انجام‌شده، 2: انجام‌نشده): "));
        service.changeStatus(task.id(), status);
        out.println("وضعیت کار به «" + statusText(status) + "» تغییر کرد.");
    }

    private void deleteTask() {
        requireUser();
        Task task = service.getTask(askId("شناسهٔ کار: "));
        String answer = ask("کار «" + task.title().value() + "» حذف شود؟ (بله/خیر): ");
        if (!YES.contains(answer.strip().toLowerCase())) {
            out.println("حذف لغو شد.");
            return;
        }
        service.deleteTask(task.id());
        out.println("کار حذف شد.");
    }

    private void showOverdueTasks() {
        requireUser();
        List<Task> tasks = service.overdueTasks();
        if (tasks.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        for (Task task : tasks) {
            out.println(describe(task) + " | فهرست: " + service.getList(task.listId()).name().value());
        }
    }

    private void requireUser() {
        if (!service.isLoggedIn()) {
            throw new TodoException(ErrorCode.LOGIN_REQUIRED);
        }
    }

    private void requireGuest() {
        if (service.isLoggedIn()) {
            throw new TodoException(ErrorCode.ALREADY_LOGGED_IN);
        }
    }

    private static String describe(Task task) {
        return "شناسه: " + task.id() + " | عنوان: " + task.title().value()
                + " | اولویت: " + priorityText(task.priority())
                + " | مهلت: " + task.deadline().map(d -> DATE.format(d.date())).orElse("بدون مهلت");
    }

    private static String priorityText(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    private static String statusText(TaskStatus status) {
        return switch (status) {
            case DONE -> "انجام‌شده";
            case NOT_DONE -> "انجام‌نشده";
        };
    }

    private static Priority parsePriority(String text) {
        return switch (latinDigits(text).strip()) {
            case "1", "کم" -> Priority.LOW;
            case "2", "متوسط" -> Priority.MEDIUM;
            case "3", "زیاد" -> Priority.HIGH;
            default -> throw new InvalidInputException("اولویت باید کم، متوسط یا زیاد باشد.");
        };
    }

    private static TaskStatus parseStatus(String text) {
        return switch (latinDigits(text).strip()) {
            case "1", "انجام‌شده" -> TaskStatus.DONE;
            case "2", "انجام‌نشده" -> TaskStatus.NOT_DONE;
            default -> throw new InvalidInputException("وضعیت باید انجام‌شده یا انجام‌نشده باشد.");
        };
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(latinDigits(text).strip(), DATE);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("مهلت باید یک تاریخ معتبر میلادی به شکل YYYY-MM-DD باشد.");
        }
    }

    private long askId(String prompt) {
        String text = latinDigits(ask(prompt)).strip();
        if (!text.matches("-?[0-9]+")) {
            throw new InvalidInputException("شناسه باید یک عدد صحیح باشد.");
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new TodoException(ErrorCode.NOT_FOUND);
        }
    }

    /** Lets users type numbers with a Persian or Arabic keyboard. */
    private static String latinDigits(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInput();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static class EndOfInput extends RuntimeException {
    }
}
