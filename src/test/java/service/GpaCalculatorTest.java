package service;

import exception.NullTranscriptException;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by Arda, 25.12.2026 — fixture kept, test cases written by Arda (except nullTranscript, see below).
class GpaCalculatorTest {

    /** Doubles are compared with a tolerance: assertEquals(expected, actual, DELTA). */
    private static final double DELTA = 0.001;

    private GpaCalculator calculator;
    private Transcript transcript;

    @BeforeEach
    void setUp() {
        calculator = new GpaCalculator();
        transcript = new Transcript();
    }

    // ---------------- helpers ----------------

    /** New course with the given code and credits. */
    private Course course(String code, int credits) {
        return new Course(code, "Course " + code, credits, "CE", 1);
    }

    /** Adds (or, for the same course, replaces) a grade in the transcript. */
    private void grade(Course c, LetterGrade g) {
        transcript.addCourse(new CWG(c, g));
    }

    // ---------------- tests required by the PDF: fill in (Arda) ----------------
    // Coefficients: AA 4.0, BA 3.5, BB 3.0, CB 2.5, CC 2.0, DC 1.5, DD 1.0, FD 0.5, FF 0.0
    // GPA = sum(credits * coefficient) / sum(credits)

    @Test
    @DisplayName("Transcript with mixed grades -> weighted GPA")
    void mixedGrades() {
        grade(course("BLM 2012",4),LetterGrade.BB);
        grade(course("BLM 1042",2),LetterGrade.CC);
        grade(course("BLM 1103",6),LetterGrade.BA);

        double expected = ((3.0)*4+(2.0*2)+(3.5*6)) / 12;
        assertEquals(expected,calculator.calculateGPA(transcript),DELTA);
    }

    @Test
    @DisplayName("Empty transcript -> GPA 0, no exception")
    void emptyTranscript() {
        assertEquals(0.0,calculator.calculateGPA(transcript),DELTA);
    }

    @Test
    @DisplayName("Repeated course -> only the latest grade counts")
    void repeatedCourseLatestGradeCounts() {
        grade(course("BLM 2012",6),LetterGrade.FF);
        grade(course("BLM 1042",2),LetterGrade.CC);
        grade(course("BLM 2012",6),LetterGrade.BA);

        double expected = ((2.0*2)+(3.5*6)) / 8;

        assertEquals(expected,calculator.calculateGPA(transcript),DELTA);
    }
    // AI: Claude Opus 5.5 (claude.ai) — written by Claude, reviewed by Arda, 25.12.2026 — no changes
    @Test
    @DisplayName("If transcript == null case throws exception")
    void nullTranscript(){
        NullTranscriptException e = assertThrows(NullTranscriptException.class, () -> calculator.calculateGPA(null));
    }
}
