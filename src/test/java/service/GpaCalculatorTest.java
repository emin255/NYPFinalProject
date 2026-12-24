package service;

import exception.NullCourseListException;
import exception.NullTranscriptException;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

// AI: Gemini Neon — reviewed by <Arda>, <24.12.2026> — <Coded inside of skeleton code>
public class GpaCalculatorTest {

    private GpaCalculator gpaCalculator;
    private Course course3Credits;
    private Course course4Credits;

    @BeforeEach
    void setUp() {
        gpaCalculator = new GpaCalculator();
        course3Credits = new Course("BLM2022", "Digital Logic Design", 3, "Computer Engineering", 2025);
        course4Credits = new Course("BLM2012", "Object Oriented Programming", 4, "Computer Engineering", 2025);
    }

    //Tests for calculateGPA

    @Test
    // checks if function returns GPA
    void calculateGPA_returnsWeightedAverage() {
        Transcript transcript = new Transcript();
        transcript.addCourse(new CWG(course3Credits, LetterGrade.AA));
        transcript.addCourse(new CWG(course4Credits, LetterGrade.BB));

        double expected = (3 * LetterGrade.AA.getCoefficient() + 4 * LetterGrade.BB.getCoefficient()) / 7.0;
        assertEquals(expected, gpaCalculator.calculateGPA(transcript), 1e-6);
    }

    @Test
    // checks if function returns 0.0 for empty transcript
    void calculateGPA_returnsZero_emptyTranscript() {
        Transcript emptyTranscript = new Transcript();
        assertEquals(0.0, gpaCalculator.calculateGPA(emptyTranscript), 1e-6);
    }

    @Test
    // checks if function uses latest grade when a course is repeated
    void calculateGPA_usesLatestGrade_repeatedCourse() {
        Transcript transcript = new Transcript();
        transcript.addCourse(new CWG(course3Credits, LetterGrade.FF));
        transcript.addCourse(new CWG(course3Credits, LetterGrade.AA));

        assertEquals(LetterGrade.AA.getCoefficient(), gpaCalculator.calculateGPA(transcript), 1e-6);
    }

    @Test
    // checks if function throws exception when transcript is null
    void calculateGPA_throwsException_NULL() {
        assertThrows(NullTranscriptException.class, () -> gpaCalculator.calculateGPA(null));
    }

    //Tests for totalCredit

    @Test
    // checks if function returns sum of credits
    void totalCredit_returnsSum() {
        ArrayList<Course> courses = new ArrayList<>();
        courses.add(course3Credits);
        courses.add(course4Credits);

        assertEquals(7, gpaCalculator.totalCredit(courses));
    }

    @Test
    // checks if function returns 0 for empty Course list
    void totalCredit_returnsZero_emptyList() {
        ArrayList<Course> emptyCourses = new ArrayList<>();
        assertEquals(0, gpaCalculator.totalCredit(emptyCourses));
    }

    @Test
    // checks if function skips null elements in Course list
    void totalCredit_skipsNullElements() {
        ArrayList<Course> courses = new ArrayList<>();
        courses.add(course3Credits);
        courses.add(null);
        courses.add(course4Credits);

        assertEquals(7, gpaCalculator.totalCredit(courses));
    }

    @Test
    // checks if function throws exception when course list is null
    void totalCredit_throwsException_NULL() {
        assertThrows(NullCourseListException.class, () -> gpaCalculator.totalCredit(null));
    }
}