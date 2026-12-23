package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** The section overlaps with one of the student's current sections. */
public class TimetableConflictException extends EnrollmentException {
    public TimetableConflictException(String message) {
        super(message);
    }
}
