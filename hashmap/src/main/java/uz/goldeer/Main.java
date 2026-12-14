package uz.goldeer;

import uz.goldeer.students.StudentId;

import java.time.LocalDate;
import java.util.HashMap;

public class Main {
    static void main() {
        var map = new HashMap<StudentId, String>();
        map.put(new StudentId(2021, LocalDate.of(2004, 5, 1), "CS"), "SK");
        map.put(new StudentId(2021, LocalDate.of(2004, 8, 13), "CS"), "ZU");
        map.put(new StudentId(2021, LocalDate.of(2003, 10, 7), "CS"), "SHR");
    }
}
