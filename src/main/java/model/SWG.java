package model;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
/** Student With Grade: hocanın not girişinde kullandığı (öğrenci, not) çifti. */
public class SWG {
    private final String studentId;
    private final LetterGrade grade;

    public SWG(String studentId, LetterGrade grade) {
        if (studentId == null || studentId.isBlank() || grade == null) {
            throw new IllegalArgumentException("studentId ve grade boş olamaz");
        }
        this.studentId = studentId;
        this.grade = grade;
    }

    public String getStudentId() { return studentId; }
    public LetterGrade getGrade() { return grade; }

    @Override
    public String toString() { return studentId + ": " + grade; }
}
