package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <nothing changed after review>
/** Base type for every reason an enroll/drop request can be refused. The GUI can catch this one type. */
public class EnrollmentException extends RuntimeException {
    public EnrollmentException(String message) {
        super(message);
    }
}
