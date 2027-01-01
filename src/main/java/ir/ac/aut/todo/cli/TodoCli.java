package ir.ac.aut.todo.cli;

import ir.ac.aut.todo.cli.MenuItem.Access;
import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.TodoException;
import ir.ac.aut.todo.model.Username;
import ir.ac.aut.todo.service.AccountService;

import java.util.List;

/** Shows the menu and runs the chosen command until the user leaves. */
public final class TodoCli {
    private static final String EXIT = "0";

    private final AccountService accounts;
    private final List<MenuItem> menu;
    private final Terminal terminal;

    public TodoCli(AccountService accounts, List<MenuItem> menu, Terminal terminal) {
        this.accounts = accounts;
        this.menu = menu;
        this.terminal = terminal;
    }

    public void run() {
        terminal.print("به برنامهٔ مدیریت کارهای روزانه خوش آمدید.");
        try {
            String choice = askChoice();
            while (!choice.equals(EXIT)) {
                execute(choice);
                choice = askChoice();
            }
        } catch (Terminal.EndOfInputException e) {
            terminal.print("");
        }
        terminal.print("خدانگهدار.");
    }

    private String askChoice() {
        terminal.print("");
        terminal.print("--- " + accounts.currentUsername().map(Username::value).map("کاربر: "::concat).orElse("مهمان")
                + " ---");
        for (MenuItem item : menu) {
            if (item.access() == currentAccess()) {
                terminal.print("%2d) %s".formatted(item.number(), item.label()));
            }
        }
        terminal.print(" 0) پایان برنامه");
        return InputParser.option(terminal.ask("انتخاب شما: "));
    }

    private void execute(String choice) {
        try {
            MenuItem item = find(choice);
            checkAccess(item);
            item.command().execute();
        } catch (TodoException e) {
            terminal.print("خطا: " + Texts.error(e.code()));
        } catch (InvalidInputException e) {
            terminal.print("خطا: " + e.getMessage());
        }
    }

    private MenuItem find(String choice) {
        return menu.stream()
                .filter(item -> String.valueOf(item.number()).equals(choice))
                .findFirst()
                .orElseThrow(() -> new InvalidInputException("گزینهٔ نامعتبر است."));
    }

    /** Rejects early, before asking questions. The services check again. */
    private void checkAccess(MenuItem item) {
        if (item.access() != currentAccess()) {
            throw new TodoException(
                    item.access() == Access.USER ? ErrorCode.LOGIN_REQUIRED : ErrorCode.ALREADY_LOGGED_IN);
        }
    }

    private Access currentAccess() {
        return accounts.currentUsername().isPresent() ? Access.USER : Access.GUEST;
    }
}
