package model;

import java.time.LocalDate;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <year->entryYear getYearAt written>
public abstract class User {
    private final String id;
    private String name;
    private String surname;
    // Year the user entered the university (student) or started working there (instructor).
    private short entryYear;

    /** Month the academic year starts in (September). */
    private static final int ACADEMIC_YEAR_START_MONTH = 9;

    protected User(String id, String name, String surname, short entryYear) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id cannot be null or blank");
        }
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.entryYear = entryYear;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public short getEntryYear() { return entryYear; }

    /**
     * Which academic year the user is in on the given date: 1 = first year.
     * The academic year starts in September, so in Mar 2027 a student who entered in 2025 is still in year 2.
     * For a student this is the class year; for an instructor, the number of years at the university.
     */
    public int getYearAt(LocalDate date) {
        int academicStartYear = (date.getMonthValue() >= ACADEMIC_YEAR_START_MONTH)
                ? date.getYear() : date.getYear() - 1;
        return academicStartYear - entryYear + 1;
    }

    public void setName(String name) { this.name = name; }
    public void setSurname(String surname) { this.surname = surname; }
    public void setEntryYear(short entryYear) { this.entryYear = entryYear; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id.equals(((User) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return id + " " + name + " " + surname; }
}
