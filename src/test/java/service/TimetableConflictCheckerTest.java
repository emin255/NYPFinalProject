package service;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
// AI wrote only the fixture and helpers below. Test cases (inputs, expected results) are written by Arda.
class TimetableConflictCheckerTest {

    private TimetableConflictChecker checker;
    private ArrayList<Student> students;
    private ArrayList<Section> sections;
    private Course course;

    @BeforeEach
    void setUp() {
        checker = new TimetableConflictChecker();
        students = new ArrayList<>();
        sections = new ArrayList<>();
        course = new Course("BLM2012", "OOP", 5, "CE", 1);
    }

    // ---------------- helpers ----------------

    /** One time slot, e.g. slot(DAY.MONDAY, 9, 11) = Monday 09:00-11:00. */
    private TimeSlot slot(DAY day, int fromHour, int toHour) {
        return new TimeSlot(day, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0));
    }

    /** New section with the given time slots, optional classroom (may be null), added to the sections list. */
    private Section addSection(String sectionId, Classroom room, TimeSlot... slots) {
        Section s = new Section(sectionId, course, "I1", 50, new ArrayList<>(List.of(slots)), room);
        sections.add(s);
        return s;
    }

    /** New student with no enrollments, added to the students list. */
    private Student addStudent() {
        Student s = new Student("25011007", "Test", "Student", (short) 2025, "CE");
        students.add(s);
        return s;
    }

    /** Makes the student ACTIVE in the section directly (no EnrollmentManager, no locks). */
    private void makeActive(Student st, Section sec) {
        sec.addStudent(st);
        st.addEnrollment(new Enrollment("E-" + st.getId() + "-" + sec.getSectionId(), st, sec,
                LocalDate.of(2026, 12, 1), STATUS.ACTIVE));
    }


    // ---------------- tests required by the PDF: fill in (Arda) ----------------

    @Test
    @DisplayName("Two sections overlapping by one hour -> conflict")
    void overlapByOneHour() {
        Student s = addStudent();
        Classroom room = new Classroom("D 110",40,"EEF");
        Classroom room2 = new Classroom("D 111",60,"EEF");
        Section sec = addSection("GR1",room,slot(DAY.WEDNESDAY,10,12));
        Section sec2 = addSection("GR2",room2,slot(DAY.WEDNESDAY,11,13));
        makeActive(s,sec);

        assertTrue(checker.isStudentSectionOverlaps(students,"25011007","GR2",sections));
    }

    @Test
    @DisplayName("Back-to-back sections (one ends when the other starts) -> no conflict")
    void backToBackNoConflict() {
        Student s = addStudent();
        Classroom room = new Classroom("D 110",40,"EEF");
        Classroom room2 = new Classroom("D 111",60,"EEF");
        Section sec = addSection("GR1",room,slot(DAY.WEDNESDAY,10,12));
        Section sec2 = addSection("GR2",room2,slot(DAY.WEDNESDAY,12,13));
        makeActive(s,sec);

        assertFalse(checker.isStudentSectionOverlaps(students,"25011007","GR2",sections));

    }

    @Test
    @DisplayName("Same classroom at the same time -> double booking detected")
    void classroomDoubleBooking() {
        Classroom room = new Classroom("D 110",40,"EEF");
        Section sec = addSection("GR1",room,slot(DAY.FRIDAY,10,12));

        assertTrue(checker.isClassroomBookingOverlaps(sections,slot(DAY.FRIDAY,10,12),room));
    }
}
