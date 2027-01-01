package ir.ac.aut.todo.repository.memory;

import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.model.Username;
import ir.ac.aut.todo.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps users until the program ends. */
public final class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> users = new HashMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(user -> user.username().equals(username)).findFirst();
    }
}
