package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.RawPassword;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.model.Username;
import ir.ac.aut.todo.repository.UserRepository;

import java.util.Optional;

/** Registration, login and logout (stories 1 to 3). */
public final class AccountService {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AccountService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    /** Creates an account and returns its username; the guest is not logged in yet. */
    public Username register(String rawUsername, String rawPassword) {
        session.requireGuest();
        Username username = Username.of(rawUsername);
        RawPassword password = RawPassword.of(rawPassword);
        if (users.findByUsername(username).isPresent()) {
            throw new TodoException(ErrorCode.USERNAME_TAKEN);
        }
        users.save(new User(users.nextId(), username, hasher.hash(password)));
        return username;
    }

    /** Logs in. The rejection does not reveal whether the username exists. */
    public void login(String rawUsername, String rawPassword) {
        session.requireGuest();
        User user = users.findByUsername(new Username(rawUsername.strip()))
                .filter(found -> hasher.matches(rawPassword, found.passwordHash()))
                .orElseThrow(() -> new TodoException(ErrorCode.INVALID_CREDENTIALS));
        session.start(user);
    }

    public void logout() {
        session.requireId();
        session.end();
    }

    /** Returns the username of the logged-in user, or an empty Optional for a guest. */
    public Optional<Username> currentUsername() {
        return session.username();
    }
}
