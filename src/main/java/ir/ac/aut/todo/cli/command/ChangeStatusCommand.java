package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.InputParser;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.cli.Texts;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.model.TaskStatus;
import ir.ac.aut.todo.service.TaskService;

/** Story 10: mark a task as done or not done. */
public final class ChangeStatusCommand implements Command {
    private final TaskService tasks;
    private final Terminal terminal;

    public ChangeStatusCommand(TaskService tasks, Terminal terminal) {
        this.tasks = tasks;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        Task task = tasks.getTask(InputParser.id(terminal.ask("شناسهٔ کار: ")));
        terminal.print("کار «" + task.title().value() + "» اکنون " + Texts.status(task.status()) + " است.");
        TaskStatus status = InputParser.status(terminal.ask("وضعیت جدید (1: انجام‌شده، 2: انجام‌نشده): "));
        tasks.changeStatus(task.id(), status);
        terminal.print("وضعیت کار به «" + Texts.status(status) + "» تغییر کرد.");
    }
}
