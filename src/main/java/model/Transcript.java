package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <20.12.2026> — <student includes transcript>
// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <a retaken course's grade overwrites the old grade; transcript does not contain GPA, it is calculated on demand by GpaCalculator>
public class Transcript {
    // Holds at most one entry per course. Previous grades of a repeated course are not kept.
    // GPA is not stored here; it is computed on demand by GpaCalculator.
    private final ArrayList<CWG> courses;

    public Transcript() {
        this.courses = new ArrayList<>();
    }

    /** Adds the grade, or replaces the old grade if this course is already in the transcript (repeated course). */
    public void addCourse(CWG cwg) {
        if (cwg == null) {
            throw new IllegalArgumentException("cwg cannot be null");
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourse().equals(cwg.getCourse())) {
                courses.set(i, cwg);
                return;
            }
        }
        courses.add(cwg);
    }

    public List<CWG> getCourses() { return Collections.unmodifiableList(courses); }
}
