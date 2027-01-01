package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.InputParser;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.service.TaskListService;

/** Story 6: delete an empty list. */
public final class DeleteListCommand implements Command {
    private final TaskListService lists;
    private final Terminal terminal;

    public DeleteListCommand(TaskListService lists, Terminal terminal) {
        this.lists = lists;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        lists.deleteList(InputParser.id(terminal.ask("شناسهٔ فهرست: ")));
        terminal.print("فهرست حذف شد.");
    }
}
