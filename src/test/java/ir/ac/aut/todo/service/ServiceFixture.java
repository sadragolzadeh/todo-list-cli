package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.PasswordHash;
import ir.ac.aut.todo.model.RawPassword;
import ir.ac.aut.todo.model.Username;
import ir.ac.aut.todo.repository.TaskListRepository;
import ir.ac.aut.todo.repository.TaskRepository;
import ir.ac.aut.todo.repository.UserRepository;
import ir.ac.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.ac.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.ac.aut.todo.repository.memory.InMemoryUserRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** All services on empty in-memory storage, with a clock the test can move. */
final class ServiceFixture {
    static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    static final String PASSWORD = "password-1";

    LocalDate today = TODAY;

    final UserRepository userRepository = new InMemoryUserRepository();
    final TaskListRepository listRepository = new InMemoryTaskListRepository();
    final TaskRepository taskRepository = new InMemoryTaskRepository();

    private final Clock clock = new Clock() {
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Instant instant() {
            return today.atStartOfDay().toInstant(ZoneOffset.UTC);
        }
    };

    private final Session session = new Session();
    final AccountService accounts = new AccountService(userRepository, new ReversingHasher(), session);
    final TaskListService lists = new TaskListService(listRepository, taskRepository, session);
    final TaskService tasks = new TaskService(taskRepository, listRepository, session, clock);
    final OverdueTaskService overdueTasks = new OverdueTaskService(listRepository, taskRepository, session, clock);

    /** Logs out whoever is logged in, then logs in this user, registering them if needed. */
    void actAs(String username) {
        if (accounts.currentUsername().isPresent()) {
            accounts.logout();
        }
        if (userRepository.findByUsername(new Username(username)).isEmpty()) {
            accounts.register(username, PASSWORD);
        }
        accounts.login(username, PASSWORD);
    }

    /** Fast stand-in for the real hasher. */
    private static final class ReversingHasher implements PasswordHasher {
        @Override
        public PasswordHash hash(RawPassword password) {
            return new PasswordHash(new StringBuilder(password.value()).reverse().toString());
        }

        @Override
        public boolean matches(String typedPassword, PasswordHash hash) {
            return new StringBuilder(typedPassword).reverse().toString().equals(hash.value());
        }
    }
}
