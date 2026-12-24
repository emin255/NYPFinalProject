package persistence;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/**
 * Demo data written on the very first run (when data/ has no accounts). PLACEHOLDER: the team still has to
 * decide the final sample data for the video; edit this class (or the CSV files) when that is decided.
 *
 * Accounts (password 1234 for everyone except admin/admin):
 *   admin / admin            ADMIN
 *   I1, I2                   INSTRUCTOR
 *   25011001, 24011002, 23011003   STUDENT (1st, 2nd, 3rd year in 2026-2027)
 */
public final class SampleData {

    private SampleData() {
    }

    public static void fill(DataStore s) {
        Classroom d101 = new Classroom("D-101", 70, "Electrical Faculty");
        Classroom d102 = new Classroom("D-102", 50, "Electrical Faculty");
        Classroom lab1 = new Classroom("LAB-1", 40, "Computer Center");
        s.getClassrooms().addAll(List.of(d101, d102, lab1));

        Course prog1 = new Course("BLM1011", "Programming I", 4, "CE", 1);
        Course math1 = new Course("MAT1071", "Calculus I", 5, "CE", 1);
        Course oop = new Course("BLM2012", "Object Oriented Programming", 5, "CE", 2);
        Course logic = new Course("BLM2611", "Logic Circuits", 4, "CE", 2);
        Course ds = new Course("BLM2021", "Data Structures", 4, "CE", 2);
        Course os = new Course("BLM3021", "Operating Systems", 4, "CE", 3);
        oop.addPrerequisite(prog1);
        ds.addPrerequisite(prog1);
        os.addPrerequisite(ds);
        s.getCourses().addAll(List.of(prog1, math1, oop, logic, ds, os));

        Instructor i1 = new Instructor("I1", "Ayse", "Yilmaz", (short) 2010);
        Instructor i2 = new Instructor("I2", "Mehmet", "Kaya", (short) 2015);
        s.getInstructors().addAll(List.of(i1, i2));

        Section sProg1 = section(s, "BLM1011-1", prog1, i1, 60, d101, slot(DAY.MONDAY, 9, 11), slot(DAY.WEDNESDAY, 9, 11));
        Section sMath1 = section(s, "MAT1071-1", math1, i2, 70, d101, slot(DAY.TUESDAY, 13, 16));
        Section sOop = section(s, "BLM2012-1", oop, i1, 50, d102, slot(DAY.MONDAY, 13, 15), slot(DAY.THURSDAY, 9, 11));
        Section sLogic = section(s, "BLM2611-1", logic, i2, 40, lab1, slot(DAY.MONDAY, 14, 16));   // overlaps OOP on Monday
        Section sDs = section(s, "BLM2021-1", ds, i1, 3, d102, slot(DAY.FRIDAY, 9, 12));          // tiny quota: waitlist demo
        Section sOs = section(s, "BLM3021-1", os, i2, 40, d102, slot(DAY.WEDNESDAY, 13, 16));

        Student first = new Student("25011001", "Ali", "Demir", (short) 2025, "CE");
        Student second = new Student("24011002", "Zeynep", "Arslan", (short) 2024, "CE");
        Student third = new Student("23011003", "Can", "Ozturk", (short) 2023, "CE");
        second.getCompletedCourses().addCourse(new CWG(prog1, LetterGrade.BB));
        second.getCompletedCourses().addCourse(new CWG(math1, LetterGrade.FF));
        third.getCompletedCourses().addCourse(new CWG(prog1, LetterGrade.AA));
        third.getCompletedCourses().addCourse(new CWG(math1, LetterGrade.CB));
        third.getCompletedCourses().addCourse(new CWG(ds, LetterGrade.DC));
        s.getStudents().addAll(List.of(first, second, third));

        s.setSemester(new Semester("2026-2027 Fall", LocalDate.of(2026, 9, 15), LocalDate.of(2027, 1, 10),
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 10)));

        s.getAccounts().add(new UserAccount("admin", "admin", Role.ADMIN));
        for (Instructor in : s.getInstructors()) {
            s.getAccounts().add(new UserAccount(in.getId(), "1234", Role.INSTRUCTOR));
        }
        for (Student st : s.getStudents()) {
            s.getAccounts().add(new UserAccount(st.getId(), "1234", Role.STUDENT));
        }
    }

    private static Section section(DataStore s, String id, Course c, Instructor in, int quota, Classroom room,
                                   TimeSlot... slots) {
        Section sec = new Section(id, c, in.getName() + " " + in.getSurname(), quota,
                new ArrayList<>(List.of(slots)), room);
        in.addGivenSection(sec);
        s.getSections().add(sec);
        return sec;
    }

    private static TimeSlot slot(DAY day, int from, int to) {
        return new TimeSlot(day, LocalTime.of(from, 0), LocalTime.of(to, 0));
    }
}
