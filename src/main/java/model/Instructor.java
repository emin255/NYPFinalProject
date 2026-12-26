package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Arda>, <24.12.2026> — <class synchronized with SectionManager>
public class Instructor extends User {
    private final ArrayList<Section> givenSection;

    public Instructor(String id, String name, String surname, short entryYear) {
        super(id, name, surname, entryYear);
        this.givenSection = new ArrayList<>();
    }

    public List<Section> getGivenSection() { return Collections.unmodifiableList(givenSection); }

    public void addGivenSection(Section section) {
        if (section != null && !givenSection.contains(section)) {
            givenSection.add(section);
        }
    }

    public void removeGivenSection(Section section) {
        givenSection.remove(section);
    }

    /**
     * Enters grades for one section. For every (studentId, grade):
     * the grade goes into the student's transcript and the enrollment is removed from currentEnrollments.
     * Everything is validated first, so a bad entry changes nothing (all or nothing).
     */
    public void enterGrades(ArrayList<Section> sections, String sectionId, ArrayList<SWG> swg) {
        if (sections == null || sectionId == null || swg == null) {
            throw new IllegalArgumentException("sections, sectionId and swg cannot be null");
        }
        Section section = null;
        for (Section s : sections) {
            if (s.getSectionId().equals(sectionId)) {
                section = s;
                break;
            }
        }
        if (section == null) {
            throw new IllegalArgumentException("No section with id " + sectionId);
        }
        if (!givenSection.contains(section)) {
            throw new IllegalStateException("Instructor " + getId() + " does not teach section " + sectionId);
        }

        // 1) Validate: every studentId must belong to this section.
        ArrayList<Student> targets = new ArrayList<>();
        for (SWG entry : swg) {
            Student found = null;
            for (Student st : section.getStudents()) {
                if (st.getId().equals(entry.getStudentId())) {
                    found = st;
                    break;
                }
            }
            if (found == null) {
                throw new IllegalArgumentException("Student " + entry.getStudentId() + " is not in section " + sectionId);
            }
            targets.add(found);
        }

        // 2) Apply. Each student's operationLock is held so this cannot interleave with an enroll/drop of that student.
        for (int i = 0; i < swg.size(); i++) {
            Student st = targets.get(i);
            st.getOperationLock().lock();
            try {
                st.getCompletedCourses().addCourse(new CWG(section.getCourse(), swg.get(i).getGrade()));
                for (Enrollment e : st.getCurrentEnrollments()) {
                    if (e.getSection().equals(section)) {
                        st.removeEnrollment(e);
                        break;
                    }
                }
            } finally {
                st.getOperationLock().unlock();
            }
        }
    }
}
