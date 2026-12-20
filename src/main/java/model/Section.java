package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class Section {
    private final String sectionId;
    private Course course;
    private String instructorName;
    private int quota;
    // enrolledCount ve students her zaman birlikte değişir; dışarıdan ayrı ayrı değiştirilemez (setter yok).
    private int enrolledCount;
    private final ArrayList<TimeSlot> timeSlots;
    private Classroom classroom;
    private final ArrayList<Student> students;

    public Section(String sectionId, Course course, String instructorName, int quota,
                   ArrayList<TimeSlot> timeSlots, Classroom classroom) {
        if (sectionId == null || sectionId.isBlank()) {
            throw new IllegalArgumentException("sectionId boş olamaz");
        }
        if (course == null) {
            throw new IllegalArgumentException("course boş olamaz");
        }
        if (quota <= 0) {
            throw new IllegalArgumentException("quota pozitif olmalı");
        }
        this.sectionId = sectionId;
        this.course = course;
        this.instructorName = instructorName;
        this.quota = quota;
        this.enrolledCount = 0;
        this.timeSlots = (timeSlots == null) ? new ArrayList<>() : new ArrayList<>(timeSlots);
        this.classroom = classroom;
        this.students = new ArrayList<>();
    }

    // ---- Kayıt sayacı ve öğrenci listesi: ikisi birlikte güncellenir ----
    // TODO karar bekliyor (Emin): kilit şeması. Bu metotlar şu an thread-safe DEĞİL.
    // Kota kontrolü bilerek burada yok; UML kararına göre EnrollmentManager'da yapılacak.

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student boş olamaz");
        }
        students.add(student);
        enrolledCount++;
    }

    public boolean removeStudent(Student student) {
        boolean removed = students.remove(student);
        if (removed) {
            enrolledCount--;
        }
        return removed;
    }

    // ---- Getter'lar ----
    public String getSectionId() { return sectionId; }
    public Course getCourse() { return course; }
    public String getInstructorName() { return instructorName; }
    public int getQuota() { return quota; }
    public int getEnrolledCount() { return enrolledCount; }
    public Classroom getClassroom() { return classroom; }
    public List<TimeSlot> getTimeSlots() { return Collections.unmodifiableList(timeSlots); }
    public List<Student> getStudents() { return Collections.unmodifiableList(students); }

    // ---- Admin tarafından değiştirilebilen alanlar ----
    public void setCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("course boş olamaz");
        }
        this.course = course;
    }

    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
    public void setClassroom(Classroom classroom) { this.classroom = classroom; }

    public void setTimeSlots(ArrayList<TimeSlot> timeSlots) {
        this.timeSlots.clear();
        if (timeSlots != null) {
            this.timeSlots.addAll(timeSlots);
        }
    }

    // TODO karar bekliyor: kota, kayıtlı öğrenci sayısının altına düşürülürse ne olacak?
    public void setQuota(int quota) {
        if (quota <= 0) {
            throw new IllegalArgumentException("quota pozitif olmalı");
        }
        this.quota = quota;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Section)) return false;
        return sectionId.equals(((Section) o).sectionId);
    }

    @Override
    public int hashCode() { return Objects.hash(sectionId); }

    @Override
    public String toString() {
        return sectionId + " " + course.getCourseCode() + " (" + enrolledCount + "/" + quota + ")";
    }
}
