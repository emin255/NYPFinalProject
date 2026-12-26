package service;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by Arda, 25.12.2026 — fixture kept, test cases written by Arda (except failedUpdateRollsBack, see below)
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
    // Regression test for an error introduced during our own fix. (Not a defect in the AI-generated SectionManager)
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
        // emptySec is an empty ArrayList<Section>; instructor 1 has no section after the update
        assertEquals(sections,instructors.get(1).getGivenSection());
        // sections only contains sec; instructor 2 also has sec, so both lists are equal

    }
    @Test
    @DisplayName("updateSection increasing the quota is applied")
    void increaseQuotaIsApplied() {
        Section sec = create("I1",60,slot(DAY.THURSDAY,9,11));
        manager.assignClassroom(sections, sec.getSectionId(), room);
        ArrayList<TimeSlot> timeSlots= new ArrayList<>();
        timeSlots.add(slot(DAY.THURSDAY,9,11));
        manager.updateSection(sections,sec.getSectionId(),course,"I1",70,timeSlots,room,students,instructors);
        assertEquals(70,sec.getQuota());
    }

    @Test
    @DisplayName("updateSection increasing the quota exceeds classroom limit throws Exception")
    void quotaExceededException() {
        Section sec = create("I1",60,slot(DAY.THURSDAY,9,11));
        manager.assignClassroom(sections, sec.getSectionId(), room);
        ArrayList<TimeSlot> timeSlots= new ArrayList<>();
        timeSlots.add(slot(DAY.THURSDAY,9,11));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,() -> manager.updateSection(sections,sec.getSectionId(),course,"I1",80,timeSlots,room,students,instructors));
    }
    // AI: Claude Opus 5.5 (claude.ai) — written by Claude, reviewed by Emin, 26.12.2026 — no changes
    @Test
    @DisplayName("updateSection rolls back all fields when the classroom is double-booked")
    void failedUpdateRollsBack() {
        Section a = create("I1", 50, slot(DAY.MONDAY, 9, 11));
        manager.assignClassroom(sections, a.getSectionId(), room);
        Section b = create("I1", 40, slot(DAY.TUESDAY, 9, 11));
        manager.assignClassroom(sections, b.getSectionId(), room);

        ArrayList<TimeSlot> clash = new ArrayList<>(List.of(slot(DAY.MONDAY, 9, 11)));
        assertThrows(IllegalStateException.class, () -> manager.updateSection(
                sections, b.getSectionId(), course, "I1", 60, clash, room, students, instructors));

        assertEquals(40, b.getQuota());   // fails before the fix: quota stays 60
    }
}
