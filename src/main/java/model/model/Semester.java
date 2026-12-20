package model.model;

import java.time.LocalDate;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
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

    // TODO (decision pending): is registration opened by dates, by an admin button, or both?
    // A method like isRegistrationOpen(...) will be added here once decided.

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
