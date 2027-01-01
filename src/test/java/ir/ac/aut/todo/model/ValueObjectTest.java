package ir.ac.aut.todo.model;

import static ir.ac.aut.todo.Rejections.assertRejected;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class ValueObjectTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Test
    void usernameIsTrimmedAndRequired() {
        assertEquals("ali", Username.of("  ali ").value());
        assertRejected(ErrorCode.USERNAME_REQUIRED, () -> Username.of(" \t "));
    }

    @Test
    void passwordNeedsEightCharacters() {
        assertRejected(ErrorCode.PASSWORD_REQUIRED, () -> RawPassword.of(""));
        assertRejected(ErrorCode.PASSWORD_TOO_SHORT, () -> RawPassword.of("1234567"));
        assertDoesNotThrow(() -> RawPassword.of("12345678"));
    }

    @Test
    void passwordLengthCountsCharactersNotUtf16Units() {
        assertRejected(ErrorCode.PASSWORD_TOO_SHORT, () -> RawPassword.of("😀😀😀😀"));
    }

    @Test
    void passwordIsNotPrinted() {
        assertFalse(RawPassword.of("12345678").toString().contains("12345678"));
    }

    @Test
    void listNameHasOneToFortyCharactersAfterTrimming() {
        assertRejected(ErrorCode.INVALID_LIST_NAME, () -> ListName.of("   "));
        assertRejected(ErrorCode.INVALID_LIST_NAME, () -> ListName.of("x".repeat(41)));
        assertEquals("x".repeat(40), ListName.of(" " + "x".repeat(40) + " ").value());
    }

    @Test
    void taskTitleHasOneToEightyCharactersAfterTrimming() {
        assertRejected(ErrorCode.INVALID_TASK_TITLE, () -> TaskTitle.of(""));
        assertRejected(ErrorCode.INVALID_TASK_TITLE, () -> TaskTitle.of("x".repeat(81)));
        assertEquals("x".repeat(80), TaskTitle.of(" " + "x".repeat(80) + " ").value());
    }

    @Test
    void newDeadlineMayBeTodayButNotEarlier() {
        assertEquals(TODAY, Deadline.onOrAfter(TODAY, TODAY).date());
        assertRejected(ErrorCode.DEADLINE_IN_PAST, () -> Deadline.onOrAfter(TODAY.minusDays(1), TODAY));
    }
}
