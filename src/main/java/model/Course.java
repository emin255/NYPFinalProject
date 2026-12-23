package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class Course {
    private final String courseCode;
    private String title;
    private int credits;
    private final ArrayList<Course> prerequisites;
    private String department;
    private int year;

    public Course(String courseCode, String title, int credits, String department,int year) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode boş olamaz");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("credits pozitif olmalı");
        }
        this.courseCode = courseCode;
        if (year < 1) {
            throw new IllegalArgumentException("year must be at least 1");
        }

        this.year = year;
        this.title = title;
        this.credits = credits;
        this.department = department;
        this.prerequisites = new ArrayList<>();
    }

    // TODO karar bekliyor: önkoşul döngüsü (A -> B, B -> A) engellenecek mi, engellenecekse kim engelleyecek?
    public void addPrerequisite(Course course) {
        if (course == null || course == this) {
            throw new IllegalArgumentException("Geçersiz önkoşul");
        }
        if (!prerequisites.contains(course)) {
            prerequisites.add(course);
        }
    }

    public void removePrerequisite(Course course) {
        prerequisites.remove(course);
    }

    public String getCourseCode() { return courseCode; }
    public int getYear() { return year; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public String getDepartment() { return department; }

    /** Salt okunur görünüm: listeyi dışarıdan değiştirmek için addPrerequisite / removePrerequisite kullanılır. */
    public List<Course> getPrerequisites() { return Collections.unmodifiableList(prerequisites); }

    public void setTitle(String title) { this.title = title; }
    public void setDepartment(String department) { this.department = department; }
    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("credits pozitif olmalı");
        }
        this.credits = credits;
    }

    public void setYear(int year) {
        if (year < 1) {
            throw new IllegalArgumentException("year must be at least 1");
        }
        this.year = year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        return courseCode.equals(((Course) o).courseCode);
    }

    @Override
    public int hashCode() { return Objects.hash(courseCode); }

    @Override
    public String toString() { return courseCode + " - " + title + " (" + credits + " kredi)"; }
}
