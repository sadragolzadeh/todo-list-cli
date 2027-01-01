package ir.ac.aut.todo.service;

/** What a service needs to know about who is asking. */
public interface CurrentUser {
    /** Returns the id of the logged-in user, or rejects the request with LOGIN_REQUIRED. */
    long requireId();
}
