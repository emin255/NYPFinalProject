package service;

import exception.InstructorNotFoundException;
import exception.SectionNotFoundException;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

// AI: Gemini Neon — reviewed by <Arda>, <24.12.2026> — <Coded inside of skeleton code>
public class SectionManagerTest {

    private SectionManager sectionManager;
    private ArrayList<Section> sections;
    private ArrayList<Instructor> instructors;

    private Course course1;
    private Course course2;
    private Instructor instructor;
    private Classroom smallRoom;
    private Classroom largeRoom;
    private TimeSlot mon9To11;
    private TimeSlot mon10To12;
    private TimeSlot tue9To11;
    private ArrayList<TimeSlot> timeSlots;

    @BeforeEach
    void setUp() {
        sectionManager = new SectionManager();
        sections = new ArrayList<>();
        instructors = new ArrayList<>();

        course1 = new Course("BLM2012", "Object Oriented Programming", 4, "Computer Engineering", 2025);
        course2 = new Course("BLM2022", "Digital Logic Design", 3, "Computer Engineering", 2025);
        instructor = new Instructor("0", "Instructor", "Surname", (short) 2025);
        instructors.add(instructor);

        smallRoom = new Classroom("D-008", 30, "Electrical and Electronics Faculty");
        largeRoom = new Classroom("D-012", 80, "Electrical and Electronics Faculty");

        mon9To11 = new TimeSlot(DAY.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0));
        mon10To12 = new TimeSlot(DAY.MONDAY, LocalTime.of(10, 0), LocalTime.of(12, 0));
        tue9To11 = new TimeSlot(DAY.TUESDAY, LocalTime.of(9, 0), LocalTime.of(11, 0));
        timeSlots = new ArrayList<>(List.of(mon9To11));
    }

    //Tests for createSection

    @Test
    // checks if function creates and returns Section
    void createSection_returnsSection() {
        Section withRoom = sectionManager.createSection("Sec 1", course1, "0", 20, timeSlots);
        sections.add(withRoom);
        sectionManager.assignClassroom(sections,"Sec 1",smallRoom);
        Section withoutRoom = sectionManager.createSection("Sec 2", course1, "0", 30, timeSlots);

        assertNotNull(withRoom);
        assertEquals("Sec 1", withRoom.getSectionId());
        assertEquals(course1, withRoom.getCourse());
        assertEquals("0", withRoom.getInstructorId());
        assertEquals(20, withRoom.getQuota());
        assertEquals(smallRoom, withRoom.getClassroom());

        assertNotNull(withoutRoom);
        assertNull(withoutRoom.getClassroom());
    }

    @Test
    // checks if function throws exception when required fields are null, blank or invalid
    void createSection_throwsException_invInput() {
        ArrayList<TimeSlot> emptySlots = new ArrayList<>();
        ArrayList<TimeSlot> slotsNull = new ArrayList<>();
        slotsNull.add(null);

        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection(null, course1, "0", 20, timeSlots));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("   ", course1, "0", 20, timeSlots));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("Sec 1", null, "0", 20, timeSlots));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("Sec 1", course1, "", 20, timeSlots));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("Sec 1", course1, "0", 0, timeSlots));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("Sec 1", course1, "0", 20, null));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("Sec 1", course1, "0", 20, emptySlots));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.createSection("Sec 1", course1, "0", 20, slotsNull));
    }


    @Test
    // checks if function updates section fields while inputs are valid
    void updateSection_updatesFields() {
        Section sec = sectionManager.createSection("Sec 1", course1, "0", 20, timeSlots);
        sections.add(sec);
        sectionManager.assignClassroom(sections,"Sec 1",smallRoom);

        ArrayList<TimeSlot> updatedSlots = new ArrayList<>(List.of(tue9To11));
        sectionManager.updateSection(sections, "Sec 1", course2, "1", 50, updatedSlots, largeRoom);

        assertEquals(course2, sec.getCourse());
        assertEquals("1", sec.getInstructorId());
        assertEquals(50, sec.getQuota());
        assertEquals(updatedSlots, sec.getTimeSlots());
        assertEquals(largeRoom, sec.getClassroom());
    }

    @Test
    // checks if function throws exception when section is not found or inputs are invalid
    void updateSection_throwsException() {
        Section sec = sectionManager.createSection("Sec 1", course1, "0", 20, timeSlots);
        sections.add(sec);
        sectionManager.assignClassroom(sections,"Sec 1",smallRoom);

        assertThrows(SectionNotFoundException.class, () -> sectionManager.updateSection(sections, "Unknown section", course2, "0", 20, timeSlots, smallRoom));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.updateSection(sections, "Sec 1", null, "0", 20, timeSlots, smallRoom));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.updateSection(sections, "Sec 1", course2, " ", 20, timeSlots, smallRoom));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.updateSection(sections, "Sec 1", course2, "0", -5, timeSlots, smallRoom));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.updateSection(sections, "Sec 1", course2, "0", 40, timeSlots, smallRoom));
    }

    //Tests for deleteSection

    @Test
    // checks if function removes section and drops active and waitlisted enrollments
    void deleteSection_removesSectionAndDropsEnrollments() {
        Section sec = sectionManager.createSection("Sec 1", course1, "0", 20, timeSlots);
        sections.add(sec);
        sectionManager.assignClassroom(sections,"Sec 1",smallRoom);
        instructor.addGivenSection(sec);

        Student activeStu = new Student("25011007", "Arda", "Akyuz", (short) 2025, "Computer Engineering");
        Enrollment activeEnroll = new Enrollment("1", activeStu, sec, LocalDate.now(), STATUS.ACTIVE);
        sec.addStudent(activeStu);
        activeStu.addEnrollment(activeEnroll);

        Student waitStu = new Student("25011036", "Emin", "Karagoz", (short) 2025, "Computer Engineering");
        Enrollment waitEnroll = new Enrollment("2", waitStu, sec, LocalDate.now(), STATUS.WAITLISTED);
        sec.addToWaitlist(waitEnroll);
        waitStu.addEnrollment(waitEnroll);

        sectionManager.deleteSection(sections, "Sec 1", instructors);

        assertFalse(sections.contains(sec));
        assertFalse(instructor.getGivenSection().contains(sec));
        assertTrue(sec.getStudents().isEmpty());
        assertNull(sec.pollWaitlist());

        assertEquals(STATUS.DROPPED, activeEnroll.getStatus());
        assertFalse(activeStu.getCurrentEnrollments().contains(activeEnroll));

        assertEquals(STATUS.DROPPED, waitEnroll.getStatus());
        assertFalse(waitStu.getCurrentEnrollments().contains(waitEnroll));
    }

    @Test
    // checks if function throws exception when section or instructor is not found
    void deleteSection_throwsException() {
        Section sec = sectionManager.createSection("Sec 1", course1, "Unknown instructor", 20, timeSlots);
        sections.add(sec);
        sectionManager.assignClassroom(sections,"Sec 1",smallRoom);

        assertThrows(SectionNotFoundException.class, () -> sectionManager.deleteSection(sections, "Unknown section", instructors));
        assertThrows(InstructorNotFoundException.class, () -> sectionManager.deleteSection(sections, "Sec 1", instructors));
    }

    //Tests for assignClassroom

    @Test
    // checks if function assigns classroom and returns true when available
    void assignClassroom_returnsTrue() {
        Section sec = sectionManager.createSection("Sec 1", course1, "0", 20, timeSlots);
        sections.add(sec);

        assertTrue(sectionManager.assignClassroom(sections, "Sec 1", smallRoom));
        assertEquals(smallRoom, sec.getClassroom());
    }

    @Test
    // checks if function returns false when classroom booking overlaps
    void assignClassroom_returnsFalse() {
        Section baseSec = sectionManager.createSection("Sec 1", course1, "0", 20, new ArrayList<>(List.of(mon9To11)));
        sections.add(baseSec);
        sectionManager.assignClassroom(sections,"Sec 1", smallRoom);
        Section invSec = sectionManager.createSection("Sec 2", course2, "0", 20, new ArrayList<>(List.of(mon10To12)));
        sections.add(baseSec);
        sections.add(invSec);

        assertFalse(sectionManager.assignClassroom(sections, "Sec 2", smallRoom));
        assertNull(invSec.getClassroom());
    }

    @Test
    // checks if function throws exception when classroom is null or capacity is insufficient
    void assignClassroom_throwsException() {
        Section sec = sectionManager.createSection("Sec 1", course1, "0", 40, timeSlots);
        sections.add(sec);

        assertThrows(IllegalArgumentException.class, () -> sectionManager.assignClassroom(sections, "Sec 1", null));
        assertThrows(IllegalArgumentException.class, () -> sectionManager.assignClassroom(sections, "Sec 1", smallRoom));
    }

    @Test
    // checks if function throws exception when section is not found
    void assignClassroom_throwsException_sectionNotFound() {
        assertThrows(SectionNotFoundException.class, () -> sectionManager.assignClassroom(sections, "Unknown section", smallRoom));
    }
}