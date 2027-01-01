package ir.ac.aut.todo.model;

/** Reasons for rejecting a request. The user interface decides how to word them. */
public enum ErrorCode {
    USERNAME_REQUIRED,
    USERNAME_TAKEN,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    INVALID_CREDENTIALS,
    LOGIN_REQUIRED,
    ALREADY_LOGGED_IN,
    NOT_FOUND,
    INVALID_LIST_NAME,
    DUPLICATE_LIST_NAME,
    LIST_NOT_EMPTY,
    INVALID_TASK_TITLE,
    DEADLINE_IN_PAST,
    TASK_NOT_EDITABLE,
    STATUS_UNCHANGED,
    DATA_ACCESS_FAILED
}
