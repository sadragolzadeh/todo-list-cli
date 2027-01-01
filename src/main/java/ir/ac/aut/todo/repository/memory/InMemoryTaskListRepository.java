package ir.ac.aut.todo.repository.memory;

import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.repository.TaskListRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps task lists, sorted by id, until the program ends. */
public final class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.id(), list);
    }

    @Override
    public Optional<TaskList> findByIdAndOwner(long listId, long ownerId) {
        return Optional.ofNullable(lists.get(listId)).filter(list -> list.isOwnedBy(ownerId));
    }

    @Override
    public List<TaskList> findByOwner(long ownerId) {
        return lists.values().stream().filter(list -> list.isOwnedBy(ownerId)).toList();
    }

    @Override
    public void deleteById(long listId) {
        lists.remove(listId);
    }
}
