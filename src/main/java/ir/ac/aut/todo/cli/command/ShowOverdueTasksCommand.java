package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.cli.Texts;
import ir.ac.aut.todo.service.OverdueTask;
import ir.ac.aut.todo.service.OverdueTaskService;

import java.util.List;

/** Story 12: show overdue tasks of all lists. */
public final class ShowOverdueTasksCommand implements Command {
    private final OverdueTaskService overdueTasks;
    private final Terminal terminal;

    public ShowOverdueTasksCommand(OverdueTaskService overdueTasks, Terminal terminal) {
        this.overdueTasks = overdueTasks;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        List<OverdueTask> found = overdueTasks.overdueTasks();
        if (found.isEmpty()) {
            terminal.print("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask overdue : found) {
            terminal.print(Texts.task(overdue.task()) + " | فهرست: " + overdue.listName().value());
        }
    }
}
