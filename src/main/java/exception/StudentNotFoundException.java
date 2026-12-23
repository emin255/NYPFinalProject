package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** No student with the given id. */
public class StudentNotFoundException extends EnrollmentException {
    public StudentNotFoundException(String message) {
        super(message);
    }
}
