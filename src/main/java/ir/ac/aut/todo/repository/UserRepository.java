package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.model.Username;

import java.util.Optional;

/**
 * Stores user accounts.
 *
 * <p>Every method throws {@link DataAccessException} if the storage fails; the
 * stored data is then unchanged. No method accepts or returns null.
 */
public interface UserRepository {
    /** Returns a positive id that this repository has never returned before. */
    long nextId();

    /**
     * Stores the user, replacing a stored user with the same id. The caller
     * makes sure that no other user has the same username.
     */
    void save(User user);

    /**
     * Finds the user with exactly this username (case-sensitive).
     *
     * @return the user, or an empty Optional if there is none
     */
    Optional<User> findByUsername(Username username);
}
