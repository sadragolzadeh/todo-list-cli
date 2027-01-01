package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.Deadline;
import ir.ac.aut.todo.model.ListName;
import ir.ac.aut.todo.model.PasswordHash;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.RawPassword;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.model.TaskStatus;
import ir.ac.aut.todo.model.TaskTitle;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.model.Username;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** All use cases of the application, with the data kept in memory. */
public class TodoService {
    private static final int HASH_ITERATIONS = 210_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private final Map<Long, User> users = new TreeMap<>();
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private final Map<Long, Task> tasks = new TreeMap<>();
    private final SecureRandom random = new SecureRandom();
    private final Clock clock;

    private long lastUserId;
    private long lastListId;
    private long lastTaskId;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // Accounts

    public User register(String rawUsername, String rawPassword) {
        requireGuest();
        Username username = Username.of(rawUsername);
        RawPassword password = RawPassword.of(rawPassword);
        if (findUser(username) != null) {
            throw new TodoException("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = new User(++lastUserId, username, hash(password.value()));
        users.put(user.id(), user);
        return user;
    }

    public void login(String rawUsername, String rawPassword) {
        requireGuest();
        User user = findUser(new Username(rawUsername.strip()));
        if (user == null || !matches(rawPassword, user.passwordHash())) {
            throw new TodoException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
    }

    public void logout() {
        requireUser();
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User currentUser() {
        return requireUser();
    }

    // Lists

    public TaskList createList(String rawName) {
        User user = requireUser();
        ListName name = ListName.of(rawName);
        for (TaskList list : myLists()) {
            if (list.name().equals(name)) {
                throw new TodoException("فهرستی با این نام دارید.");
            }
        }
        TaskList list = new TaskList(++lastListId, user.id(), name);
        lists.put(list.id(), list);
        return list;
    }

    public List<TaskList> myLists() {
        User user = requireUser();
        List<TaskList> result = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user.id())) {
                result.add(list);
            }
        }
        return result;
    }

    public TaskList getList(long listId) {
        User user = requireUser();
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(user.id())) {
            throw new TodoException("مورد یافت نشد.");
        }
        return list;
    }

    public int countRemaining(long listId) {
        int count = 0;
        for (Task task : tasksOf(listId)) {
            if (!task.isDone()) {
                count++;
            }
        }
        return count;
    }

    public void deleteList(long listId) {
        if (!tasksOf(listId).isEmpty()) {
            throw new TodoException("فقط فهرست خالی قابل حذف است؛ این فهرست هنوز کار دارد.");
        }
        lists.remove(listId);
    }

    // Tasks

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate deadline) {
        TaskList list = getList(listId);
        TaskTitle title = TaskTitle.of(rawTitle);
        Deadline newDeadline = deadline == null ? null : Deadline.onOrAfter(deadline, today());
        Task task = Task.create(++lastTaskId, list.id(), title, priority, newDeadline);
        tasks.put(task.id(), task);
        return task;
    }

    public List<Task> tasksOf(long listId) {
        TaskList list = getList(listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.listId() == list.id()) {
                result.add(task);
            }
        }
        return result;
    }

    public Task getTask(long taskId) {
        requireUser();
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new TodoException("مورد یافت نشد.");
        }
        getList(task.listId());
        return task;
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.ensureEditable();
        return task;
    }

    /** A null title, priority or deadline keeps the current value. */
    public void editTask(long taskId, String rawTitle, Priority priority, LocalDate deadline, boolean removeDeadline) {
        Task task = getEditableTask(taskId);
        TaskTitle newTitle = rawTitle == null ? task.title() : TaskTitle.of(rawTitle);
        Priority newPriority = priority == null ? task.priority() : priority;
        Deadline newDeadline = task.deadline().orElse(null);
        if (removeDeadline) {
            newDeadline = null;
        } else if (deadline != null) {
            newDeadline = Deadline.onOrAfter(deadline, today());
        }
        tasks.put(taskId, task.edit(newTitle, newPriority, newDeadline));
    }

    public void changeStatus(long taskId, TaskStatus newStatus) {
        tasks.put(taskId, getTask(taskId).changeStatus(newStatus));
    }

    public void deleteTask(long taskId) {
        tasks.remove(getTask(taskId).id());
    }

    public List<Task> overdueTasks() {
        List<Task> result = new ArrayList<>();
        for (TaskList list : myLists()) {
            for (Task task : tasksOf(list.id())) {
                if (task.isOverdue(today())) {
                    result.add(task);
                }
            }
        }
        result.sort(Comparator.comparing((Task task) -> task.deadline().orElseThrow().date())
                .thenComparing(Task::id));
        return result;
    }

    // Helpers

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private User requireUser() {
        if (currentUser == null) {
            throw new TodoException("ابتدا وارد حساب شوید.");
        }
        return currentUser;
    }

    private void requireGuest() {
        if (currentUser != null) {
            throw new TodoException("شما وارد حساب شده‌اید؛ ابتدا از حساب خارج شوید.");
        }
    }

    private User findUser(Username username) {
        for (User user : users.values()) {
            if (user.username().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private PasswordHash hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return new PasswordHash(encoder.encodeToString(salt) + ":" + encoder.encodeToString(pbkdf2(password, salt)));
    }

    private boolean matches(String password, PasswordHash hash) {
        String[] parts = hash.value().split(":");
        Base64.Decoder decoder = Base64.getDecoder();
        return MessageDigest.isEqual(decoder.decode(parts[1]), pbkdf2(password, decoder.decode(parts[0])));
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, HASH_ITERATIONS, HASH_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        }
    }
}
