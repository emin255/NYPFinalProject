package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** The section has reached its quota. */
public class SectionFullException extends EnrollmentException {
    public SectionFullException(String message) {
        super(message);
    }
}
