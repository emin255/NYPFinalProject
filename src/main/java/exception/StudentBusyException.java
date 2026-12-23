package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** The student already has an enroll/drop operation in progress (one operation per student). */
public class StudentBusyException extends EnrollmentException {
    public StudentBusyException(String message) {
        super(message);
    }
}
