package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.service.TaskListService;
import ir.ac.aut.todo.service.TaskListSummary;

import java.util.List;

/** Story 5: show all lists with their remaining tasks. */
public final class ShowListsCommand implements Command {
    private final TaskListService lists;
    private final Terminal terminal;

    public ShowListsCommand(TaskListService lists, Terminal terminal) {
        this.lists = lists;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        List<TaskListSummary> summaries = lists.summaries();
        if (summaries.isEmpty()) {
            terminal.print("هنوز فهرستی ندارید.");
        }
        for (TaskListSummary summary : summaries) {
            terminal.print("شناسه: " + summary.list().id() + " | نام: " + summary.list().name().value()
                    + " | کارهای انجام‌نشده: " + summary.remainingTasks());
        }
    }
}
