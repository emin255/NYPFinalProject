package model.model;

import java.time.LocalTime;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class TimeSlot {
    private final DAY day;
    private final LocalTime startHour;
    private final LocalTime endHour;

    public TimeSlot(DAY day, LocalTime startHour, LocalTime endHour) {
        if (day == null || startHour == null || endHour == null) {
            throw new IllegalArgumentException("day, startHour and endHour cannot be null");
        }
        if (!startHour.isBefore(endHour)) {
            throw new IllegalArgumentException("startHour must be before endHour");
        }
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    // Note: per the UML, overlap checking lives in TimetableConflictChecker; no overlaps() here on purpose.

    public DAY getDay() { return day; }
    public LocalTime getStartHour() { return startHour; }
    public LocalTime getEndHour() { return endHour; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot)) return false;
        TimeSlot t = (TimeSlot) o;
        return day == t.day && startHour.equals(t.startHour) && endHour.equals(t.endHour);
    }

    @Override
    public int hashCode() { return Objects.hash(day, startHour, endHour); }

    @Override
    public String toString() { return day + " " + startHour + "-" + endHour; }
}
