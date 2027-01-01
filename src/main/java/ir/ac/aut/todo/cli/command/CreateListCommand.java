package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.model.TaskList;
import ir.ac.aut.todo.service.TaskListService;

/** Story 4: create a list. */
public final class CreateListCommand implements Command {
    private final TaskListService lists;
    private final Terminal terminal;

    public CreateListCommand(TaskListService lists, Terminal terminal) {
        this.lists = lists;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        TaskList list = lists.createList(terminal.ask("نام فهرست: "));
        terminal.print("فهرست «" + list.name().value() + "» با شناسهٔ " + list.id() + " ساخته شد.");
    }
}
