package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.InputParser;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.service.TaskListService;
import ir.ac.aut.todo.service.TaskService;

import java.time.LocalDate;

/** Story 7: add a task to a list. */
public final class AddTaskCommand implements Command {
    private final TaskListService lists;
    private final TaskService tasks;
    private final Terminal terminal;

    public AddTaskCommand(TaskListService lists, TaskService tasks, Terminal terminal) {
        this.lists = lists;
        this.tasks = tasks;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        TaskList list = lists.getList(InputParser.id(terminal.ask("شناسهٔ فهرست: ")));
        String title = terminal.ask("عنوان کار: ");
        Priority priority = InputParser.priority(terminal.ask("اولویت (1: کم، 2: متوسط، 3: زیاد): "));
        String deadlineText = terminal.ask("مهلت به میلادی YYYY-MM-DD (خالی: بدون مهلت): ");
        LocalDate deadline = deadlineText.isBlank() ? null : InputParser.date(deadlineText);
        Task task = tasks.addTask(list.id(), title, priority, deadline);
        terminal.print("کار با شناسهٔ " + task.id() + " به فهرست «" + list.name().value() + "» اضافه شد.");
    }
}
