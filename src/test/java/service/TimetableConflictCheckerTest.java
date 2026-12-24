package service;

import exception.SectionNotFoundException;
import exception.StudentNotFoundException;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

// AI: Gemini Neon — reviewed by <Arda>, <24.12.2026> — <Coded inside of skeleton code>
public class TimetableConflictCheckerTest {

    private TimetableConflictChecker conflictChecker;
    private ArrayList<Student> students;
    private ArrayList<Section> sections;

    private Course course1;
    private Course course2;
    private Classroom classroomA;
    private Classroom classroomB;
    private TimeSlot mon9To11;
    private TimeSlot mon10To12;
    private TimeSlot mon11To13;
    private TimeSlot tue9To11;
    private Student student;

    @BeforeEach
    void setUp() {
        conflictChecker = new TimetableConflictChecker();
        students = new ArrayList<>();
        sections = new ArrayList<>();

        course1 = new Course("BLM2012", "Object Oriented Programming", 4,"Computer Engineering",2025);
        course2 = new Course("BLM2022", "Digital Logic Design", 3,"Computer Engineering",2025);
        classroomA = new Classroom("D-012", 80,"Electrical and Electronics Faculty");
        classroomB = new Classroom("D-008", 30,"Electrical and Electronics Faculty");

        mon9To11 = new TimeSlot(DAY.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0));
        mon10To12 = new TimeSlot(DAY.MONDAY, LocalTime.of(10, 0), LocalTime.of(12, 0));
        mon11To13 = new TimeSlot(DAY.MONDAY, LocalTime.of(11, 0), LocalTime.of(13, 0));
        tue9To11 = new TimeSlot(DAY.TUESDAY, LocalTime.of(9, 0), LocalTime.of(11, 0));

        student = new Student("25011007", "Arda","Akyuz",(short) 2025,"Computer Engineering");
        students.add(student);
    }

    //Tests for isStudentSectionOverlaps

    @Test
    // checks if the function returns true when Overlap happens
    void isStudentSectionOverlaps_returnsTrue() {
        Section sec = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomA);
        Section overlapSec = new Section("Sec 2", course2, "0", 30, new ArrayList<>(List.of(mon10To12)), classroomB);
        sections.add(sec);
        sections.add(overlapSec);

        Enrollment activeEnrollment = new Enrollment("1",student, sec,LocalDate.now(),STATUS.ACTIVE);
        student.addEnrollment(activeEnrollment);

        assertTrue(conflictChecker.isStudentSectionOverlaps(students, "25011007", "Sec 2", sections));
    }

    @Test
    // checks if the function returns false when there is no overlap
    void isStudentSectionOverlaps_returnsFalse() {
        Section checkSec = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomA);
        Section limitSec = new Section("Sec 2", course2, "0", 30, new ArrayList<>(List.of(mon11To13)), classroomB);
        Section daySec = new Section("Sec 3", course2, "0", 30, new ArrayList<>(List.of(tue9To11)), classroomB);
        sections.add(checkSec);
        sections.add(limitSec);
        sections.add(daySec);

        Enrollment activeEnrollment = new Enrollment("1",student, checkSec,LocalDate.now(),STATUS.ACTIVE);
        student.addEnrollment(activeEnrollment);

        assertFalse(conflictChecker.isStudentSectionOverlaps(students, "25011007", "Sec 2", sections));
        assertFalse(conflictChecker.isStudentSectionOverlaps(students, "25011007", "Sec 3", sections));
    }

    @Test
    //checks if the function returns false when overlap happens with a not ACTIVE Section
    void isStudentSectionOverlaps_returnsFalse_IsNotActive() {
        Section dropSec = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomA);
        Section waitSec = new Section("Sec 2", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomB);
        Section checkSec = new Section("Sec 3", course2, "0", 30, new ArrayList<>(List.of(mon10To12)), classroomB);
        sections.add(dropSec);
        sections.add(waitSec);
        sections.add(checkSec);

        student.addEnrollment(new Enrollment("1",student, dropSec, LocalDate.now(), STATUS.DROPPED));
        student.addEnrollment(new Enrollment("2",student, waitSec, LocalDate.now(), STATUS.WAITLISTED));

        assertFalse(conflictChecker.isStudentSectionOverlaps(students, "25011007", "Sec 3", sections));
    }

    @Test
    // checks if function throws exception when Student or Section can not found
    void isStudentSectionOverlaps_throwsException() {
        Section sec = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomA);
        sections.add(sec);

        assertThrows(StudentNotFoundException.class, () -> conflictChecker.isStudentSectionOverlaps(students, "Unknown student", "Sec 1", sections));
        assertThrows(SectionNotFoundException.class, () -> conflictChecker.isStudentSectionOverlaps(students, "25011007", "Unknown section", sections));
    }

    //Tests for isClassroomBookingOverlaps

    @Test
    // checks if function returns true when same Classroom and timeSlot choosen
    void isClassroomBookingOverlaps_returnsTrue() {
        Section sec = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomA);
        sections.add(sec);
        assertTrue(conflictChecker.isClassroomBookingOverlaps(sections, mon10To12, classroomA));
    }

    @Test
    // checks if function returns false when Classroom XOR timeSlot overlaps
    void isClassroomBookingOverlaps_returnsFalse() {
        Section existingSection = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), classroomA);
        sections.add(existingSection);
        assertFalse(conflictChecker.isClassroomBookingOverlaps(sections, mon10To12, classroomB));
        assertFalse(conflictChecker.isClassroomBookingOverlaps(sections, mon11To13, classroomA));
        assertFalse(conflictChecker.isClassroomBookingOverlaps(sections, tue9To11, classroomA));
    }

    @Test
    //checks if function returns false when input is null
    void isClassroomBookingOverlaps_returnsFalse_NULL() {
        assertFalse(conflictChecker.isClassroomBookingOverlaps(null, mon9To11, classroomA));
        assertFalse(conflictChecker.isClassroomBookingOverlaps(sections, null, classroomA));
        assertFalse(conflictChecker.isClassroomBookingOverlaps(sections, mon9To11, null));
    }

    @Test
    // checks if function skips sections with null classroom
    void isClassroomBookingOverlaps_skipsNullClassroom() {
        Section unassignedSection = new Section("Sec 1", course1, "0", 30, new ArrayList<>(List.of(mon9To11)), null);
        sections.add(null);
        sections.add(unassignedSection);
        assertFalse(conflictChecker.isClassroomBookingOverlaps(sections, mon10To12, classroomA));
    }
}