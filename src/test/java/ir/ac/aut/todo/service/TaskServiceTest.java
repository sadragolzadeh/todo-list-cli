package ir.ac.aut.todo.service;

import static ir.ac.aut.todo.Rejections.assertRejected;
import static ir.ac.aut.todo.service.ServiceFixture.TODAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.Deadline;
import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

class TaskServiceTest {
    private final ServiceFixture app = new ServiceFixture();
    private long list;
    private long task;

    @BeforeEach
    void createTask() {
        app.actAs("ali");
        list = app.lists.createList("خرید").id();
        task = app.tasks.addTask(list, " نان ", Priority.LOW, TODAY).id();
    }

    @Test
    void newTaskIsNotDoneAndMayRepeatATitle() {
        Task second = app.tasks.addTask(list, "نان", Priority.HIGH, null);

        assertEquals(TaskStatus.NOT_DONE, second.status());
        assertEquals("نان", app.tasks.getTask(task).title().value());
        assertEquals(2, app.tasks.tasksOf(list).size());
    }

    @Test
    void rejectedTaskIsNotStored() {
        assertRejected(ErrorCode.INVALID_TASK_TITLE, () -> app.tasks.addTask(list, " ", Priority.LOW, null));
        assertRejected(ErrorCode.DEADLINE_IN_PAST,
                () -> app.tasks.addTask(list, "شیر", Priority.LOW, TODAY.minusDays(1)));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.addTask(999, "شیر", Priority.LOW, null));
        assertEquals(1, app.tasks.tasksOf(list).size());
    }

    @Test
    void editChangesOnlyTheGivenValues() {
        app.tasks.editTask(task,
                new TaskChanges(Optional.empty(), Optional.of(Priority.HIGH), new DeadlineChange.Remove()));

        Task edited = app.tasks.getTask(task);
        assertEquals("نان", edited.title().value());
        assertEquals(Priority.HIGH, edited.priority());
        assertTrue(edited.deadline().isEmpty());
    }

    @Test
    void oneInvalidValueRejectsTheWholeEdit() {
        Task before = app.tasks.getTask(task);

        assertRejected(ErrorCode.DEADLINE_IN_PAST, () -> app.tasks.editTask(task, new TaskChanges(
                Optional.of("شیر"), Optional.of(Priority.HIGH), new DeadlineChange.MoveTo(TODAY.minusDays(1)))));
        assertSame(before, app.tasks.getTask(task));
    }

    @Test
    void overdueTaskKeepsItsDeadlineWhenOnlyTheTitleChanges() {
        app.today = TODAY.plusDays(5);
        app.tasks.editTask(task,
                new TaskChanges(Optional.of("شیر"), Optional.empty(), new DeadlineChange.Keep()));

        assertEquals(Optional.of(new Deadline(TODAY)), app.tasks.getTask(task).deadline());
    }

    @Test
    void doneTaskCannotBeEditedButCanBeDeleted() {
        app.tasks.changeStatus(task, TaskStatus.DONE);

        assertRejected(ErrorCode.TASK_NOT_EDITABLE, () -> app.tasks.getEditableTask(task));
        assertRejected(ErrorCode.TASK_NOT_EDITABLE, () -> app.tasks.editTask(task,
                new TaskChanges(Optional.of("شیر"), Optional.empty(), new DeadlineChange.Keep())));
        app.tasks.deleteTask(task);
        assertTrue(app.tasks.tasksOf(list).isEmpty());
    }

    @Test
    void settingTheCurrentStatusIsRejected() {
        assertRejected(ErrorCode.STATUS_UNCHANGED, () -> app.tasks.changeStatus(task, TaskStatus.NOT_DONE));
    }

    @Test
    void someoneElsesTaskLooksLikeAMissingOne() {
        app.actAs("sara");

        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.tasksOf(list));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.addTask(list, "شیر", Priority.LOW, null));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.getTask(task));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.changeStatus(task, TaskStatus.DONE));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.deleteTask(task));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.tasks.getTask(999));
        app.actAs("ali");
        assertEquals(TaskStatus.NOT_DONE, app.tasks.getTask(task).status());
    }
}
