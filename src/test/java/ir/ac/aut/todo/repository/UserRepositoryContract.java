package ir.ac.aut.todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.PasswordHash;
import ir.ac.aut.todo.model.User;
import ir.ac.aut.todo.model.Username;

import org.junit.jupiter.api.Test;

/** Every implementation of UserRepository must pass these tests. */
abstract class UserRepositoryContract {
    private final UserRepository users = createRepository();

    abstract UserRepository createRepository();

    @Test
    void idsAreNeverRepeated() {
        assertNotEquals(users.nextId(), users.nextId());
    }

    @Test
    void findsASavedUserByExactUsername() {
        User ali = user(1, "ali");
        users.save(ali);

        assertSame(ali, users.findByUsername(new Username("ali")).orElseThrow());
        assertTrue(users.findByUsername(new Username("Ali")).isEmpty());
    }

    @Test
    void unknownUsernameGivesAnEmptyResult() {
        assertTrue(users.findByUsername(new Username("nobody")).isEmpty());
    }

    @Test
    void savingTheSameIdReplacesTheUser() {
        users.save(user(1, "ali"));
        users.save(user(1, "reza"));

        assertTrue(users.findByUsername(new Username("ali")).isEmpty());
        assertEquals(1, users.findByUsername(new Username("reza")).orElseThrow().id());
    }

    private static User user(long id, String name) {
        return new User(id, new Username(name), new PasswordHash("hash"));
    }
}
