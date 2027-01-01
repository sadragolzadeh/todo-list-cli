package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.model.TaskList;

import java.util.List;
import java.util.Optional;

/**
 * Stores task lists.
 *
 * <p>Every method throws {@link DataAccessException} if the storage fails; the
 * stored data is then unchanged. No method accepts or returns null.
 */
public interface TaskListRepository {
    /** Returns a positive id that this repository has never returned before. */
    long nextId();

    /** Stores the list, replacing a stored list with the same id. */
    void save(TaskList list);

    /**
     * Finds a list that belongs to the given user.
     *
     * @return the list, or an empty Optional if the id does not exist or the
     *         list belongs to someone else; the two cases look the same on purpose
     */
    Optional<TaskList> findByIdAndOwner(long listId, long ownerId);

    /**
     * Finds all lists of a user.
     *
     * @return a snapshot in ascending id order, empty if the user has no lists
     */
    List<TaskList> findByOwner(long ownerId);

    /**
     * Removes the list; does nothing if the id does not exist. Tasks are not
     * touched, so the caller makes sure that the list is empty.
     */
    void deleteById(long listId);
}
