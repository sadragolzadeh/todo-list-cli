package ir.ac.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskStatus;
import ir.ac.aut.todo.model.TaskTitle;

import org.junit.jupiter.api.Test;

import java.util.List;

/** Every implementation of TaskRepository must pass these tests. */
abstract class TaskRepositoryContract {
    private final TaskRepository tasks = createRepository();

    abstract TaskRepository createRepository();

    @Test
    void idsAreNeverRepeated() {
        assertNotEquals(tasks.nextId(), tasks.nextId());
    }

    @Test
    void findsASavedTaskById() {
        tasks.save(task(5, 1));

        assertEquals(5, tasks.findById(5).orElseThrow().id());
        assertTrue(tasks.findById(6).isEmpty());
    }

    @Test
    void savingTheSameIdReplacesTheTask() {
        tasks.save(task(5, 1));
        tasks.save(task(5, 1).changeStatus(TaskStatus.DONE));

        assertEquals(1, tasks.findByListId(1).size());
        assertTrue(tasks.findById(5).orElseThrow().isDone());
    }

    @Test
    void returnsTheTasksOfOneListInIdOrder() {
        tasks.save(task(7, 1));
        tasks.save(task(6, 2));
        tasks.save(task(5, 1));

        assertEquals(List.of(5L, 7L), tasks.findByListId(1).stream().map(Task::id).toList());
    }

    @Test
    void listWithoutTasksGivesAnEmptyResult() {
        assertTrue(tasks.findByListId(1).isEmpty());
    }

    @Test
    void resultIsASnapshot() {
        tasks.save(task(5, 1));
        List<Task> before = tasks.findByListId(1);
        tasks.deleteById(5);

        assertEquals(1, before.size());
    }

    @Test
    void deletesOnlyTheGivenTask() {
        tasks.save(task(5, 1));
        tasks.save(task(6, 1));
        tasks.deleteById(5);

        assertEquals(List.of(6L), tasks.findByListId(1).stream().map(Task::id).toList());
    }

    @Test
    void deletingAnUnknownIdDoesNothing() {
        assertDoesNotThrow(() -> tasks.deleteById(99));
    }

    private static Task task(long id, long listId) {
        return Task.create(id, listId, new TaskTitle("task " + id), Priority.LOW, null);
    }
}
