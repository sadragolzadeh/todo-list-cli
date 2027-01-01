package ir.ac.aut.todo.model;

import static ir.ac.aut.todo.Rejections.assertRejected;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class TaskTest {
    private static final LocalDate DAY = LocalDate.of(2027, 1, 10);

    private final Task task = Task.create(7, 3, TaskTitle.of("نان"), Priority.LOW, new Deadline(DAY));

    @Test
    void startsNotDone() {
        assertEquals(TaskStatus.NOT_DONE, task.status());
    }

    @Test
    void editReturnsAChangedCopy() {
        Task edited = task.edit(TaskTitle.of("شیر"), Priority.HIGH, null);

        assertEquals("شیر", edited.title().value());
        assertEquals(Priority.HIGH, edited.priority());
        assertTrue(edited.deadline().isEmpty());
        assertEquals(7, edited.id());
        assertEquals("نان", task.title().value());
    }

    @Test
    void doneTaskCannotBeEdited() {
        Task done = task.changeStatus(TaskStatus.DONE);

        assertRejected(ErrorCode.TASK_NOT_EDITABLE, () -> done.edit(done.title(), Priority.HIGH, null));
    }

    @Test
    void currentStatusIsRejected() {
        Task done = task.changeStatus(TaskStatus.DONE);

        assertRejected(ErrorCode.STATUS_UNCHANGED, () -> task.changeStatus(TaskStatus.NOT_DONE));
        assertRejected(ErrorCode.STATUS_UNCHANGED, () -> done.changeStatus(TaskStatus.DONE));
        assertFalse(done.changeStatus(TaskStatus.NOT_DONE).isDone());
    }

    @Test
    void isOverdueOnlyAfterItsDeadlineAndWhileNotDone() {
        assertFalse(task.isOverdue(DAY));
        assertTrue(task.isOverdue(DAY.plusDays(1)));
        assertFalse(task.changeStatus(TaskStatus.DONE).isOverdue(DAY.plusDays(1)));
        assertFalse(task.edit(task.title(), task.priority(), null).isOverdue(DAY.plusDays(1)));
    }
}
