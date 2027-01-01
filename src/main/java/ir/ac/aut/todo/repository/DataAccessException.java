package ir.ac.aut.todo.repository;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.TodoException;

/**
 * The storage could not be read or written. Repositories throw this instead
 * of returning an empty result, so "nothing found" is never confused with
 * "could not look".
 */
public class DataAccessException extends TodoException {
    public DataAccessException(Throwable cause) {
        super(ErrorCode.DATA_ACCESS_FAILED, cause);
    }
}
