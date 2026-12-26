package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <nothing changed after review>
/** No student with the given id. */
public class StudentNotFoundException extends EnrollmentException {
    public StudentNotFoundException(String message) {
        super(message);
    }
}
