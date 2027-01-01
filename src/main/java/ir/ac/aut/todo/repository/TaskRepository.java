package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Stores tasks.
 *
 * <p>Every method throws {@link DataAccessException} if the storage fails; the
 * stored data is then unchanged. No method accepts or returns null.
 */
public interface TaskRepository {
    /** Returns a positive id that this repository has never returned before. */
    long nextId();

    /** Stores the task, replacing a stored task with the same id. */
    void save(Task task);

    /**
     * Finds a task by its id, whoever owns it.
     *
     * @return the task, or an empty Optional if the id does not exist
     */
    Optional<Task> findById(long taskId);

    /**
     * Finds all tasks of a list, done or not.
     *
     * @return a snapshot in ascending id order, empty if the list has no tasks
     *         or does not exist
     */
    List<Task> findByListId(long listId);

    /** Removes the task; does nothing if the id does not exist. */
    void deleteById(long taskId);
}
