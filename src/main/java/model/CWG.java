package model;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
/** Course With Grade: transkriptteki bir (ders, not) çifti. */
public class CWG {
    private final Course course;
    private final LetterGrade grade;

    public CWG(Course course, LetterGrade grade) {
        if (course == null || grade == null) {
            throw new IllegalArgumentException("course ve grade boş olamaz");
        }
        this.course = course;
        this.grade = grade;
    }

    public Course getCourse() { return course; }
    public LetterGrade getGrade() { return grade; }

    @Override
    public String toString() { return course.getCourseCode() + ": " + grade; }
}
