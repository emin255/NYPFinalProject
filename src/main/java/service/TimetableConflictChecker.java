package service;

import model.Enrollment;
import model.Section;
import model.Student;
import model.TimeSlot;

import java.util.ArrayList;

    // AI: Gemini — reviewed by <name>, <date> — <what was changed after review>
    public class TimetableConflictChecker {

        public boolean isStudentSectionOverlaps(ArrayList<Student> students, String studentId,
                                                String sectionId, ArrayList<Section> sections) {
            Student student = Lookup.findStudent(students, studentId);
            Section targetSection = Lookup.findSection(sections, sectionId);

            for (Enrollment enrollment : student.getCurrentEnrollments()) {
                Section enrolledSection = enrollment.getSection();
                for (TimeSlot existingSlot : enrolledSection.getTimeSlots()) {
                    for (TimeSlot targetSlot : targetSection.getTimeSlots()) {
                        if (existingSlot.getDay() == targetSlot.getDay()
                                && existingSlot.getStartHour().isBefore(targetSlot.getEndHour())
                                && targetSlot.getStartHour().isBefore(existingSlot.getEndHour())) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
    }

