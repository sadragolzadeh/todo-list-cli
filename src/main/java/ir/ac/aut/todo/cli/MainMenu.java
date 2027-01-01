package ir.ac.aut.todo.cli;

import static ir.ac.aut.todo.cli.MenuItem.Access.GUEST;
import static ir.ac.aut.todo.cli.MenuItem.Access.USER;

import ir.ac.aut.todo.cli.command.AddTaskCommand;
import ir.ac.aut.todo.cli.command.ChangeStatusCommand;
import ir.ac.aut.todo.cli.command.CreateListCommand;
import ir.ac.aut.todo.cli.command.DeleteListCommand;
import ir.ac.aut.todo.cli.command.DeleteTaskCommand;
import ir.ac.aut.todo.cli.command.EditTaskCommand;
import ir.ac.aut.todo.cli.command.LoginCommand;
import ir.ac.aut.todo.cli.command.LogoutCommand;
import ir.ac.aut.todo.cli.command.RegisterCommand;
import ir.ac.aut.todo.cli.command.ShowListsCommand;
import ir.ac.aut.todo.cli.command.ShowOverdueTasksCommand;
import ir.ac.aut.todo.cli.command.ShowTasksCommand;
import ir.ac.aut.todo.service.AccountService;
import ir.ac.aut.todo.service.OverdueTaskService;
import ir.ac.aut.todo.service.TaskListService;
import ir.ac.aut.todo.service.TaskService;

import java.util.List;

/** The menu entries. Each number is the number of its user story. */
public final class MainMenu {
    private MainMenu() {
    }

    public static List<MenuItem> items(AccountService accounts, TaskListService lists, TaskService tasks,
            OverdueTaskService overdueTasks, Terminal terminal) {
        return List.of(
                new MenuItem(1, "ثبت‌نام", GUEST, new RegisterCommand(accounts, terminal)),
                new MenuItem(2, "ورود", GUEST, new LoginCommand(accounts, terminal)),
                new MenuItem(3, "خروج از حساب", USER, new LogoutCommand(accounts, terminal)),
                new MenuItem(4, "ایجاد فهرست", USER, new CreateListCommand(lists, terminal)),
                new MenuItem(5, "مشاهدهٔ فهرست‌ها", USER, new ShowListsCommand(lists, terminal)),
                new MenuItem(6, "حذف فهرست", USER, new DeleteListCommand(lists, terminal)),
                new MenuItem(7, "افزودن کار", USER, new AddTaskCommand(lists, tasks, terminal)),
                new MenuItem(8, "مشاهدهٔ کارهای یک فهرست", USER, new ShowTasksCommand(lists, tasks, terminal)),
                new MenuItem(9, "ویرایش کار", USER, new EditTaskCommand(tasks, terminal)),
                new MenuItem(10, "تغییر وضعیت کار", USER, new ChangeStatusCommand(tasks, terminal)),
                new MenuItem(11, "حذف کار", USER, new DeleteTaskCommand(tasks, terminal)),
                new MenuItem(12, "مشاهدهٔ کارهای عقب‌افتاده", USER,
                        new ShowOverdueTasksCommand(overdueTasks, terminal)));
    }
}
