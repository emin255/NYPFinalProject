package service;

import model.Classroom;
import model.Course;
import model.Enrollment;
import model.Instructor;
import model.STATUS;
import model.Section;
import model.Student;
import model.TimeSlot;

import java.util.ArrayList;

// AI: Gemini — reviewed by <name>, <date> — <what was changed after review>
public class SectionManager {

    public Section createSection(String sectionId, Course course, String instructorId,
                                 int quota, ArrayList<TimeSlot> timeSlots, Classroom classroom) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("sectionId cannot be null or blank");
        }
        if (course == null) {
            throw new IllegalArgumentException("course cannot be null");
        }
        if (instructorId == null || instructorId.isBlank()) {
            throw new IllegalArgumentException("instructorId cannot be null or blank");
        }
        if (quota <= 0) {
            throw new IllegalArgumentException("quota must be positive");
        }
        if (timeSlots == null || timeSlots.isEmpty()) {
            throw new IllegalArgumentException("timeSlots cannot be null or empty");
        }
        for (TimeSlot slot : timeSlots) {
            if (slot == null) {
                throw new IllegalArgumentException("timeSlots cannot contain null");
            }
        }
        if (classroom != null && quota > classroom.getCapacity()) {
            throw new IllegalArgumentException("quota (" + quota
                    + ") cannot exceed classroom capacity (" + classroom.getCapacity() + ")");
        }

        return new Section(sectionId, course, instructorId, quota, timeSlots, classroom);
    }

    public void updateSection(ArrayList<Section> sections, String sectionId, Course course,
                              String instructorId, int quota, ArrayList<TimeSlot> timeSlots,
                              Classroom classroom) {
        Section section = Lookup.findSection(sections, sectionId);

        if (course == null) {
            throw new IllegalArgumentException("course cannot be null");
        }
        if (instructorId == null || instructorId.isBlank()) {
            throw new IllegalArgumentException("instructorId cannot be null or blank");
        }
        if (quota <= 0) {
            throw new IllegalArgumentException("quota must be positive");
        }
        if (timeSlots == null || timeSlots.isEmpty()) {
            throw new IllegalArgumentException("timeSlots cannot be null or empty");
        }
        for (TimeSlot slot : timeSlots) {
            if (slot == null) {
                throw new IllegalArgumentException("timeSlots cannot contain null");
            }
        }
        if (classroom != null && quota > classroom.getCapacity()) {
            throw new IllegalArgumentException("quota (" + quota
                    + ") cannot exceed classroom capacity (" + classroom.getCapacity() + ")");
        }

        section.setQuota(quota);
        section.setCourse(course);
        section.setInstructorId(instructorId);
        section.setTimeSlots(timeSlots);
        section.setClassroom(classroom);
    }

    public void deleteSection(ArrayList<Section> sections, String sectionId,
                              ArrayList<Instructor> instructors) {
        Section section = Lookup.findSection(sections, sectionId);
        Instructor instructor = Lookup.findInstructor(instructors, section.getInstructorId());

        ArrayList<Student> activeStudents;
        ArrayList<Enrollment> waitlistedEnrollments = new ArrayList<>();

        section.getLock().lock();
        try {
            activeStudents = new ArrayList<>(section.getStudents());
            for (Student student : activeStudents) {
                section.removeStudent(student);
            }
            Enrollment waitlisted;
            while ((waitlisted = section.pollWaitlist()) != null) {
                waitlistedEnrollments.add(waitlisted);
            }
            sections.remove(section);
        } finally {
            section.getLock().unlock();
        }

        for (Student student : activeStudents) {
            student.getOperationLock().lock();
            try {
                for (Enrollment enrollment : new ArrayList<>(student.getCurrentEnrollments())) {
                    if (enrollment.getSection().equals(section)) {
                        enrollment.setStatus(STATUS.DROPPED);
                        student.removeEnrollment(enrollment);
                    }
                }
            } finally {
                student.getOperationLock().unlock();
            }
        }

        for (Enrollment waitlistedEnrollment : waitlistedEnrollments) {
            Student student = waitlistedEnrollment.getStudent();
            student.getOperationLock().lock();
            try {
                waitlistedEnrollment.setStatus(STATUS.DROPPED);
                student.removeEnrollment(waitlistedEnrollment);
            } finally {
                student.getOperationLock().unlock();
            }
        }

        instructor.removeGivenSection(section);
    }

    public boolean assignClassroom(ArrayList<Section> sections, String sectionId, Classroom classroom) {
        Section section = Lookup.findSection(sections, sectionId);
        if (classroom == null) {
            throw new IllegalArgumentException("classroom cannot be null");
        }

        TimetableConflictChecker conflictChecker = new TimetableConflictChecker();

        section.getLock().lock();
        try {
            if (section.getQuota() > classroom.getCapacity()) {
                throw new IllegalArgumentException("quota (" + section.getQuota()
                        + ") cannot exceed classroom capacity (" + classroom.getCapacity() + ")");
            }

            for (TimeSlot slot : section.getTimeSlots()) {
                if (conflictChecker.isClassroomBookingOverlaps(sections, slot, classroom)) {
                    return false;
                }
            }

            section.setClassroom(classroom);
            return true;
        } finally {
            section.getLock().unlock();
        }
    }
}