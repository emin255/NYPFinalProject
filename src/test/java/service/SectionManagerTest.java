package service;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
// AI wrote only the fixture and helpers below. Test cases are written by Arda.
// These tests were added AFTER finding defects in the AI-generated SectionManager.
class SectionManagerTest {

    private SectionManager manager;
    private ArrayList<Section> sections;
    private ArrayList<Instructor> instructors;
    private ArrayList<Student> students;
    private Course course;
    private Classroom room;

    @BeforeEach
    void setUp() {
        manager = new SectionManager();
        sections = new ArrayList<>();
        instructors = new ArrayList<>(List.of(
                new Instructor("I1", "First", "Instructor", (short) 2010),
                new Instructor("I2", "Second", "Instructor", (short) 2015)));
        students = new ArrayList<>();
        course = new Course("BLM2012", "OOP", 5, "CE", 1);
        room = new Classroom("D-101", 70, "B");
    }

    // ---------------- helpers ----------------

    private TimeSlot slot(DAY day, int fromHour, int toHour) {
        return new TimeSlot(day, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0));
    }

    /** Creates a section through the manager and does what the caller must do: add it and link the instructor. */
    private Section create(String instructorId, int quota, TimeSlot... slots) {
        Section s = manager.createSection(sections, course, instructorId, quota, new ArrayList<>(List.of(slots)));
        sections.add(s);
        Lookup.findInstructor(instructors, instructorId).addGivenSection(s);
        return s;
    }

    // ---------------- tests: fill in (Arda) ----------------
    // update call: manager.updateSection(sections, id, course, instructorId, quota, timeSlots, classroom, students, instructors)

    @Test
    @DisplayName("Assigning the same classroom again succeeds (section must not conflict with itself)")
    void reassignSameClassroom() {
        Section sec = create("I1",60,slot(DAY.THURSDAY,9,11));
        assertTrue(manager.assignClassroom(sections, sec.getSectionId(), room));
        assertTrue(manager.assignClassroom(sections,sec.getSectionId(),room));
    }

    @Test
    // Regression test for an error introduced during our own fix. (Not defect in the AI-generated SectionManager)
    @DisplayName("updateSection lowering the quota is applied")
    void lowerQuotaIsApplied() {
        Section sec = create("I1",60,slot(DAY.THURSDAY,9,11));
        manager.assignClassroom(sections, sec.getSectionId(), room);
        ArrayList<TimeSlot> timeSlots= new ArrayList<>();
        timeSlots.add(slot(DAY.THURSDAY,9,11));
        manager.updateSection(sections,sec.getSectionId(),course,"I1",20,timeSlots,room,students,instructors);
        assertEquals(20,sec.getQuota());
    }

    @Test
    @DisplayName("Changing the instructor moves the section between instructors' lists")
    void instructorChangeMovesSection() {
        Section sec = create("I1",60,slot(DAY.THURSDAY,9,11));
        manager.assignClassroom(sections,sec.getSectionId(),room);
        ArrayList<TimeSlot> timeSlots= new ArrayList<>();
        timeSlots.add(slot(DAY.THURSDAY,9,11));
        manager.updateSection(sections, sec.getSectionId(), course,"I2",60,timeSlots,room,students,instructors);
        assertEquals("I2",sec.getInstructorId());
        ArrayList<Section> emptySec = new ArrayList<>();
        assertEquals(emptySec,instructors.get(0).getGivenSection());
        //emptySec is an empty ArrayList of Section and instructor 1 has no section after update
        assertEquals(sections,instructors.get(1).getGivenSection());
        // sections only have sec Section and instructor 2 also has sec Section it returns equal

    }
}
