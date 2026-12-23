package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class Student extends User {
    private final Transcript completedCourses;
    private final ArrayList<Enrollment> currentEnrollments;
    private String department;
    // One enrollment operation per student at a time. EnrollmentManager uses tryLock() and throws if it fails.
    // Lock order rule: this lock is always taken BEFORE any Section lock. It is never switched off.
    private final ReentrantLock operationLock = new ReentrantLock();

    public Student(String id, String name, String surname, short entryYear, String department) {
        super(id, name, surname, entryYear);
        this.department = department;
        this.completedCourses = new Transcript();
        this.currentEnrollments = new ArrayList<>();
    }

    public Transcript getCompletedCourses() { return completedCourses; }
    public ReentrantLock getOperationLock() { return operationLock; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public List<Enrollment> getCurrentEnrollments() { return Collections.unmodifiableList(currentEnrollments); }

    // These two methods must only be called by EnrollmentManager, together with the Section side.
    public void addEnrollment(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("enrollment cannot be null");
        }
        currentEnrollments.add(enrollment);
    }

    public void removeEnrollment(Enrollment enrollment) {
        currentEnrollments.remove(enrollment);
    }
}
