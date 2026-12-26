package service;

import exception.*;
import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <synchronized-and-delay overload, FIFO waitlist, credit limit, pruning>
// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <23.12.2026> — <students added into checker signature>
/**
 * Enrolls and drops students. Locking scheme (designed by Emin):
 *   1. Student.operationLock  - tryLock(); if it fails, StudentBusyException. Always on.
 *   2. Section.getLock()      - taken only AFTER the student lock (fixed order => no deadlock).
 *                               Guards "check quota + addStudent". Can be switched off by the simulation only.
 * Prerequisite and timetable checks run under the student lock: they read only the student's own data.
 *
 * Waitlist (FIFO): a full section throws SectionFullException; the GUI may then call joinWaitlist().
 * When a seat opens, fillFromWaitlist() promotes waiting students. It runs only after every lock of the
 * freeing operation is released, so it can take locks in the normal order (student -> section) => no deadlock.
 * TimetableConflictChecker must count only ACTIVE enrollments (WAITLISTED ones are in currentEnrollments too).
 */
public class EnrollmentManager {

    private final PrerequisiteChecker prerequisiteChecker;
    private final TimetableConflictChecker conflictChecker;

    public EnrollmentManager(PrerequisiteChecker prerequisiteChecker, TimetableConflictChecker conflictChecker) {
        this.prerequisiteChecker = prerequisiteChecker;
        this.conflictChecker = conflictChecker;
    }

    /** Normal entry point (GUI): always synchronized, no artificial delay. */
    public void enrollStudent(ArrayList<Section> sections, String sectionId,
                              ArrayList<Student> students, String studentId) {
        enrollStudent(sections, sectionId, students, studentId, true, 0);
    }

    /**
     * Simulation entry point (Scenario 1).
     * @param synchronizedMode false = section lock is NOT taken, to show over-enrollment / lost updates.
     * @param delayMillis      optional pause between the quota check and addStudent. It only widens the race
     *                         window so the failure shows up reliably on video; 0 = no pause.
     */
    public void enrollStudent(ArrayList<Section> sections, String sectionId,
                              ArrayList<Student> students, String studentId,
                              boolean synchronizedMode, long delayMillis) {
        Section section = Lookup.findSection(sections, sectionId);
        Student student = Lookup.findStudent(students, studentId);

        ReentrantLock studentLock = student.getOperationLock();
        if (!studentLock.tryLock()) {
            throw new StudentBusyException("Student " + studentId + " already has an operation in progress");
        }
        try {
            rejectIfAlreadyInSection(student, section);
            if (!prerequisiteChecker.isStudentCompatibleforSection(studentId, students, sections, sectionId)) {
                throw new PrerequisiteNotMetException("Student " + studentId + " cannot take " + sectionId);
            }
            if (conflictChecker.isStudentSectionOverlaps(students, studentId, sectionId, sections)) {
                throw new TimetableConflictException(sectionId + " overlaps with a current section of " + studentId);
            }

            ReentrantLock sectionLock = section.getLock();
            if (synchronizedMode) {
                sectionLock.lock();
            }
            try {
                if (section.getEnrolledCount() >= section.getQuota()) {
                    throw new SectionFullException("Section " + sectionId + " is full ("
                            + section.getEnrolledCount() + "/" + section.getQuota() + ")");
                }
                pause(delayMillis);
                section.addStudent(student);
            } finally {
                if (synchronizedMode) {
                    sectionLock.unlock();
                }
            }

            Enrollment enrollment = new Enrollment("E-" + UUID.randomUUID(), student, section,
                    LocalDate.now(), STATUS.ACTIVE);
            student.addEnrollment(enrollment);
            pruneWaitlistedEnrollments(student, students, sections);
        } finally {
            studentLock.unlock();
        }
    }

    /**
     * Drop is always synchronized: the simulation only demonstrates enroll.
     * Works for both ACTIVE enrollments and WAITLISTED ones (= leaving the waitlist).
     * If a seat was freed, the waitlist is processed AFTER all locks are released.
     */
    public void dropStudent(ArrayList<Section> sections, String sectionId,
                            ArrayList<Student> students, String studentId) {
        Section section = Lookup.findSection(sections, sectionId);
        Student student = Lookup.findStudent(students, studentId);
        boolean seatFreed = false;

        ReentrantLock studentLock = student.getOperationLock();
        if (!studentLock.tryLock()) {
            throw new StudentBusyException("Student " + studentId + " already has an operation in progress");
        }
        try {
            Enrollment enrollment = findEnrollment(student, section);
            if (enrollment == null) {
                throw new NotEnrolledException("Student " + studentId + " is not enrolled in " + sectionId);
            }
            section.getLock().lock();
            try {
                if (enrollment.getStatus() == STATUS.ACTIVE) {
                    section.removeStudent(student);
                    seatFreed = true;
                } else {
                    section.removeFromWaitlist(enrollment);
                }
            } finally {
                section.getLock().unlock();
            }
            enrollment.setStatus(STATUS.DROPPED);
            student.removeEnrollment(enrollment);
        } finally {
            studentLock.unlock();
        }

        if (seatFreed) {
            fillFromWaitlist(sections, sectionId, students);
        }
    }

    /**
     * Puts the student on the section's waitlist. Only allowed when the section is full;
     * prerequisite and timetable rules are checked now and again at promotion time.
     */
    public void joinWaitlist(ArrayList<Section> sections, String sectionId,
                             ArrayList<Student> students, String studentId) {
        Section section = Lookup.findSection(sections, sectionId);
        Student student = Lookup.findStudent(students, studentId);

        ReentrantLock studentLock = student.getOperationLock();
        if (!studentLock.tryLock()) {
            throw new StudentBusyException("Student " + studentId + " already has an operation in progress");
        }
        try {
            rejectIfAlreadyInSection(student, section);
            if (!prerequisiteChecker.isStudentCompatibleforSection(studentId, students, sections, sectionId)) {
                throw new PrerequisiteNotMetException("Student " + studentId + " cannot take " + sectionId);
            }
            if (conflictChecker.isStudentSectionOverlaps(students, studentId, sectionId, sections)) {
                throw new TimetableConflictException(sectionId + " overlaps with a current section of " + studentId);
            }
            Enrollment enrollment = new Enrollment("E-" + UUID.randomUUID(), student, section,
                    LocalDate.now(), STATUS.WAITLISTED);
            section.getLock().lock();
            try {
                if (section.getEnrolledCount() < section.getQuota()) {
                    throw new EnrollmentException("Section " + sectionId + " has free seats; enroll directly");
                }
                section.addToWaitlist(enrollment);
            } finally {
                section.getLock().unlock();
            }
            student.addEnrollment(enrollment);
        } finally {
            studentLock.unlock();
        }
    }

    /**
     * Promotes waiting students (FIFO) while the section has free seats.
     * Call it after a drop (done automatically) or after an admin raises the quota.
     * Must be called while holding NO locks. Rules (decided by Emin):
     *  - a student who now fails the prerequisite/timetable check is removed and the next one is tried;
     *  - if the next student is busy with another operation, we wait for it (lock(), not tryLock()).
     */
    public void fillFromWaitlist(ArrayList<Section> sections, String sectionId, ArrayList<Student> students) {
        Section section = Lookup.findSection(sections, sectionId);
        while (true) {
            Enrollment candidate;
            section.getLock().lock();
            try {
                if (section.getEnrolledCount() >= section.getQuota()) {
                    return;
                }
                candidate = section.pollWaitlist();
            } finally {
                section.getLock().unlock();
            }
            if (candidate == null) {
                return;
            }

            Student student = candidate.getStudent();
            student.getOperationLock().lock(); // wait if busy; we hold no other lock here
            try {
                if (candidate.getStatus() != STATUS.WAITLISTED) {
                    continue; // left the waitlist in the meantime
                }
                boolean eligible = prerequisiteChecker.isStudentCompatibleforSection(
                        student.getId(), students, sections, sectionId)
                        && !conflictChecker.isStudentSectionOverlaps(students, student.getId(), sectionId, sections);
                if (!eligible) {
                    candidate.setStatus(STATUS.DROPPED);
                    student.removeEnrollment(candidate);
                    continue;
                }
                section.getLock().lock();
                try {
                    if (section.getEnrolledCount() >= section.getQuota()) {
                        section.returnToWaitlistHead(candidate); // seat taken meanwhile; keep his place
                        return;
                    }
                    section.addStudent(student);
                    candidate.setStatus(STATUS.ACTIVE);
                } finally {
                    section.getLock().unlock();
                }
            } finally {
                student.getOperationLock().unlock();
            }
        }
    }

    // ---------- helpers ----------

    /**
     * After a successful enroll the student's other waitlist entries may have become impossible
     * (credit limit now exceeded, or a timetable conflict with the new section). Remove those now,
     * so waitlists do not fill up with students who can never be promoted.
     * Caller holds the student's operationLock; section locks are taken one at a time after it (order kept).
     */
    private void pruneWaitlistedEnrollments(Student student, ArrayList<Student> students,
                                            ArrayList<Section> sections) {
        for (Enrollment e : new ArrayList<>(student.getCurrentEnrollments())) {
            if (e.getStatus() != STATUS.WAITLISTED) {
                continue;
            }
            String waitSectionId = e.getSection().getSectionId();
            boolean stillPossible = prerequisiteChecker.isStudentCompatibleforSection(
                    student.getId(), students, sections, waitSectionId)
                    && !conflictChecker.isStudentSectionOverlaps(students, student.getId(), waitSectionId, sections);
            if (stillPossible) {
                continue;
            }
            Section waitSection = e.getSection();
            waitSection.getLock().lock();
            try {
                waitSection.removeFromWaitlist(e);
            } finally {
                waitSection.getLock().unlock();
            }
            e.setStatus(STATUS.DROPPED);
            student.removeEnrollment(e);
        }
    }

    /** ACTIVE or WAITLISTED enrollment of the student in this section, or null. */
    private static Enrollment findEnrollment(Student student, Section section) {
        for (Enrollment e : student.getCurrentEnrollments()) {
            if (e.getSection().equals(section)
                    && (e.getStatus() == STATUS.ACTIVE || e.getStatus() == STATUS.WAITLISTED)) {
                return e;
            }
        }
        return null;
    }

    private static void rejectIfAlreadyInSection(Student student, Section section) {
        Enrollment existing = findEnrollment(student, section);
        if (existing == null) {
            return;
        }
        if (existing.getStatus() == STATUS.ACTIVE) {
            throw new AlreadyEnrolledException("Student " + student.getId()
                    + " is already enrolled in " + section.getSectionId());
        }
        throw new AlreadyWaitlistedException("Student " + student.getId()
                + " is already on the waitlist of " + section.getSectionId());
    }

    private static void pause(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // keep the interrupt flag for the caller
        }
    }
}