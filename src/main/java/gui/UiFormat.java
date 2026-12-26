package gui;

import model.DAY;
import model.Instructor;
import model.Section;
import model.TimeSlot;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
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

    /** Same format as timeSlots(): "MON 09:00-11:00, WED 13:00-15:00" (comma or semicolon separated). */
    static String timeSlotsText(List<TimeSlot> slots) {
        List<String> parts = new ArrayList<>();
        for (TimeSlot t : slots) {
            parts.add(t.getDay().name().substring(0, 3) + " " + t.getStartHour() + "-" + t.getEndHour());
        }
        return String.join(", ", parts);
    }

    /**
     * Parses "MON 09:00-11:00, WED 13:00-15:00". Day = first three letters of a DAY name.
     * @throws IllegalArgumentException with a readable message if any part is wrong
     */
    static ArrayList<TimeSlot> parseTimeSlots(String text) {
        ArrayList<TimeSlot> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        for (String part : text.split("[,;]")) {
            String p = part.trim();
            if (p.isEmpty()) {
                continue;
            }
            String[] dayAndHours = p.split("\\s+");
            if (dayAndHours.length != 2 || !dayAndHours[1].contains("-")) {
                throw new IllegalArgumentException("Bad time slot '" + p + "' (expected e.g. MON 09:00-11:00)");
            }
            DAY day = null;
            for (DAY d : DAY.values()) {
                if (d.name().startsWith(dayAndHours[0].toUpperCase())) {
                    day = d;
                    break;
                }
            }
            if (day == null || dayAndHours[0].length() < 3) {
                throw new IllegalArgumentException("Unknown day '" + dayAndHours[0] + "' (MON..FRI)");
            }
            String[] hours = dayAndHours[1].split("-");
            try {
                result.add(new TimeSlot(day, LocalTime.parse(hours[0]), LocalTime.parse(hours[1])));
            } catch (DateTimeParseException | ArrayIndexOutOfBoundsException e) {
                throw new IllegalArgumentException("Bad hours '" + dayAndHours[1] + "' (expected e.g. 09:00-11:00)");
            }
        }
        return result;
    }
}
