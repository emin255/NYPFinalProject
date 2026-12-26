package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <year added,prerequisites set>
public class Course {
    private final String courseCode;
    private String title;
    private int credits;
    private final ArrayList<Course> prerequisites;
    private String department;
    private int year;

    public Course(String courseCode, String title, int credits, String department,int year) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode cannot be null or blank");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("credits must be positive");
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

    public void addPrerequisite(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Prerequisite cannot be null");
        }
        if (course.equals(this) || course.dependsOn(this)) {
            throw new IllegalArgumentException("Adding " + course.courseCode + " as a prerequisite of "
                    + courseCode + " would create a cycle");
        }
        if (!prerequisites.contains(course)) {
            prerequisites.add(course);
        }
    }

    /** Returns true if target is reachable from this course through the prerequisite chain. */
    private boolean dependsOn(Course target) {
        return dependsOn(target, new HashSet<>());
    }

    private boolean dependsOn(Course target, Set<Course> visited) {
        if (!visited.add(this)) {
            return false; // already explored on another branch
        }
        for (Course p : prerequisites) {
            if (p.equals(target) || p.dependsOn(target, visited)) {
                return true;
            }
        }
        return false;
    }

    public void removePrerequisite(Course course) {
        prerequisites.remove(course);
    }

    public String getCourseCode() { return courseCode; }
    public int getYear() { return year; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public String getDepartment() { return department; }

    /** Read-only view; use addPrerequisite / removePrerequisite to modify. */
    public List<Course> getPrerequisites() { return Collections.unmodifiableList(prerequisites); }

    public void setTitle(String title) { this.title = title; }
    public void setDepartment(String department) { this.department = department; }
    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("credits must be positive");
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
    public String toString() { return courseCode + " - " + title + " (" + credits + " credits)"; }
}
