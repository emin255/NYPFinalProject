package model.model;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>

import model.LetterGrade;

/** Student With Grade: (student, grade) pair used when an instructor enters grades. */
public class SWG {
    private final String studentId;
    private final LetterGrade grade;

    public SWG(String studentId, LetterGrade grade) {
        if (studentId == null || studentId.isBlank() || grade == null) {
            throw new IllegalArgumentException("studentId and grade cannot be null or blank");
        }
        this.studentId = studentId;
        this.grade = grade;
    }

    public String getStudentId() { return studentId; }
    public LetterGrade getGrade() { return grade; }

    @Override
    public String toString() { return studentId + ": " + grade; }
}
