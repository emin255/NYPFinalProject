package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <nothing changed after review>
/** The student is already actively enrolled in this section. */
public class AlreadyEnrolledException extends EnrollmentException {
    public AlreadyEnrolledException(String message) {
        super(message);
    }
}
