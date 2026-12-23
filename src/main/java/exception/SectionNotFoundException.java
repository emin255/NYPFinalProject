package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** No section with the given id. */
public class SectionNotFoundException extends EnrollmentException {
    public SectionNotFoundException(String message) {
        super(message);
    }
}
