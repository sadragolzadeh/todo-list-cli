package ir.ac.aut.todo.model;

import java.time.LocalDate;
import java.util.Optional;

/**
 * A to-do item in one list. Instances are immutable: a change returns a new
 * task, so a rejected change can never leave a half-updated one behind.
 */
public final class Task {
    private final long id;
    private final long listId;
    private final TaskTitle title;
    private final Priority priority;
    private final Deadline deadline;
    private final TaskStatus status;

    private Task(long id, long listId, TaskTitle title, Priority priority, Deadline deadline, TaskStatus status) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
    }

    /** Creates a task that is not done yet. A null deadline means "no deadline". */
    public static Task create(long id, long listId, TaskTitle title, Priority priority, Deadline deadline) {
        return new Task(id, listId, title, priority, deadline, TaskStatus.NOT_DONE);
    }

    public long id() {
        return id;
    }

    public long listId() {
        return listId;
    }

    public TaskTitle title() {
        return title;
    }

    public Priority priority() {
        return priority;
    }

    public Optional<Deadline> deadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus status() {
        return status;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public void ensureEditable() {
        if (isDone()) {
            throw new TodoException("فقط کار انجام‌نشده قابل ویرایش است.");
        }
    }

    public Task edit(TaskTitle title, Priority priority, Deadline deadline) {
        ensureEditable();
        return new Task(id, listId, title, priority, deadline, status);
    }

    public Task changeStatus(TaskStatus newStatus) {
        if (newStatus == status) {
            throw new TodoException("کار هم‌اکنون در همین وضعیت است.");
        }
        return new Task(id, listId, title, priority, deadline, newStatus);
    }

    public boolean isOverdue(LocalDate today) {
        return !isDone() && deadline != null && deadline.isBefore(today);
    }
}
