package model.model;

import model.Enrollment;
import model.Transcript;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class Student extends User {
    private final Transcript completedCourses;
    private final ArrayList<Enrollment> currentEnrollments;
    private String department;

    public Student(String id, String name, String surname, short year, String department) {
        super(id, name, surname, year);
        this.department = department;
        this.completedCourses = new Transcript();
        this.currentEnrollments = new ArrayList<>();
    }

    public Transcript getCompletedCourses() { return completedCourses; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public List<Enrollment> getCurrentEnrollments() { return Collections.unmodifiableList(currentEnrollments); }

    // These two methods must only be called by EnrollmentManager, together with the Section side.
    public void addEnrollment(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("enrollment cannot be null or blank");
        }
        currentEnrollments.add(enrollment);
    }

    public void removeEnrollment(Enrollment enrollment) {
        currentEnrollments.remove(enrollment);
    }
}
