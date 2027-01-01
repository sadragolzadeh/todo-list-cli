package ir.ac.aut.todo.service;

import static ir.ac.aut.todo.Rejections.assertRejected;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class TaskListServiceTest {
    private final ServiceFixture app = new ServiceFixture();

    @BeforeEach
    void logIn() {
        app.actAs("ali");
    }

    @Test
    void nameIsUniquePerUserAfterTrimming() {
        app.lists.createList("خرید");

        assertRejected(ErrorCode.DUPLICATE_LIST_NAME, () -> app.lists.createList(" خرید "));
        assertEquals(1, app.lists.summaries().size());
        app.actAs("sara");
        app.lists.createList("خرید");
    }

    @Test
    void summaryCountsOnlyTasksThatAreNotDone() {
        long shopping = app.lists.createList("خرید").id();
        app.lists.createList("خالی");
        long bread = app.tasks.addTask(shopping, "نان", Priority.LOW, null).id();
        app.tasks.addTask(shopping, "شیر", Priority.LOW, null);
        assertEquals(List.of(2L, 0L), remaining());

        app.tasks.changeStatus(bread, TaskStatus.DONE);
        assertEquals(List.of(1L, 0L), remaining());

        app.tasks.changeStatus(bread, TaskStatus.NOT_DONE);
        assertEquals(List.of(2L, 0L), remaining());
    }

    @Test
    void onlyAnEmptyListCanBeDeleted() {
        long list = app.lists.createList("خرید").id();
        long task = app.tasks.addTask(list, "نان", Priority.LOW, null).id();
        app.tasks.changeStatus(task, TaskStatus.DONE);

        assertRejected(ErrorCode.LIST_NOT_EMPTY, () -> app.lists.deleteList(list));
        assertEquals(1, app.tasks.tasksOf(list).size());

        app.tasks.deleteTask(task);
        app.lists.deleteList(list);
        assertTrue(app.lists.summaries().isEmpty());
    }

    @Test
    void someoneElsesListLooksLikeAMissingOne() {
        long list = app.lists.createList("خرید").id();
        app.actAs("sara");

        assertRejected(ErrorCode.NOT_FOUND, () -> app.lists.getList(list));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.lists.deleteList(list));
        assertRejected(ErrorCode.NOT_FOUND, () -> app.lists.deleteList(999));
        app.actAs("ali");
        assertEquals(1, app.lists.summaries().size());
    }

    private List<Long> remaining() {
        return app.lists.summaries().stream().map(TaskListSummary::remainingTasks).toList();
    }
}
