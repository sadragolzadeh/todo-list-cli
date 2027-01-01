package ir.ac.aut.todo.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class ValueObjectTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Test
    void usernameIsTrimmedAndRequired() {
        assertEquals("ali", Username.of("  ali ").value());
        assertThrows(TodoException.class, () -> Username.of(" \t "));
    }

    @Test
    void passwordNeedsEightCharacters() {
        assertThrows(TodoException.class, () -> RawPassword.of(""));
        assertThrows(TodoException.class, () -> RawPassword.of("1234567"));
        assertDoesNotThrow(() -> RawPassword.of("12345678"));
    }

    @Test
    void passwordLengthCountsCharactersNotUtf16Units() {
        assertThrows(TodoException.class, () -> RawPassword.of("😀😀😀😀"));
    }

    @Test
    void passwordIsNotPrinted() {
        assertFalse(RawPassword.of("12345678").toString().contains("12345678"));
    }

    @Test
    void listNameHasOneToFortyCharactersAfterTrimming() {
        assertThrows(TodoException.class, () -> ListName.of("   "));
        assertThrows(TodoException.class, () -> ListName.of("x".repeat(41)));
        assertEquals("x".repeat(40), ListName.of(" " + "x".repeat(40) + " ").value());
    }

    @Test
    void taskTitleHasOneToEightyCharactersAfterTrimming() {
        assertThrows(TodoException.class, () -> TaskTitle.of(""));
        assertThrows(TodoException.class, () -> TaskTitle.of("x".repeat(81)));
        assertEquals("x".repeat(80), TaskTitle.of(" " + "x".repeat(80) + " ").value());
    }

    @Test
    void newDeadlineMayBeTodayButNotEarlier() {
        assertEquals(TODAY, Deadline.onOrAfter(TODAY, TODAY).date());
        assertThrows(TodoException.class, () -> Deadline.onOrAfter(TODAY.minusDays(1), TODAY));
    }
}
