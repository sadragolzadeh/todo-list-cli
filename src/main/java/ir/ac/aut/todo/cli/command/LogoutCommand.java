package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.service.AccountService;

/** Story 3: log out. */
public final class LogoutCommand implements Command {
    private final AccountService accounts;
    private final Terminal terminal;

    public LogoutCommand(AccountService accounts, Terminal terminal) {
        this.accounts = accounts;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        accounts.logout();
        terminal.print("از حساب خارج شدید.");
    }
}
