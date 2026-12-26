package gui;

import exception.EnrollmentException;
import exception.SectionFullException;
import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Student course registration: type a course code, see its sections, pick one row, then
 * Enroll / Drop (or leave the waitlist). A full section offers to join the waitlist.
 * All buttons work only while the registration period is open (the rule lives in the GUI).
 */
public class CourseRegistrationPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final JTextField codeField = new JTextField(12);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            "Section", "Course", "Title", "Instructor", "Schedule", "Classroom", "Enrolled / Quota", "Waitlist", "My status");
    private final JTable table = new JTable(model);
    private final JButton enrollButton = new JButton("Enroll");
    private final JButton dropButton = new JButton("Drop / leave waitlist");
    private final JLabel periodLabel = new JLabel(" ");
    private List<Section> shown = new ArrayList<>();

    public CourseRegistrationPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Course registration");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        JButton search = new JButton("Search");
        search.addActionListener(e -> search());
        codeField.addActionListener(e -> search());   // Enter key

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(title);
        top.add(Box.createHorizontalStrut(20));
        top.add(new JLabel("Course code:"));
        top.add(codeField);
        top.add(search);
        top.add(Box.createHorizontalStrut(20));
        top.add(periodLabel);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        enrollButton.addActionListener(e -> enroll());
        dropButton.addActionListener(e -> drop());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(enrollButton);
        bottom.add(dropButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        boolean open = ctx.isRegistrationOpen();
        periodLabel.setText(open ? "Registration is open" : "Registration is closed");
        periodLabel.setForeground(open ? new Color(20, 120, 40) : new Color(180, 30, 30));
        enrollButton.setEnabled(open);
        dropButton.setEnabled(open);
        showSections(shown);   // statuses and counts may have changed elsewhere
    }

    /** Sections whose course code contains the typed text (case-insensitive). Empty text = all sections. */
    private void search() {
        String code = codeField.getText().trim().toUpperCase();
        List<Section> found = new ArrayList<>();
        for (Section s : ctx.getStore().getSections()) {
            if (s.getCourse().getCourseCode().toUpperCase().contains(code)) {
                found.add(s);
            }
        }
        showSections(found);
        if (found.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No sections found for '" + code + "'.");
        }
    }

    private void showSections(List<Section> sections) {
        shown = sections;
        Student me = ctx.getCurrentStudent();
        List<Object[]> rows = new ArrayList<>();
        for (Section s : sections) {
            rows.add(new Object[]{s.getSectionId(), s.getCourse().getCourseCode(), s.getCourse().getTitle(),
                    UiFormat.instructorName(s, ctx.getStore().getInstructors()), UiFormat.timeSlots(s),
                    UiFormat.classroom(s), s.getEnrolledCount() + " / " + s.getQuota(), s.getWaitlist().size(),
                    myStatus(me, s)});
        }
        model.setRows(rows);
    }

    private static String myStatus(Student me, Section s) {
        if (me == null) {
            return "";
        }
        for (Enrollment e : me.getCurrentEnrollments()) {
            if (e.getSection().equals(s)) {
                if (e.getStatus() == STATUS.WAITLISTED) {
                    return "WAITLISTED (" + (s.getWaitlist().indexOf(e) + 1) + ".)";
                }
                return e.getStatus().name();
            }
        }
        return "-";
    }

    private Section selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            JOptionPane.showMessageDialog(this, "Select a section first.");
            return null;
        }
        return shown.get(row);
    }

    private void enroll() {
        Section s = selected();
        Student me = ctx.getCurrentStudent();
        if (s == null || me == null) {
            return;
        }
        try {
            ctx.getEnrollmentManager().enrollStudent(ctx.getStore().getSections(), s.getSectionId(),
                    ctx.getStore().getStudents(), me.getId());
            ctx.save(this);
            JOptionPane.showMessageDialog(this, "Enrolled in " + s.getSectionId() + ".");
        } catch (SectionFullException full) {
            int answer = JOptionPane.showConfirmDialog(this, s.getSectionId()
                    + " is full. Join its waitlist? You will be enrolled automatically when a seat opens.",
                    "Section full", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                try {
                    ctx.getEnrollmentManager().joinWaitlist(ctx.getStore().getSections(), s.getSectionId(),
                            ctx.getStore().getStudents(), me.getId());
                    ctx.save(this);
                } catch (EnrollmentException e) {
                    error(e);
                }
            }
        } catch (EnrollmentException e) {
            error(e);
        }
        refresh();
    }

    private void drop() {
        Section s = selected();
        Student me = ctx.getCurrentStudent();
        if (s == null || me == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Drop " + s.getSectionId() + "?", "Confirm",
                JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            ctx.getEnrollmentManager().dropStudent(ctx.getStore().getSections(), s.getSectionId(),
                    ctx.getStore().getStudents(), me.getId());
            ctx.save(this);
        } catch (EnrollmentException e) {
            error(e);
        }
        refresh();
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Not possible", JOptionPane.WARNING_MESSAGE);
    }
}
