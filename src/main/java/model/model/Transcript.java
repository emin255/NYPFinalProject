package model.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
public class Transcript {
    // Order matters: if a course is repeated, the later entry can be treated as the "latest grade".
    // TODO (decision pending): is "latest grade" determined by list order? (Arda / GpaCalculator)
    private final ArrayList<CWG> courses;
    private double gpa;

    public Transcript() {
        this.courses = new ArrayList<>();
    }

    public void addCourse(CWG cwg) {
        if (cwg == null) {
            throw new IllegalArgumentException("cwg cannot be null or blank");
        }
        courses.add(cwg);
    }

    public List<CWG> getCourses() { return Collections.unmodifiableList(courses); }

    public double getGpa() { return gpa; }

    // TODO (decision pending): GPA exists both here and in GpaCalculator. Which one computes it?
    // For now this method does not compute anything; it will be filled in or removed once decided.
    public void setGPA(ArrayList<CWG> cwgs) {
        throw new UnsupportedOperationException("Where GPA is computed is not decided yet");
    }
}
