package ir.ac.aut.todo.bootstrap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.repository.DataAccessException;
import ir.ac.aut.todo.repository.TaskListRepository;
import ir.ac.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.ac.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.ac.aut.todo.repository.memory.InMemoryUserRepository;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

/** The user can tell "you have no lists" from "your lists could not be read". */
class StorageFailureTest {
    private static final String NO_LISTS = "هنوز فهرستی ندارید.";
    private static final String STORAGE_FAILED = "خطا: خطا در دسترسی به داده‌ها";

    @Test
    void emptyResultIsNotAnError() {
        String output = showListsWith(new InMemoryTaskListRepository());

        assertTrue(output.contains(NO_LISTS));
        assertFalse(output.contains(STORAGE_FAILED));
    }

    @Test
    void storageFailureIsReportedAndTheProgramGoesOn() {
        String output = showListsWith(new BrokenTaskListRepository());

        assertFalse(output.contains(NO_LISTS));
        assertTrue(output.contains(STORAGE_FAILED));
        assertTrue(output.contains("از حساب خارج شدید."));
    }

    private static String showListsWith(TaskListRepository lists) {
        String input = String.join("\n", "1", "ali", "password-1", "2", "ali", "password-1", "5", "3", "0");
        StringWriter output = new StringWriter();
        TodoApplication.createCli(new InMemoryUserRepository(), lists, new InMemoryTaskRepository(),
                new Terminal(new BufferedReader(new StringReader(input)), new PrintWriter(output)),
                Clock.systemUTC()).run();
        return output.toString();
    }

    private static final class BrokenTaskListRepository implements TaskListRepository {
        @Override
        public long nextId() {
            throw failure();
        }

        @Override
        public void save(TaskList list) {
            throw failure();
        }

        @Override
        public Optional<TaskList> findByIdAndOwner(long listId, long ownerId) {
            throw failure();
        }

        @Override
        public List<TaskList> findByOwner(long ownerId) {
            throw failure();
        }

        @Override
        public void deleteById(long listId) {
            throw failure();
        }

        private static DataAccessException failure() {
            return new DataAccessException(new IOException("disk is gone"));
        }
    }
}
