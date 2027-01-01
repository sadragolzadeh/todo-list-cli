package ir.ac.aut.todo.cli.command;

import ir.ac.aut.todo.cli.Command;
import ir.ac.aut.todo.cli.Terminal;
import ir.ac.aut.todo.model.Username;
import ir.ac.aut.todo.service.AccountService;

/** Story 1: create an account. */
public final class RegisterCommand implements Command {
    private final AccountService accounts;
    private final Terminal terminal;

    public RegisterCommand(AccountService accounts, Terminal terminal) {
        this.accounts = accounts;
        this.terminal = terminal;
    }

    @Override
    public void execute() {
        Username username = accounts.register(
                terminal.ask("نام کاربری: "), terminal.ask("رمز عبور (دست‌کم ۸ نویسه): "));
        terminal.print("حساب «" + username.value() + "» ساخته شد. اکنون می‌توانید وارد شوید.");
    }
}
