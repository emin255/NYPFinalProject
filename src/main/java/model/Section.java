package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Arda>, <24.12.2026> — <instructorId added instead of instructorName for better searching>
// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <setQuota gets a Lock and throws an Exception if admin sets quota lower than the student count>
public class Section {
    private final String sectionId;
    private Course course;
    private String instructorId;
    private int quota;
    // enrolledCount and students always change together; no setter, so they cannot be changed separately.
    private int enrolledCount;
    private final ArrayList<TimeSlot> timeSlots;
    private Classroom classroom;
    private final ArrayList<Student> students;
    // Per-section lock. EnrollmentManager takes it around "check quota + addStudent".
    // Lock order rule: a thread may take this lock only AFTER the student's operationLock, never before.
    private final ReentrantLock lock = new ReentrantLock();
    // FIFO waitlist of WAITLISTED enrollments. Only touched while holding the section lock.
    private final ArrayDeque<Enrollment> waitlist = new ArrayDeque<>();

    public Section(String sectionId, Course course, String instructorId, int quota,
                   ArrayList<TimeSlot> timeSlots, Classroom classroom) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("sectionId cannot be null or blank");
        }
        if (course == null) {
            throw new IllegalArgumentException("course cannot be null");
        }
        if (quota <= 0) {
            throw new IllegalArgumentException("quota must be positive");
        }
        this.sectionId = sectionId;
        this.course = course;
        this.instructorId = instructorId;
        this.quota = quota;
        this.enrolledCount = 0;
        this.timeSlots = (timeSlots == null) ? new ArrayList<>() : new ArrayList<>(timeSlots);
        this.classroom = classroom;
        this.students = new ArrayList<>();
    }

    // ---- Enrollment counter and student list: always updated together ----
    // These methods do NOT lock by themselves. The caller (EnrollmentManager) holds getLock() in synchronized mode.
    // In the simulation's unsynchronized mode they are called without the lock on purpose, to show the race.
    // Quota check is intentionally not here; per the UML decision it belongs to EnrollmentManager.

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student cannot be null");
        }
        students.add(student);
        enrolledCount++;
    }

    public boolean removeStudent(Student student) {
        boolean removed = students.remove(student);
        if (removed) {
            enrolledCount--;
        }
        return removed;
    }

    // ---- Waitlist (caller must hold getLock()) ----
    public void addToWaitlist(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("enrollment cannot be null");
        }
        waitlist.addLast(enrollment);
    }

    /** Removes and returns the first waiting enrollment, or null if the waitlist is empty. */
    public Enrollment pollWaitlist() { return waitlist.pollFirst(); }

    /** Puts an enrollment back at the head (used when a promotion could not finish). */
    public void returnToWaitlistHead(Enrollment enrollment) { waitlist.addFirst(enrollment); }

    public boolean removeFromWaitlist(Enrollment enrollment) { return waitlist.remove(enrollment); }

    /** Snapshot copy, safe to show in the GUI. */
    public List<Enrollment> getWaitlist() { return new ArrayList<>(waitlist); }

    // ---- Getters ----
    public ReentrantLock getLock() { return lock; }
    public String getSectionId() { return sectionId; }
    public Course getCourse() { return course; }
    public String getInstructorId() { return instructorId; }
    public int getQuota() { return quota; }
    public int getEnrolledCount() { return enrolledCount; }
    public Classroom getClassroom() { return classroom; }
    public List<TimeSlot> getTimeSlots() { return Collections.unmodifiableList(timeSlots); }
    public List<Student> getStudents() { return Collections.unmodifiableList(students); }

    // ---- Fields editable by admin ----
    public void setCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("course cannot be null");
        }
        this.course = course;
    }

    public void setInstructorId(String instructorId) { this.instructorId = instructorId; }
    public void setClassroom(Classroom classroom) { this.classroom = classroom; }

    public void setTimeSlots(ArrayList<TimeSlot> timeSlots) {
        this.timeSlots.clear();
        if (timeSlots != null) {
            this.timeSlots.addAll(timeSlots);
        }
    }

    /**
     * Rejects a quota lower than the current enrolledCount instead of dropping students,
     * because there is no fair rule for choosing whom to drop.
     * Takes the section lock so that no enrollment can slip in between the check and the update.
     */
    public void setQuota(int quota) {
        if (quota <= 0) {
            throw new IllegalArgumentException("quota must be positive");
        }
        lock.lock();
        try {
            if (quota < enrolledCount) {
                throw new IllegalStateException("New quota (" + quota + ") is below the current enrolled count ("
                        + enrolledCount + ") of section " + sectionId);
            }
            this.quota = quota;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Section)) return false;
        return sectionId.equals(((Section) o).sectionId);
    }

    @Override
    public int hashCode() { return Objects.hash(sectionId); }

    @Override
    public String toString() {
        return sectionId + " " + course.getCourseCode() + " (" + enrolledCount + "/" + quota + ")";
    }
}
