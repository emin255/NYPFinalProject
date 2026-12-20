package model;

import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public abstract class User {
    private final String id;
    private String name;
    private String surname;
    // TODO karar bekliyor: year giriş yılı mı, kaçıncı sınıf mı? Instructor için anlamlı mı?
    // UML'de User'da durduğu için burada bırakıldı.
    private short year;

    protected User(String id, String name, String surname, short year) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id boş olamaz");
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
