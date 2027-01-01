package ir.ac.aut.todo.model;

public final class User {
    private final long id;
    private final Username username;
    private final PasswordHash passwordHash;

    public User(long id, Username username, PasswordHash passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public long id() {
        return id;
    }

    public Username username() {
        return username;
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }
}
