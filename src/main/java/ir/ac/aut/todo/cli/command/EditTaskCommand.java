package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.InputParser;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.cli.Texts;
import ir.ac.aut.todo.model.Priority;
import ir.ac.aut.todo.model.Task;
import ir.ac.aut.todo.service.DeadlineChange;
import ir.ac.aut.todo.service.TaskChanges;
import ir.ac.aut.todo.service.TaskService;

import java.util.Optional;

/** Story 9: change the title, priority or deadline of a task. */
public final class EditTaskCommand implements Command {
    private final TaskService tasks;
    private final Terminal terminal;

    public EditTaskCommand(TaskService tasks, Terminal terminal) {
        this.tasks = tasks;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        Task task = tasks.getEditableTask(InputParser.id(terminal.ask("شناسهٔ کار: ")));
        terminal.print(Texts.task(task));
        Optional<String> title = Optional.of(terminal.ask("عنوان جدید (خالی: بدون تغییر): "))
                .filter(text -> !text.isEmpty());
        Optional<Priority> priority =
                Optional.of(terminal.ask("اولویت جدید (1: کم، 2: متوسط، 3: زیاد، خالی: بدون تغییر): "))
                        .filter(text -> !text.isBlank())
                        .map(InputParser::priority);
        DeadlineChange deadline =
                parseDeadline(terminal.ask("مهلت جدید YYYY-MM-DD (خالی: بدون تغییر، -: حذف مهلت): "));
        tasks.editTask(task.id(), new TaskChanges(title, priority, deadline));
        terminal.print("کار ویرایش شد.");
    }

    private static DeadlineChange parseDeadline(String text) {
        if (text.isBlank()) {
            return new DeadlineChange.Keep();
        }
        return text.strip().equals("-") ? new DeadlineChange.Remove() : new DeadlineChange.MoveTo(InputParser.date(text));
    }
}
