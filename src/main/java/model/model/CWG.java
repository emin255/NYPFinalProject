package model.model;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>

import model.Course;
import model.LetterGrade;

/** Course With Grade: one (course, grade) pair in a transcript. */
public class CWG {
    private final Course course;
    private final LetterGrade grade;

    public CWG(Course course, LetterGrade grade) {
        if (course == null || grade == null) {
            throw new IllegalArgumentException("course and grade cannot be null");
        }
        this.course = course;
        this.grade = grade;
    }

    public Course getCourse() { return course; }
    public LetterGrade getGrade() { return grade; }

    @Override
    public String toString() { return course.getCourseCode() + ": " + grade; }
}
