package service;

import exception.*;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
// AI wrote only the fixture and helpers below. Test cases (inputs, expected results) are chosen by Emin.
class EnrollmentManagerTest {

    private EnrollmentManager manager;
    private ArrayList<Section> sections;
    private ArrayList<Student> students;
    private Course course;

    /**
     * The checkers are replaced by versions that always allow the enrollment, so these tests check only
     * EnrollmentManager's own rules (quota, unknown ids, drop, waitlist). The checkers have their own tests.
     */
    @BeforeEach
    void setUp() {
        PrerequisiteChecker alwaysEligible = new PrerequisiteChecker() {
            @Override
            public boolean isStudentCompatibleforSection(String studentId, ArrayList<Student> students,
                                                         ArrayList<Section> sections, String sectionId) {
                return true;
            }
        };
        TimetableConflictChecker neverConflicts = new TimetableConflictChecker() {
            @Override
            public boolean isStudentSectionOverlaps(ArrayList<Student> students, String studentId,
                                                    String sectionId, ArrayList<Section> sections) {
                return false;
            }
        };
        manager = new EnrollmentManager(alwaysEligible, neverConflicts);
        sections = new ArrayList<>();
        students = new ArrayList<>();
        course = new Course("BLM2012", "OOP", 5, "CE", 1);
    }

    // ---------------- helpers ----------------

    /** New empty section with the given quota, registered in the sections list. */
    private Section addSection(String sectionId, int quota) {
        Section s = new Section(sectionId, course, "Instructor", quota, new ArrayList<>(), null);
        sections.add(s);
        return s;
    }

    /** New student with no history, registered in the students list. */
    private Student addStudent(String id) {
        Student s = new Student(id, "Test", "Student", (short) 2025, "CE");
        students.add(s);
        return s;
    }

    /** Enrolls through the normal (synchronized) entry point. */
    private void enroll(Student st, Section sec) {
        manager.enrollStudent(sections, sec.getSectionId(), students, st.getId());
    }

    private void drop(Student st, Section sec) {
        manager.dropStudent(sections, sec.getSectionId(), students, st.getId());
    }

    // ---------------- tests required by the PDF: fill in (Emin) ----------------
    // Exceptions: assertThrows(SectionFullException.class, () -> enroll(...));
    // Counters:   assertEquals(expected, section.getEnrolledCount());

    @Test
    @DisplayName("Drop decreases enrolledCount")
    void dropDecreasesEnrolledCount() {
        Section newSection = addSection("SEC",50);
        Student s = addStudent("S1");
        enroll(s,newSection);
        assertEquals(1,newSection.getEnrolledCount());
        drop(s,newSection);
        assertEquals(0,newSection.getEnrolledCount());
    }

    @Test
    @DisplayName("Enrolling into a full section throws SectionFullException")
    void enrollIntoFullSectionThrows() {
        Section newSection = addSection("SEC",1);
        Student s = addStudent("S1");
        Student s2 = addStudent("S2");
        enroll(s,newSection);
        assertThrows(SectionFullException.class, ()-> enroll(s2,newSection));
    }

    @Test
    @DisplayName("Enrolling into a non-existent section throws SectionNotFoundException")
    void enrollIntoMissingSectionThrows() {
        Student s = addStudent("S1");
        assertThrows(SectionNotFoundException.class, ()-> manager.enrollStudent(sections, "YOK",students,s.getId()));
    }

    // ---------------- optional: your own cases (e.g. waitlist FIFO, double enrollment) ----------------
}
