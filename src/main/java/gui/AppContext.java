package gui;

import model.Instructor;
import model.Student;
import model.UserAccount;
import persistence.DataStore;
import persistence.FileStorage;
import service.EnrollmentManager;
import service.PrerequisiteChecker;
import service.SectionManager;
import service.TimetableConflictChecker;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Shared objects every screen needs: the data, the storage and the managers, plus who is logged in.
 * Threading rule: every change to the DataStore and every save() happens on the Swing (EDT) thread,
 * so a save never sees half-changed data. Background threads (reports) may only read.
 */
public class AppContext {
    private final DataStore store;
    private final FileStorage storage;
    private final PrerequisiteChecker prerequisiteChecker = new PrerequisiteChecker();
    private final TimetableConflictChecker conflictChecker = new TimetableConflictChecker();
    private final EnrollmentManager enrollmentManager = new EnrollmentManager(prerequisiteChecker, conflictChecker);
    private final SectionManager sectionManager = new SectionManager();

    private UserAccount currentAccount;   // null when nobody is logged in

    public AppContext(DataStore store, FileStorage storage) {
        this.store = store;
        this.storage = storage;
    }

    /** Call after every successful change. Shows an error dialog instead of crashing if the disk write fails. */
    public void save(Component parent) {
        try {
            storage.save(store);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Could not save data: " + e.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public DataStore getStore() { return store; }
    public PrerequisiteChecker getPrerequisiteChecker() { return prerequisiteChecker; }
    public TimetableConflictChecker getConflictChecker() { return conflictChecker; }
    public EnrollmentManager getEnrollmentManager() { return enrollmentManager; }
    public SectionManager getSectionManager() { return sectionManager; }

    /**
     * Registration-period rule lives in the GUI (team decision): enroll / drop / waitlist buttons
     * work only while the semester's registration window contains today. No semester = closed.
     */
    public boolean isRegistrationOpen() {
        return store.getSemester() != null && store.getSemester().isRegistrationOpen(LocalDate.now());
    }

    public UserAccount getCurrentAccount() { return currentAccount; }
    public void setCurrentAccount(UserAccount account) { this.currentAccount = account; }

    /** The logged-in student, or null if the current user is not a student. */
    public Student getCurrentStudent() {
        if (currentAccount == null) {
            return null;
        }
        for (Student s : store.getStudents()) {
            if (s.getId().equals(currentAccount.getUserId())) {
                return s;
            }
        }
        return null;
    }

    /** The logged-in instructor, or null if the current user is not an instructor. */
    public Instructor getCurrentInstructor() {
        if (currentAccount == null) {
            return null;
        }
        for (Instructor i : store.getInstructors()) {
            if (i.getId().equals(currentAccount.getUserId())) {
                return i;
            }
        }
        return null;
    }
}
