package ir.ac.aut.todo.repository.memory;

import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.repository.TaskRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps tasks, sorted by id, until the program ends. */
public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), task);
    }

    @Override
    public Optional<Task> findById(long taskId) {
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public List<Task> findByListId(long listId) {
        return tasks.values().stream().filter(task -> task.listId() == listId).toList();
    }

    @Override
    public void deleteById(long taskId) {
        tasks.remove(taskId);
    }
}
