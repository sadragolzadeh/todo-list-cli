package ir.ac.aut.todo.bootstrap;

import ir.ac.aut.todo.cli.MainMenu;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.cli.TodoCli;
import ir.ac.aut.todo.repository.TaskListRepository;
import ir.ac.aut.todo.repository.TaskRepository;
import ir.ac.aut.todo.repository.UserRepository;
import ir.ac.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.ac.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.ac.aut.todo.repository.memory.InMemoryUserRepository;
import ir.ac.aut.todo.service.AccountService;
import ir.ac.aut.todo.service.OverdueTaskService;
import ir.ac.aut.todo.service.Pbkdf2PasswordHasher;
import ir.ac.aut.todo.service.Session;
import ir.ac.aut.todo.service.TaskListService;
import ir.ac.aut.todo.service.TaskService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/** Chooses the implementations, connects the layers and starts the program. */
public final class TodoApplication {
    private TodoApplication() {
    }

    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true),
                Clock.systemDefaultZone());
    }

    public static void run(BufferedReader in, PrintWriter out, Clock clock) {
        createCli(new InMemoryUserRepository(), new InMemoryTaskListRepository(), new InMemoryTaskRepository(),
                new Terminal(in, out), clock).run();
    }

    /** Connects the layers on top of any storage. */
    static TodoCli createCli(UserRepository users, TaskListRepository lists, TaskRepository tasks,
            Terminal terminal, Clock clock) {
        Session session = new Session();
        AccountService accounts = new AccountService(users, new Pbkdf2PasswordHasher(), session);
        TaskListService listService = new TaskListService(lists, tasks, session);
        TaskService taskService = new TaskService(tasks, lists, session, clock);
        OverdueTaskService overdueTasks = new OverdueTaskService(lists, tasks, session, clock);
        return new TodoCli(accounts, MainMenu.items(accounts, listService, taskService, overdueTasks, terminal),
                terminal);
    }
}
