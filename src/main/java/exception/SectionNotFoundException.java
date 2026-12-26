package exception;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <nothing changed after review>
/** No section with the given id. */
public class SectionNotFoundException extends EnrollmentException {
    public SectionNotFoundException(String message) {
        super(message);
    }
}
