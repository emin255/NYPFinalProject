package gui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Student: current enrollments (ACTIVE and WAITLISTED), read-only.
 * Drop / leave waitlist is done on the Course registration screen (decision: drop lives in one place only).
 */
public class MyCoursesPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final ReadOnlyTableModel model =
            new ReadOnlyTableModel("Course", "Title", "Section", "Instructor", "Schedule", "Credits", "Status");
    private final JLabel summary = new JLabel(" ");

    public MyCoursesPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("My courses");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        JTable table = new JTable(model);
        table.setRowHeight(24);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        Student me = ctx.getCurrentStudent();
        List<Object[]> rows = new ArrayList<>();
        int activeCredits = 0;
        if (me != null) {
            for (Enrollment e : me.getCurrentEnrollments()) {
                Section s = e.getSection();
                Course c = s.getCourse();
                String status = e.getStatus().name();
                if (e.getStatus() == STATUS.WAITLISTED) {
                    int position = s.getWaitlist().indexOf(e) + 1;   // snapshot copy, read-only
                    status += " (" + position + ".)";
                } else if (e.getStatus() == STATUS.ACTIVE) {
                    activeCredits += c.getCredits();
                }
                rows.add(new Object[]{c.getCourseCode(), c.getTitle(), s.getSectionId(),
                        UiFormat.instructorName(s, ctx.getStore().getInstructors()),
                        UiFormat.timeSlots(s), c.getCredits(), status});
            }
        }
        model.setRows(rows);
        summary.setText("Active credits this term: " + activeCredits);
    }
}
