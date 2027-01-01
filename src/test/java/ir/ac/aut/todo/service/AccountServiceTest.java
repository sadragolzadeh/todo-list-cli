package ir.ac.aut.todo.service;

import static ir.ac.aut.todo.Rejections.assertRejected;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ir.ac.aut.todo.model.ErrorCode;
import ir.ac.aut.todo.model.Username;

import org.junit.jupiter.api.Test;

class AccountServiceTest {
    private final ServiceFixture app = new ServiceFixture();

    @Test
    void registerStoresATrimmedNameAndNotThePassword() {
        app.accounts.register("  ali ", "password-1");

        assertNotEquals("password-1",
                app.userRepository.findByUsername(new Username("ali")).orElseThrow().passwordHash().value());
        assertTrue(app.accounts.currentUsername().isEmpty());
    }

    @Test
    void takenUsernameIsRejectedAndKeepsTheFirstPassword() {
        app.accounts.register("ali", "password-1");

        assertRejected(ErrorCode.USERNAME_TAKEN, () -> app.accounts.register(" ali ", "password-2"));
        assertRejected(ErrorCode.INVALID_CREDENTIALS, () -> app.accounts.login("ali", "password-2"));
        app.accounts.login("ali", "password-1");
    }

    @Test
    void wrongCredentialsLeaveTheVisitorAGuest() {
        app.accounts.register("ali", "password-1");

        assertRejected(ErrorCode.INVALID_CREDENTIALS, () -> app.accounts.login("ali", "wrong"));
        assertRejected(ErrorCode.INVALID_CREDENTIALS, () -> app.accounts.login("sara", "password-1"));
        assertTrue(app.accounts.currentUsername().isEmpty());
    }

    @Test
    void loggedInUserMustLogOutBeforeRegisteringOrLoggingIn() {
        app.actAs("ali");

        assertRejected(ErrorCode.ALREADY_LOGGED_IN, () -> app.accounts.register("sara", "password-1"));
        assertRejected(ErrorCode.ALREADY_LOGGED_IN, () -> app.accounts.login("ali", "password-1"));
        assertEquals("ali", app.accounts.currentUsername().orElseThrow().value());
    }

    @Test
    void everyOperationNeedsALoginAfterLogout() {
        app.actAs("ali");
        app.accounts.logout();

        assertRejected(ErrorCode.LOGIN_REQUIRED, app.accounts::logout);
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.lists.createList("خرید"));
        assertRejected(ErrorCode.LOGIN_REQUIRED, app.lists::summaries);
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.lists.deleteList(1));
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.tasks.addTask(1, "نان", null, null));
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.tasks.tasksOf(1));
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.tasks.editTask(1, null));
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.tasks.changeStatus(1, null));
        assertRejected(ErrorCode.LOGIN_REQUIRED, () -> app.tasks.deleteTask(1));
        assertRejected(ErrorCode.LOGIN_REQUIRED, app.overdueTasks::overdueTasks);
    }
}
