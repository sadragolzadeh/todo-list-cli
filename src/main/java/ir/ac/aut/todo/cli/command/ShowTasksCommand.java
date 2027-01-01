package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.InputParser;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.cli.Texts;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.service.TaskListService;
import ir.ac.aut.todo.service.TaskService;

import java.util.List;

/** Story 8: show the tasks of a list. */
public final class ShowTasksCommand implements Command {
    private final TaskListService lists;
    private final TaskService tasks;
    private final Terminal terminal;

    public ShowTasksCommand(TaskListService lists, TaskService tasks, Terminal terminal) {
        this.lists = lists;
        this.tasks = tasks;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        TaskList list = lists.getList(InputParser.id(terminal.ask("شناسهٔ فهرست: ")));
        List<Task> found = tasks.tasksOf(list.id());
        terminal.print("فهرست «" + list.name().value() + "»:");
        if (found.isEmpty()) {
            terminal.print("این فهرست خالی است.");
        }
        for (Task task : found) {
            terminal.print(Texts.task(task) + " | وضعیت: " + Texts.status(task.status()));
        }
    }
}
