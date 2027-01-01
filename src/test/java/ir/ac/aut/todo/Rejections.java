package ir.ac.aut.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.TodoException;

import org.junit.jupiter.api.function.Executable;

public final class Rejections {
    private Rejections() {
    }

    public static void assertRejected(ErrorCode expected, Executable request) {
        assertEquals(expected, assertThrows(TodoException.class, request).code());
    }
}
