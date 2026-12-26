package service;

import exception.SectionNotFoundException;
import exception.StudentNotFoundException;
import model.Section;
import model.Student;
import exception.InstructorNotFoundException;
import model.Instructor;
import java.util.ArrayList;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by Emin, 20.12.2026 — findInstructor added (Gemini, by Arda)
/** Shared id -> object lookups for the service classes, so each class does not write its own loop. */
public final class Lookup {

    private Lookup() {
        // static helpers only
    }

    /** @throws SectionNotFoundException if there is no section with this id (or the inputs are null) */
    public static Section findSection(ArrayList<Section> sections, String sectionId) {
        if (sections != null && sectionId != null) {
            for (Section s : sections) {
                if (s.getSectionId().equals(sectionId)) {
                    return s;
                }
            }
        }
        throw new SectionNotFoundException("No section with id " + sectionId);
    }

    /** @throws StudentNotFoundException if there is no student with this id (or the inputs are null) */
    public static Student findStudent(ArrayList<Student> students, String studentId) {
        if (students != null && studentId != null) {
            for (Student s : students) {
                if (s.getId().equals(studentId)) {
                    return s;
                }
            }
        }
        throw new StudentNotFoundException("No student with id " + studentId);
    }

    // AI: Gemini Neon — reviewed by <name>, <date> — <what was changed after review>
    /** @throws InstructorNotFoundException if there is no instructor with this id (or the inputs are null) */
    public static Instructor findInstructor(ArrayList<Instructor> instructors, String instructorId) {
        if (instructors != null && instructorId != null) {
            for (Instructor i : instructors) {
                if (i.getId().equals(instructorId)) {
                    return i;
                }
            }
        }
        throw new InstructorNotFoundException("No instructor with id " + instructorId);
    }
}
