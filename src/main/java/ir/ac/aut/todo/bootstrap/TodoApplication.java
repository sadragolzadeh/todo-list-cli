package ir.ac.aut.todo.bootstrap;

import ir.ac.aut.todo.service.TodoService;
import ir.ac.aut.todo.ui.ConsoleUi;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/** Creates the objects, connects them and starts the program. */
public final class TodoApplication {
    private TodoApplication() {
    }

    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true),
                Clock.systemDefaultZone());
    }

    public static void run(BufferedReader in, PrintWriter out, Clock clock) {
        new ConsoleUi(new TodoService(clock), in, out).run();
    }
}
