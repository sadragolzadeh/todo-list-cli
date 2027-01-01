package ir.ac.aut.todo.cli;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskStatus;

/** Persian wording of codes, values and tasks. */
public final class Texts {
    private Texts() {
    }

    public static String error(ErrorCode code) {
        return switch (code) {
            case USERNAME_REQUIRED -> "نام کاربری الزامی است.";
            case USERNAME_TAKEN -> "این نام کاربری قبلاً ثبت شده است.";
            case PASSWORD_REQUIRED -> "رمز عبور الزامی است.";
            case PASSWORD_TOO_SHORT -> "رمز عبور باید دست‌کم ۸ نویسه داشته باشد.";
            case INVALID_CREDENTIALS -> "نام کاربری یا رمز عبور نادرست است.";
            case LOGIN_REQUIRED -> "ابتدا وارد حساب شوید.";
            case ALREADY_LOGGED_IN -> "شما وارد حساب شده‌اید؛ ابتدا از حساب خارج شوید.";
            case NOT_FOUND -> "مورد یافت نشد.";
            case INVALID_LIST_NAME -> "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.";
            case DUPLICATE_LIST_NAME -> "فهرستی با این نام دارید.";
            case LIST_NOT_EMPTY -> "فقط فهرست خالی قابل حذف است؛ این فهرست هنوز کار دارد.";
            case INVALID_TASK_TITLE -> "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.";
            case DEADLINE_IN_PAST -> "مهلت نمی‌تواند پیش از امروز باشد.";
            case TASK_NOT_EDITABLE -> "فقط کار انجام‌نشده قابل ویرایش است.";
            case STATUS_UNCHANGED -> "کار هم‌اکنون در همین وضعیت است.";
            case DATA_ACCESS_FAILED -> "خطا در دسترسی به داده‌ها؛ دوباره تلاش کنید.";
        };
    }

    public static String priority(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    public static String status(TaskStatus status) {
        return switch (status) {
            case DONE -> "انجام‌شده";
            case NOT_DONE -> "انجام‌نشده";
        };
    }

    public static String task(Task task) {
        return "شناسه: " + task.id() + " | عنوان: " + task.title().value()
                + " | اولویت: " + priority(task.priority())
                + " | مهلت: " + task.deadline().map(deadline -> deadline.date().toString()).orElse("بدون مهلت");
    }
}
