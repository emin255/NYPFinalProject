package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** PrerequisiteChecker rejected the student for this section. */
public class PrerequisiteNotMetException extends EnrollmentException {
    public PrerequisiteNotMetException(String message) {
        super(message);
    }
}
