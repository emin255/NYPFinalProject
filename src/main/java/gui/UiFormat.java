package gui;

import model.Instructor;
import model.Section;
import model.TimeSlot;

import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** Small text helpers shared by the screens. */
final class UiFormat {

    private UiFormat() {
    }

    /** "MON 09:00-11:00, WED 09:00-11:00" */
    static String timeSlots(Section section) {
        List<String> parts = new ArrayList<>();
        for (TimeSlot t : section.getTimeSlots()) {
            parts.add(t.getDay().name().substring(0, 3) + " " + t.getStartHour() + "-" + t.getEndHour());
        }
        return parts.isEmpty() ? "-" : String.join(", ", parts);
    }

    /** Instructor's full name for a section, or the stored id if no such instructor exists. */
    static String instructorName(Section section, List<Instructor> instructors) {
        for (Instructor in : instructors) {
            if (in.getId().equals(section.getInstructorId())) {
                return in.getName() + " " + in.getSurname();
            }
        }
        return section.getInstructorId();
    }

    static String classroom(Section section) {
        return section.getClassroom() == null ? "-" : section.getClassroom().getRoomId();
    }
}
