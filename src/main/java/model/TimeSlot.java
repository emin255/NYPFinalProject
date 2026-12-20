package model;

import java.time.LocalTime;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class TimeSlot {
    private final DAY day;
    private final LocalTime startHour;
    private final LocalTime endHour;

    public TimeSlot(DAY day, LocalTime startHour, LocalTime endHour) {
        if (day == null || startHour == null || endHour == null) {
            throw new IllegalArgumentException("day, startHour, endHour boş olamaz");
        }
        if (!startHour.isBefore(endHour)) {
            throw new IllegalArgumentException("startHour, endHour'dan önce olmalı");
        }
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    // Not: çakışma kontrolü UML'e göre TimetableConflictChecker'da; burada bilerek overlaps() yok.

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
