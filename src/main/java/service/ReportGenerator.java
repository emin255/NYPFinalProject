package service;

import model.Classroom;
import model.Instructor;
import model.Section;
import model.TimeSlot;

import java.time.Duration;
import java.util.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Arda>, <24.12.2026> — <nothing changed after review>
/**
 * Scenario 2 reports. Works on a SNAPSHOT taken on the GUI thread (snapshot(...)), never on the live
 * objects, so the background thread cannot see half-changed data or hit a ConcurrentModificationException
 * while an admin edits sections at the same time.
 */
public class ReportGenerator {

    /** Hours a classroom can be booked per week: MON-FRI, 08:00-20:00. */
    public static final int AVAILABLE_HOURS_PER_WEEK = 5 * 12;

    /** Immutable copy of the numbers a report needs from one section. */
    public record SectionInfo(String sectionId, String courseCode, String instructorId, String roomId,
                              int roomCapacity, int enrolled, int quota, double weeklyHours) {
    }

    /** Immutable input of one report run. */
    public record Snapshot(List<SectionInfo> sections, List<String> roomIds, Map<String, String> instructorNames) {
    }

    /** Call on the GUI thread: copies everything the reports read. */
    public static Snapshot snapshot(List<Section> sections, List<Classroom> classrooms, List<Instructor> instructors) {
        List<SectionInfo> infos = new ArrayList<>();
        for (Section s : sections) {
            double hours = 0;
            for (TimeSlot t : s.getTimeSlots()) {
                hours += Duration.between(t.getStartHour(), t.getEndHour()).toMinutes() / 60.0;
            }
            Classroom room = s.getClassroom();
            infos.add(new SectionInfo(s.getSectionId(), s.getCourse().getCourseCode(), s.getInstructorId(),
                    room == null ? null : room.getRoomId(), room == null ? 0 : room.getCapacity(),
                    s.getEnrolledCount(), s.getQuota(), hours));
        }
        List<String> roomIds = new ArrayList<>();
        for (Classroom c : classrooms) {
            roomIds.add(c.getRoomId());
        }
        Map<String, String> names = new LinkedHashMap<>();
        for (Instructor i : instructors) {
            names.put(i.getId(), i.getName() + " " + i.getSurname());
        }
        return new Snapshot(infos, roomIds, names);
    }

    /** Rows: section, course, enrolled, quota, occupancy % (enrolled / quota). */
    public List<Object[]> sectionOccupancy(Snapshot snap) {
        List<Object[]> rows = new ArrayList<>();
        for (SectionInfo s : snap.sections()) {
            rows.add(new Object[]{s.sectionId(), s.courseCode(), s.enrolled(), s.quota(), percent(s.enrolled(), s.quota())});
        }
        return rows;
    }

    /**
     * Rows: classroom, sections booked, booked hours/week, time utilisation % (booked / AVAILABLE_HOURS_PER_WEEK),
     * seat utilisation % (students in its sections / (capacity x sections)).
     */
    public List<Object[]> classroomUtilisation(Snapshot snap) {
        List<Object[]> rows = new ArrayList<>();
        for (String roomId : snap.roomIds()) {
            int count = 0;
            int students = 0;
            int seats = 0;
            double hours = 0;
            for (SectionInfo s : snap.sections()) {
                if (roomId.equals(s.roomId())) {
                    count++;
                    hours += s.weeklyHours();
                    students += s.enrolled();
                    seats += s.roomCapacity();
                }
            }
            rows.add(new Object[]{roomId, count, String.format(Locale.US, "%.1f", hours),
                    percent(hours, AVAILABLE_HOURS_PER_WEEK), percent(students, seats)});
        }
        return rows;
    }

    /** Rows: instructor, sections, enrolled, total quota, occupancy % over all their sections. */
    public List<Object[]> instructorOccupancy(Snapshot snap) {
        List<Object[]> rows = new ArrayList<>();
        for (Map.Entry<String, String> in : snap.instructorNames().entrySet()) {
            int count = 0;
            int enrolled = 0;
            int quota = 0;
            for (SectionInfo s : snap.sections()) {
                if (in.getKey().equals(s.instructorId())) {
                    count++;
                    enrolled += s.enrolled();
                    quota += s.quota();
                }
            }
            rows.add(new Object[]{in.getValue() + " (" + in.getKey() + ")", count, enrolled, quota, percent(enrolled, quota)});
        }
        return rows;
    }

    private static String percent(double part, double whole) {
        return whole == 0 ? "-" : String.format(Locale.US, "%.0f%%", 100.0 * part / whole);
    }
}
