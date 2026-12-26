package gui;

import service.ReportGenerator;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Scenario 2: reports run on a background thread (SwingWorker); the GUI stays usable meanwhile.
 * Rule for a second click while a report runs (team decision): ignored - the button is disabled until it ends.
 * The data is copied on the GUI thread first; the worker only reads that copy.
 */
public class ReportsPanel extends JPanel {
    /** Simulated heavy work so the "Preparing report..." state is visible (reports on real data are instant). */
    private static final long SIMULATED_WORK_MILLIS = 4000;

    private final AppContext ctx;
    private final JButton generateButton = new JButton("Generate reports");
    private final JLabel status = new JLabel("No report yet");
    private final JProgressBar progress = new JProgressBar();
    private final ReadOnlyTableModel sectionModel =
            new ReadOnlyTableModel("Section", "Course", "Enrolled", "Quota", "Occupancy");
    private final ReadOnlyTableModel roomModel = new ReadOnlyTableModel(
            "Classroom", "Sections", "Booked hours / week", "Time utilisation", "Seat utilisation");
    private final ReadOnlyTableModel instructorModel =
            new ReadOnlyTableModel("Instructor", "Sections", "Enrolled", "Total quota", "Occupancy");

    public ReportsPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        progress.setIndeterminate(true);
        progress.setVisible(false);
        generateButton.addActionListener(e -> start());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(title);
        top.add(Box.createHorizontalStrut(20));
        top.add(generateButton);
        top.add(progress);
        top.add(status);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Section occupancy", new JScrollPane(table(sectionModel)));
        tabs.addTab("Classroom utilisation", new JScrollPane(table(roomModel)));
        tabs.addTab("Instructor occupancy", new JScrollPane(table(instructorModel)));

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private static JTable table(ReadOnlyTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(24);
        return t;
    }

    private void start() {
        generateButton.setEnabled(false);   // second click is ignored while running
        progress.setVisible(true);
        status.setText("Preparing report...");

        // Copy on the GUI thread; the worker never touches the live objects.
        ReportGenerator.Snapshot snap = ReportGenerator.snapshot(ctx.getStore().getSections(),
                ctx.getStore().getClassrooms(), ctx.getStore().getInstructors());
        ReportGenerator generator = new ReportGenerator();

        new SwingWorker<List<List<Object[]>>, Void>() {
            @Override
            protected List<List<Object[]>> doInBackground() throws Exception {
                Thread.sleep(SIMULATED_WORK_MILLIS);
                return List.of(generator.sectionOccupancy(snap), generator.classroomUtilisation(snap),
                        generator.instructorOccupancy(snap));
            }

            @Override
            protected void done() {   // runs on the GUI thread
                try {
                    List<List<Object[]>> result = get();
                    sectionModel.setRows(result.get(0));
                    roomModel.setRows(result.get(1));
                    instructorModel.setRows(result.get(2));
                    status.setText("Report ready (" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ")");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Report interrupted");
                } catch (ExecutionException e) {
                    status.setText("Report failed: " + e.getCause().getMessage());
                } finally {
                    progress.setVisible(false);
                    generateButton.setEnabled(true);
                }
            }
        }.execute();
    }
}
