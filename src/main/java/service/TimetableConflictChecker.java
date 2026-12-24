package service;

import model.Classroom;
import model.Enrollment;
import model.STATUS;
import model.Section;
import model.Student;
import model.TimeSlot;

import java.util.ArrayList;

// AI: Gemini Neon — reviewed by <name>, <date> — <what was changed after review>
public class TimetableConflictChecker {

    public boolean isStudentSectionOverlaps(ArrayList<Student> students, String studentId,
                                            String sectionId, ArrayList<Section> sections) {
        Student student = Lookup.findStudent(students, studentId);
        Section targetSection = Lookup.findSection(sections, sectionId);

        student.getOperationLock().lock();
        try {
            for (Enrollment enrollment : student.getCurrentEnrollments()) {
                if (enrollment.getStatus() != STATUS.ACTIVE) {
                    continue;
                }
                Section enrolledSection = enrollment.getSection();
                for (TimeSlot existingSlot : enrolledSection.getTimeSlots()) {
                    for (TimeSlot targetSlot : targetSection.getTimeSlots()) {
                        if (existingSlot.getDay() == targetSlot.getDay()
                                && existingSlot.getStartHour().isBefore(targetSlot.getEndHour())
                                && targetSlot.getStartHour().isBefore(existingSlot.getEndHour())) {
                            return true;
                        }
                    }
                }
            }
            return false;
        } finally {
            student.getOperationLock().unlock();
        }
    }

    public boolean isClassroomBookingOverlaps(ArrayList<Section> sections, TimeSlot timeSlot, Classroom classroom) {
        if (sections == null || timeSlot == null || classroom == null) {
            return false;
        }

        for (Section section : sections) {
            if (section == null || section.getClassroom() == null) {
                continue;
            }
            if (!section.getClassroom().equals(classroom)) {
                continue;
            }
            for (TimeSlot existingSlot : section.getTimeSlots()) {
                if (existingSlot.getDay() == timeSlot.getDay()
                        && existingSlot.getStartHour().isBefore(timeSlot.getEndHour())
                        && timeSlot.getStartHour().isBefore(existingSlot.getEndHour())) {
                    return true;
                }
            }
        }
        return false;
    }
}