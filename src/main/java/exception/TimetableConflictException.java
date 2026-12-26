package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <nothing changed after review>
/** The section overlaps with one of the student's current sections. */
public class TimetableConflictException extends EnrollmentException {
    public TimetableConflictException(String message) {
        super(message);
    }
}
