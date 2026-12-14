package uz.goldeer.students;

import lombok.Getter;

import java.time.LocalDate;
import java.util.Objects;

@Getter
public final class StudentId {

    private final int year;
    private final LocalDate birthDate;
    private final String faculty;

    public StudentId(int year, LocalDate birthDate, String faculty) {
        if (year < 0) throw new IllegalArgumentException("year cannot be negative");
        this.year = year;
        this.birthDate = birthDate;
        this.faculty = faculty;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof StudentId st &&
                this.year == st.year &&
                Objects.equals(this.birthDate, st.birthDate) &&
                Objects.equals(this.faculty, st.faculty);
    }

    @Override
    public int hashCode() {
        int hash = Integer.hashCode(this.year);
        hash = hash * 31 + Objects.hashCode(this.birthDate);
        return hash * 31 + Objects.hashCode(this.faculty);
    }
}
