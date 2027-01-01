package ir.ac.aut.todo.service;

import static ir.ac.aut.todo.service.ServiceFixture.TODAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class OverdueTaskServiceTest {
    private final ServiceFixture app = new ServiceFixture();

    @BeforeEach
    void logIn() {
        app.actAs("ali");
    }

    @Test
    void sortsByDeadlineAndThenByIdAcrossLists() {
        long shopping = app.lists.createList("خرید").id();
        long university = app.lists.createList("دانشگاه").id();
        long later = app.tasks.addTask(university, "تمرین", Priority.LOW, TODAY.plusDays(2)).id();
        long laterToo = app.tasks.addTask(shopping, "نان", Priority.HIGH, TODAY.plusDays(2)).id();
        long oldest = app.tasks.addTask(university, "پروژه", Priority.LOW, TODAY.plusDays(1)).id();
        app.today = TODAY.plusDays(3);

        List<OverdueTask> overdue = app.overdueTasks.overdueTasks();

        assertEquals(List.of(oldest, later, laterToo), overdue.stream().map(item -> item.task().id()).toList());
        assertEquals(List.of("دانشگاه", "دانشگاه", "خرید"),
                overdue.stream().map(item -> item.listName().value()).toList());
    }

    @Test
    void leavesOutDoneTasksAndTasksThatAreNotLate() {
        long list = app.lists.createList("خرید").id();
        long done = app.tasks.addTask(list, "نان", Priority.LOW, TODAY).id();
        app.tasks.addTask(list, "شیر", Priority.LOW, null);
        app.tasks.addTask(list, "میوه", Priority.LOW, TODAY.plusDays(1));
        app.tasks.changeStatus(done, TaskStatus.DONE);
        app.today = TODAY.plusDays(1);

        assertTrue(app.overdueTasks.overdueTasks().isEmpty());
    }

    @Test
    void leavesOutTasksOfOtherUsers() {
        app.tasks.addTask(app.lists.createList("خرید").id(), "نان", Priority.LOW, TODAY);
        app.today = TODAY.plusDays(1);
        app.actAs("sara");

        assertTrue(app.overdueTasks.overdueTasks().isEmpty());
    }
}
