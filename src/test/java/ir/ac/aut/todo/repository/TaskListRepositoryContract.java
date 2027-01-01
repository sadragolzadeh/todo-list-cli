package ir.ac.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.ListName;
import ir.ac.aut.todo.model.TaskList;

import org.junit.jupiter.api.Test;

import java.util.List;

/** Every implementation of TaskListRepository must pass these tests. */
abstract class TaskListRepositoryContract {
    private static final long ALI = 1;
    private static final long SARA = 2;

    private final TaskListRepository lists = createRepository();

    abstract TaskListRepository createRepository();

    @Test
    void idsAreNeverRepeated() {
        assertNotEquals(lists.nextId(), lists.nextId());
    }

    @Test
    void findsAListOnlyForItsOwner() {
        lists.save(list(10, ALI));

        assertEquals(10, lists.findByIdAndOwner(10, ALI).orElseThrow().id());
        assertTrue(lists.findByIdAndOwner(10, SARA).isEmpty());
        assertTrue(lists.findByIdAndOwner(11, ALI).isEmpty());
    }

    @Test
    void returnsTheListsOfOneOwnerInIdOrder() {
        lists.save(list(12, ALI));
        lists.save(list(11, SARA));
        lists.save(list(10, ALI));

        assertEquals(List.of(10L, 12L), lists.findByOwner(ALI).stream().map(TaskList::id).toList());
    }

    @Test
    void ownerWithoutListsGivesAnEmptyResult() {
        assertTrue(lists.findByOwner(ALI).isEmpty());
    }

    @Test
    void resultIsASnapshot() {
        lists.save(list(10, ALI));
        List<TaskList> before = lists.findByOwner(ALI);
        lists.save(list(11, ALI));

        assertEquals(1, before.size());
    }

    @Test
    void deletesOnlyTheGivenList() {
        lists.save(list(10, ALI));
        lists.save(list(11, ALI));
        lists.deleteById(10);

        assertEquals(List.of(11L), lists.findByOwner(ALI).stream().map(TaskList::id).toList());
    }

    @Test
    void deletingAnUnknownIdDoesNothing() {
        assertDoesNotThrow(() -> lists.deleteById(99));
    }

    private static TaskList list(long id, long ownerId) {
        return new TaskList(id, ownerId, new ListName("list " + id));
    }
}
