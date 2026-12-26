package gui;

import model.*;
import service.GpaCalculator;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Student: completed courses with grades, GPA and total credits; "Export" writes the same content to a .txt file.
 * Total credits = all credits taken, failed courses included (team decision); the label says so.
 */
public class TranscriptPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final GpaCalculator gpaCalculator = new GpaCalculator();
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("Course", "Title", "Credits", "Grade");
    private final JLabel summary = new JLabel(" ");

    public TranscriptPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Transcript");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        JTable table = new JTable(model);
        table.setRowHeight(24);

        JButton export = new JButton("Export to .txt");
        export.addActionListener(e -> export());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(summary, BorderLayout.WEST);
        bottom.add(export, BorderLayout.EAST);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        Student me = ctx.getCurrentStudent();
        List<Object[]> rows = new ArrayList<>();
        if (me != null) {
            for (CWG cwg : me.getCompletedCourses().getCourses()) {
                Course c = cwg.getCourse();
                rows.add(new Object[]{c.getCourseCode(), c.getTitle(), c.getCredits(), cwg.getGrade().name()});
            }
        }
        model.setRows(rows);
        summary.setText(me == null ? " " : "GPA: " + gpaText(me) + "     Total credits taken (failed included): "
                + totalCredits(me));
    }

    private String gpaText(Student s) {
        return String.format(Locale.US, "%.2f", gpaCalculator.calculateGPA(s.getCompletedCourses()));
    }

    private int totalCredits(Student s) {
        ArrayList<Course> courses = new ArrayList<>();
        for (CWG cwg : s.getCompletedCourses().getCourses()) {
            courses.add(cwg.getCourse());
        }
        return gpaCalculator.totalCredit(courses);
    }

    private void export() {
        Student me = ctx.getCurrentStudent();
        if (me == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("transcript_" + me.getId() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("TRANSCRIPT\n");
        sb.append("Student: ").append(me.getName()).append(' ').append(me.getSurname())
                .append("  (").append(me.getId()).append(")\n");
        sb.append("Department: ").append(me.getDepartment()).append('\n');
        sb.append("Generated: ").append(LocalDate.now()).append("\n\n");
        sb.append(String.format("%-10s %-40s %7s %6s%n", "Course", "Title", "Credits", "Grade"));
        for (CWG cwg : me.getCompletedCourses().getCourses()) {
            Course c = cwg.getCourse();
            sb.append(String.format("%-10s %-40s %7d %6s%n", c.getCourseCode(),
                    c.getTitle().replace('\n', ' '), c.getCredits(), cwg.getGrade().name()));
        }
        sb.append('\n').append("GPA: ").append(gpaText(me)).append('\n');
        sb.append("Total credits taken (failed included): ").append(totalCredits(me)).append('\n');
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), sb.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Saved to " + chooser.getSelectedFile());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage(),
                    "Export error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
