package model.model;

import java.time.LocalDate;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class Enrollment {
    private final String enrollmentId;
    private final Student student;
    private final Section section;
    private final LocalDate dateOfEnrollment;
    private STATUS status;

    public Enrollment(String enrollmentId, Student student, Section section,
                      LocalDate dateOfEnrollment, STATUS status) {
        if (enrollmentId == null || enrollmentId.isBlank()) {
            throw new IllegalArgumentException("enrollmentId cannot be null or blank");
        }
        if (student == null || section == null || dateOfEnrollment == null || status == null) {
            throw new IllegalArgumentException("student, section, dateOfEnrollment and status cannot be null");
        }
        this.enrollmentId = enrollmentId;
        this.student = student;
        this.section = section;
        this.dateOfEnrollment = dateOfEnrollment;
        this.status = status;
    }

    public String getEnrollmentId() { return enrollmentId; }
    public Student getStudent() { return student; }
    public Section getSection() { return section; }
    public LocalDate getDateOfEnrollment() { return dateOfEnrollment; }
    public STATUS getStatus() { return status; }

    public void setStatus(STATUS status) {
        if (status == null) {
            throw new IllegalArgumentException("status cannot be null or blank");
        }
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment)) return false;
        return enrollmentId.equals(((Enrollment) o).enrollmentId);
    }

    @Override
    public int hashCode() { return Objects.hash(enrollmentId); }

    @Override
    public String toString() {
        return enrollmentId + ": " + student.getId() + " -> " + section.getSectionId() + " [" + status + "]";
    }
}
