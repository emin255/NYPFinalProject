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

// AI: Gemini Neon, revised with Claude Opus 5.5 (claude.ai) —
// reviewed by Arda, 2026-12-25 — fixed self-conflict in assignClassroom, removed duplicate checks, removed checker lock, added createSection id generation (Claude)
public class SectionManager {
    private PrerequisiteChecker prerequisiteChecker = new PrerequisiteChecker();
    private TimetableConflictChecker timetableConflictChecker = new TimetableConflictChecker();
    private EnrollmentManager enrollmentManager = new EnrollmentManager(prerequisiteChecker,timetableConflictChecker);

    /**
     * Builds a new section without a classroom (classrooms are only given through assignClassroom).
     * The id is generated as <courseCode>-<n>: one more than the highest group number this course has now.
     * The caller adds it to the sections list and links it to its instructor:
     *   sections.add(section);  instructor.addGivenSection(section);
     */
    public Section createSection(ArrayList<Section> sections, Course course, String instructorId,
                                 int quota, ArrayList<TimeSlot> timeSlots) {
        if (sections == null) {
            throw new IllegalArgumentException("sections cannot be null");
        }
        if (course == null) {   // needed here: the id is built from the course code before the constructor runs
            throw new IllegalArgumentException("course cannot be null");
        }
        if (instructorId == null || instructorId.isBlank()) {
            throw new IllegalArgumentException("instructorId cannot be null or blank");
        }
        if (timeSlots == null || timeSlots.isEmpty()) {
            throw new IllegalArgumentException("timeSlots cannot be null or empty");
        }
        for (TimeSlot slot : timeSlots) {
            if (slot == null) {
                throw new IllegalArgumentException("timeSlots cannot contain null");
            }
        }
        String sectionId = course.getCourseCode() + "-" + nextGroupNumber(sections, course);
        return new Section(sectionId, course, instructorId, quota, timeSlots, null);
    }

    /** Highest existing group number of this course + 1. Ids not in CODE-n form are ignored. */
    private static int nextGroupNumber(ArrayList<Section> sections, Course course) {
        String prefix = course.getCourseCode() + "-";
        int max = 0;
        for (Section s : sections) {
            String id = s.getSectionId();
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException e) {
                    // not a generated id (e.g. typed by hand): skip it
                }
            }
        }
        return max + 1;
    }

    public void updateSection(ArrayList<Section> sections, String sectionId, Course course,
                              String instructorId, int quota, ArrayList<TimeSlot> timeSlots,
                              Classroom classroom, ArrayList<Student> students, ArrayList<Instructor> instructors) {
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
        int oldQuota = section.getQuota();
        Course oldCourse = section.getCourse();
        ArrayList<TimeSlot> oldSlots = new ArrayList<>(section.getTimeSlots());
        String oldInstructorId = section.getInstructorId();

// Look up both instructors first, so a wrong id fails before anything changes
        Instructor oldInstructor = Lookup.findInstructor(instructors, oldInstructorId);
        Instructor newInstructor = Lookup.findInstructor(instructors, instructorId);

        section.setQuota(quota);                  // throws if below enrolledCount; nothing changed yet
        section.setCourse(course);
        section.setTimeSlots(timeSlots);

        if (classroom == null) {
            section.setClassroom(null);
        } else if (!assignClassroom(sections, sectionId, classroom)) {
            section.setTimeSlots(oldSlots);       // undo the schedule change
            section.setCourse(oldCourse);
            section.setQuota(oldQuota);
            throw new IllegalStateException("Classroom " + classroom.getRoomId()
                    + " is already booked at one of these times");
        }

        if (!oldInstructorId.equals(instructorId)) {
            oldInstructor.removeGivenSection(section);
            newInstructor.addGivenSection(section);
            section.setInstructorId(instructorId);
        }

        if (quota > oldQuota) {
            enrollmentManager.fillFromWaitlist(sections, sectionId, students);   // last, with no locks held
        }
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

            // Compare only with the OTHER sections: a section must not conflict with its own time slots
            // (otherwise re-assigning the same classroom, e.g. inside updateSection, always failed).
            ArrayList<Section> others = new ArrayList<>(sections);
            others.remove(section);
            for (TimeSlot slot : section.getTimeSlots()) {
                if (conflictChecker.isClassroomBookingOverlaps(others, slot, classroom)) {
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