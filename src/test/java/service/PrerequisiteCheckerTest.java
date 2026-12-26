package service;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <23.12.2026> — <fixture kept as is, all test cases written by emin>
// AI wrote only the fixture and helpers below. Test cases (inputs, expected results) are chosen by Emin.
class PrerequisiteCheckerTest {

    /** Fixed "today" so the year rule does not depend on the day the tests run. */
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);

    private PrerequisiteChecker checker;
    private ArrayList<Student> students;
    private ArrayList<Section> sections;

    // Ready-made data. On TODAY a student who entered in 2025 is in year 2.
    private Student student;           // id "S1", entryYear 2025 -> year 2
    private Course intro;              // "BLM1011", year 1, 3 credits, no prerequisites
    private Course advanced;           // "BLM2012", year 2, 3 credits, prerequisite: intro
    private Section advancedSection;   // "SEC-ADV", section of advanced

    @BeforeEach
    void setUp() {
        checker = new PrerequisiteChecker();
        students = new ArrayList<>();
        sections = new ArrayList<>();

        student = new Student("S1", "Test", "Student", (short) 2025, "CE");
        students.add(student);

        intro = new Course("BLM1011", "Intro", 3, "CE", 1);
        advanced = new Course("BLM2012", "Advanced", 3, "CE", 2);
        advanced.addPrerequisite(intro);

        advancedSection = addSection("SEC-ADV", advanced);
    }

    // ---------------- helpers ----------------

    /** Creates a section for the course (quota 50, no time slots) and registers it in the sections list. */
    private Section addSection(String sectionId, Course course) {
        Section s = new Section(sectionId, course, "Instructor", 50, new ArrayList<>(), null);
        sections.add(s);
        return s;
    }

    /** Puts a finished course with the given grade into the student's transcript. */
    private void giveGrade(Student s, Course course, LetterGrade grade) {
        s.getCompletedCourses().addCourse(new CWG(course, grade));
    }

    /**
     * Gives the student ACTIVE enrollments worth exactly the given number of credits
     * (one filler course per call), so the credit-limit rule can be tested.
     */
    private void giveActiveCredits(Student s, int credits) {
        Course filler = new Course("FILL-" + credits + "-" + s.getCurrentEnrollments().size(),
                "Filler", credits, "CE", 1);
        Section fillerSection = addSection("SEC-" + filler.getCourseCode(), filler);
        s.addEnrollment(new Enrollment("E-" + filler.getCourseCode(), s, fillerSection, TODAY, STATUS.ACTIVE));
    }

    /** Shortcut for the call under test, always with the fixed date. */
    private boolean canTake(Student s, Section section) {
        return checker.isStudentCompatibleforSection(s.getId(), students, sections, section.getSectionId(), TODAY);
    }

    // ---------------- tests: fill in (Emin) ----------------
    // Each test: Arrange (helpers above) -> Act (canTake) -> Assert (assertTrue / assertFalse).

    @Test
    @DisplayName("Prerequisite never taken -> rejected")
    void prerequisiteNotTaken() {
        boolean result = canTake(student,advancedSection);
        assertFalse(result);
    }

    @Test
    @DisplayName("Prerequisite passed -> accepted")
    void prerequisitePassed() {
        giveGrade(student,intro,LetterGrade.AA);
        boolean result = canTake(student,advancedSection);
        assertTrue(result);
    }

    @Test
    @DisplayName("Prerequisite failed with FF -> rejected")
    void prerequisiteFailed() {
        giveGrade(student,intro,LetterGrade.FF);
        boolean result = canTake(student,advancedSection);
        assertFalse(result);
    }

    @Test
    @DisplayName("Credit limit: one credit over the limit -> rejected")
    void overCreditLimit() {
        giveGrade(student,intro,LetterGrade.AA);
        giveActiveCredits(student,23);
        boolean result = canTake(student,advancedSection);
        assertFalse(result);
    }

    @Test
    @DisplayName("Credit limit: exactly at the limit -> accepted")
    void exactlyAtCreditLimit() {
        giveGrade(student,intro,LetterGrade.AA);
        giveActiveCredits(student,22);
        boolean result = canTake(student,advancedSection);
        assertTrue(result);
    }

    @Test
    @DisplayName("Repeating a course failed with FF -> accepted (PDF case)")
    void repeatingFailedCourse() {
        giveGrade(student,intro,LetterGrade.FF);
        Section introSection = addSection("INTRO",intro);
        boolean result = canTake(student,introSection);
        assertTrue(result);
    }

    @Test
    @DisplayName("Year rule: course one year above -> accepted")
    void courseOneYearAbove() {
        Course thirdYearCourse = new Course("BLM3013","thirdYear",4,"CE",3);
        Section thirdYearSection = addSection("third",thirdYearCourse);
        boolean result = canTake(student,thirdYearSection);
        assertTrue(result);
    }

    @Test
    @DisplayName("Year rule: course two years above -> rejected")
    void courseTwoYearsAbove() {
        Course fourthYearCourse = new Course("BLM4014","fourthYear",4,"CE",4);
        Section fourthYearSection = addSection("fourth",fourthYearCourse);
        boolean result = canTake(student,fourthYearSection);
        assertFalse(result);
    }
}