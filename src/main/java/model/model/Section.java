package model.model;

import model.Classroom;
import model.Student;
import model.TimeSlot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class Section {
    private final String sectionId;
    private Course course;
    private String instructorName;
    private int quota;
    // enrolledCount and students always change together; no setter, so they cannot be changed separately.
    private int enrolledCount;
    private final ArrayList<TimeSlot> timeSlots;
    private Classroom classroom;
    private final ArrayList<Student> students;

    public Section(String sectionId, Course course, String instructorName, int quota,
                   ArrayList<TimeSlot> timeSlots, Classroom classroom) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("sectionId cannot be null or blank");
        }
        if (course == null) {
            throw new IllegalArgumentException("course cannot be null or blank");
        }
        if (quota <= 0) {
            throw new IllegalArgumentException("quota must be positive");
        }
        this.sectionId = sectionId;
        this.course = course;
        this.instructorName = instructorName;
        this.quota = quota;
        this.enrolledCount = 0;
        this.timeSlots = (timeSlots == null) ? new ArrayList<>() : new ArrayList<>(timeSlots);
        this.classroom = classroom;
        this.students = new ArrayList<>();
    }

    // ---- Enrollment counter and student list: always updated together ----
    // TODO (decision pending, Emin): locking scheme. These methods are NOT thread-safe yet.
    // Quota check is intentionally not here; per the UML decision it belongs to EnrollmentManager.

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student cannot be null or blank");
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

    // ---- Getter'lar ----
    public String getSectionId() { return sectionId; }
    public Course getCourse() { return course; }
    public String getInstructorName() { return instructorName; }
    public int getQuota() { return quota; }
    public int getEnrolledCount() { return enrolledCount; }
    public Classroom getClassroom() { return classroom; }
    public List<TimeSlot> getTimeSlots() { return Collections.unmodifiableList(timeSlots); }
    public List<Student> getStudents() { return Collections.unmodifiableList(students); }

    // ---- Fields editable by admin ----
    public void setCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("course cannot be null or blank");
        }
        this.course = course;
    }

    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
    public void setClassroom(Classroom classroom) { this.classroom = classroom; }

    public void setTimeSlots(ArrayList<TimeSlot> timeSlots) {
        this.timeSlots.clear();
        if (timeSlots != null) {
            this.timeSlots.addAll(timeSlots);
        }
    }

    // TODO (decision pending): what happens if quota is set below the current enrolledCount?
    public void setQuota(int quota) {
        if (quota <= 0) {
            throw new IllegalArgumentException("quota must be positive");
        }
        this.quota = quota;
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
