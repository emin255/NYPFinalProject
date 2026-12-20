package model;

import java.time.LocalDate;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class Semester {
    private final String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate enrollStartDate;
    private LocalDate enrollEndDate;

    public Semester(String name, LocalDate startDate, LocalDate endDate,
                    LocalDate enrollStartDate, LocalDate enrollEndDate) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name can't be empty.");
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
            throw new IllegalArgumentException(fromName + " ve " + toName + " boş olamaz");
        }
        if (to.isBefore(from)) {
            throw new IllegalArgumentException(toName + ", " + fromName + "'dan önce olamaz");
        }
    }

    // TODO karar bekliyor: kayıt tarihe göre mi açılıyor, admin butonuyla mı, ikisi birden mi?
    // Karar verilince buraya isRegistrationOpen(...) gibi bir metot eklenecek.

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
