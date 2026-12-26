package gui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Instructor: the sections they teach (top). Selecting one lists its students below:
 * ACTIVE students sorted by number, then the waitlist in FIFO order.
 */
public class MySectionsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final ReadOnlyTableModel sectionModel = new ReadOnlyTableModel(
            "Section", "Course", "Title", "Schedule", "Classroom", "Enrolled / Quota", "Waitlist");
    private final ReadOnlyTableModel studentModel = new ReadOnlyTableModel("Student no", "Name", "Status");
    private final JTable sectionTable = new JTable(sectionModel);
    private final JLabel studentsTitle = new JLabel("Select a section to see its students");
    private List<Section> shown = new ArrayList<>();

    public MySectionsPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("My sections");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        sectionTable.setRowHeight(24);
        sectionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sectionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showStudents();
            }
        });
        JTable studentTable = new JTable(studentModel);
        studentTable.setRowHeight(22);

        JPanel lower = new JPanel(new BorderLayout(4, 4));
        lower.add(studentsTitle, BorderLayout.NORTH);
        lower.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(sectionTable), lower);
        split.setResizeWeight(0.45);

        add(title, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Instructor me = ctx.getCurrentInstructor();
        shown = (me == null) ? new ArrayList<>() : new ArrayList<>(me.getGivenSection());
        List<Object[]> rows = new ArrayList<>();
        for (Section s : shown) {
            rows.add(new Object[]{s.getSectionId(), s.getCourse().getCourseCode(), s.getCourse().getTitle(),
                    UiFormat.timeSlots(s), UiFormat.classroom(s),
                    s.getEnrolledCount() + " / " + s.getQuota(), s.getWaitlist().size()});
        }
        sectionModel.setRows(rows);
        studentModel.setRows(new ArrayList<>());
        studentsTitle.setText("Select a section to see its students");
    }

    private void showStudents() {
        int row = sectionTable.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return;
        }
        Section s = shown.get(row);
        List<Object[]> rows = new ArrayList<>();

        List<Student> active = new ArrayList<>();
        for (Student st : s.getStudents()) {
            if (hasActiveEnrollment(st, s)) {
                active.add(st);   // graded students stay in the list but are no longer ACTIVE
            }
        }
        active.sort(Comparator.comparing(Student::getId));
        for (Student st : active) {
            rows.add(new Object[]{st.getId(), st.getName() + " " + st.getSurname(), "ACTIVE"});
        }
        int position = 1;
        for (Enrollment e : s.getWaitlist()) {
            Student st = e.getStudent();
            rows.add(new Object[]{st.getId(), st.getName() + " " + st.getSurname(), "WAITLISTED (" + position++ + ".)"});
        }
        studentModel.setRows(rows);
        studentsTitle.setText("Students of " + s.getSectionId() + ": " + active.size() + " active, "
                + s.getWaitlist().size() + " waiting");
    }

    private static boolean hasActiveEnrollment(Student st, Section s) {
        for (Enrollment e : st.getCurrentEnrollments()) {
            if (e.getSection().equals(s) && e.getStatus() == STATUS.ACTIVE) {
                return true;
            }
        }
        return false;
    }
}
