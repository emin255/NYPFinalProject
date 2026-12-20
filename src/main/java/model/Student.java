package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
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

    // Bu iki metot yalnızca EnrollmentManager tarafından, Section tarafıyla birlikte çağrılmalı.
    public void addEnrollment(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("enrollment boş olamaz");
        }
        currentEnrollments.add(enrollment);
    }

    public void removeEnrollment(Enrollment enrollment) {
        currentEnrollments.remove(enrollment);
    }
}
