package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.service.AccountService;

/** Story 2: log in. */
public final class LoginCommand implements Command {
    private final AccountService accounts;
    private final Terminal terminal;

    public LoginCommand(AccountService accounts, Terminal terminal) {
        this.accounts = accounts;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        accounts.login(terminal.ask("نام کاربری: "), terminal.ask("رمز عبور: "));
        accounts.currentUsername().ifPresent(name -> terminal.print("خوش آمدید، " + name.value() + "."));
    }
}
