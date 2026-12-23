package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** The student is already on the waitlist of this section. */
public class AlreadyWaitlistedException extends EnrollmentException {
    public AlreadyWaitlistedException(String message) {
        super(message);
    }
}
