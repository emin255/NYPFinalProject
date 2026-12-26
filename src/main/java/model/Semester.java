package model;

import java.time.LocalDate;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <22.12.2026> — <Section Enrollment methods>
public class Semester {
    private final String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate enrollStartDate;
    private LocalDate enrollEndDate;

    public Semester(String name, LocalDate startDate, LocalDate endDate,
                    LocalDate enrollStartDate, LocalDate enrollEndDate) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be null or blank");
        }
        checkOrder(startDate, endDate, "startDate", "endDate");
        checkOrder(enrollStartDate, enrollEndDate, "enrollStartDate", "enrollEndDate");
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.enrollStartDate = enrollStartDate;
        this.enrollEndDate = enrollEndDate;
    }

    private static void checkOrder(LocalDate from, LocalDate to, String fromName, String toName) {
        if (from == null || to == null) {
            throw new IllegalArgumentException(fromName + " and " + toName + " cannot be null");
        }
        if (to.isBefore(from)) {
            throw new IllegalArgumentException(toName + " cannot be before " + fromName);
        }
    }

    /** Registration is open on the given date if it falls within [enrollStartDate, enrollEndDate]. */
    public boolean isRegistrationOpen(LocalDate date) {
        return !date.isBefore(enrollStartDate) && !date.isAfter(enrollEndDate);
    }

    /** Admin "open registration" button: opens from today until the given end date. */
    public void openRegistration(LocalDate today, LocalDate until) {
        if (until == null || until.isBefore(today)) {
            throw new IllegalArgumentException("Registration end date cannot be before today");
        }
        this.enrollStartDate = today;
        this.enrollEndDate = until;
    }

    /** Admin "close registration" button: registration ends yesterday, so it is closed from today on. */
    public void closeRegistration(LocalDate today) {
        LocalDate yesterday = today.minusDays(1);
        this.enrollEndDate = yesterday;
        if (enrollStartDate.isAfter(yesterday)) {
            this.enrollStartDate = yesterday;
        }
    }

    public String getName() { return name; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public LocalDate getEnrollStartDate() { return enrollStartDate; }
    public LocalDate getEnrollEndDate() { return enrollEndDate; }

    public void setDates(LocalDate startDate, LocalDate endDate) {
        checkOrder(startDate, endDate, "startDate", "endDate");
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void setEnrollDates(LocalDate enrollStartDate, LocalDate enrollEndDate) {
        checkOrder(enrollStartDate, enrollEndDate, "enrollStartDate", "enrollEndDate");
        this.enrollStartDate = enrollStartDate;
        this.enrollEndDate = enrollEndDate;
    }

    @Override
    public String toString() { return name; }
}
