package uz.goldeer.students;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import uz.goldeer.keys.StudentId;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class StudentIdTest {

    @Test
    void equalsTest() {
        var a = new StudentId(1, LocalDate.of(2004, 5, 1), "CS");
        var b = new StudentId(1, LocalDate.of(2004, 5, 1), "CS");
        var c = new StudentId(1, LocalDate.of(2004, 5, 1), "CS");

        assertAll("Equals contract",
                () -> assertEquals(a, a),
                () -> assertEquals(a, b),
                () -> assertEquals(b, a),
                () -> assertEquals(a, c),
                () -> assertFalse(a.equals(null))
        );
    }

    @Test
    void differentFieldsNotEqual() {
        var a = new StudentId(1, LocalDate.of(2004, 5, 1), "CS");

        assertAll("Equals contract",
                () -> assertNotEquals(a, new StudentId(1, LocalDate.of(2004, 5, 1), "CS2")),
                () -> assertNotEquals(a, new StudentId(2, LocalDate.of(2004, 5, 1), "CS")),
                () -> assertNotEquals(a, new StudentId(1, LocalDate.of(2004, 6, 1), "CS"))
        );
    }

    @Test
    void hasCodeTest() {
        var a = new StudentId(1, LocalDate.of(2004, 5, 1), "CS");
        var b = new StudentId(1, LocalDate.of(2004, 5, 1), "CS");

        assertNotSame(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -100, Integer.MIN_VALUE})
    void negativeYearShouldThrow(int year) {
        assertThrows(IllegalArgumentException.class, () -> new StudentId(year, null, "CS"));
    }

}
