package ir.ac.aut.todo.service;

import ir.ac.aut.todo.model.PasswordHash;
import ir.ac.aut.todo.model.RawPassword;

/** Turns passwords into hashes that are safe to store. */
public interface PasswordHasher {
    PasswordHash hash(RawPassword password);

    /** Tells whether the typed password is the one the hash was made from. */
    boolean matches(String typedPassword, PasswordHash hash);
}
