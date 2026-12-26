package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <nothing changed after review>
/** The student is already on the waitlist of this section. */
public class AlreadyWaitlistedException extends EnrollmentException {
    public AlreadyWaitlistedException(String message) {
        super(message);
    }
}
