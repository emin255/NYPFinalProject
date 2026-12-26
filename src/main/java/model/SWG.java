package model;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <20.12.2026> — <Language changed to English>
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
