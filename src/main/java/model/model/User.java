package model.model;

import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public abstract class User {
    private final String id;
    private String name;
    private String surname;
    // TODO (decision pending): is year the entry year or the current class year? Is it meaningful for Instructor?
    // Kept in User because that is where the UML puts it.
    private short year;

    protected User(String id, String name, String surname, short year) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id cannot be null or blank");
        }
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.year = year;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public short getYear() { return year; }

    public void setName(String name) { this.name = name; }
    public void setSurname(String surname) { this.surname = surname; }
    public void setYear(short year) { this.year = year; }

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
