package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.model.Username;

import java.util.Optional;

/** Remembers who is logged in. */
public final class Session implements CurrentUser {
    private User user;

    void start(User user) {
        this.user = user;
    }

    void end() {
        user = null;
    }

    Optional<Username> username() {
        return Optional.ofNullable(user).map(User::username);
    }

    @Override
    public long requireId() {
        if (user == null) {
            throw new TodoException(ErrorCode.LOGIN_REQUIRED);
        }
        return user.id();
    }

    void requireGuest() {
        if (user != null) {
            throw new TodoException(ErrorCode.ALREADY_LOGGED_IN);
        }
    }
}
