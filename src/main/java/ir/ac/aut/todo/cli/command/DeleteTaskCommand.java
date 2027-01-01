package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.InputParser;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.service.TaskService;

/** Story 11: delete a task after the user confirms. */
public final class DeleteTaskCommand implements Command {
    private final TaskService tasks;
    private final Terminal terminal;

    public DeleteTaskCommand(TaskService tasks, Terminal terminal) {
        this.tasks = tasks;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        Task task = tasks.getTask(InputParser.id(terminal.ask("شناسهٔ کار: ")));
        if (!InputParser.isYes(terminal.ask("کار «" + task.title().value() + "» حذف شود؟ (بله/خیر): "))) {
            terminal.print("حذف لغو شد.");
            return;
        }
        tasks.deleteTask(task.id());
        terminal.print("کار حذف شد.");
    }
}
