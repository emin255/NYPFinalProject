package gui;

import exception.SectionFullException;
import model.Course;
import model.Section;
import model.Student;
import service.EnrollmentManager;
import service.PrerequisiteChecker;
import service.TimetableConflictChecker;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by Emin, 24.12.2026 — default quotas 20–60, quota and student-count spinners added
/**
 * Scenario 1: N students (default 200), each in its own thread, try to enroll at the same moment into one of
 * the sections (chosen at random). Uses its OWN temporary data in memory: nothing here touches the real
 * DataStore or the data/ files (decision: simulation data is never saved).
 *
 * "Synchronized" off  -> EnrollmentManager skips the section lock, so over-enrollment can happen.
 * "Delay" on          -> a 2 ms pause between the quota check and addStudent widens the race window,
 *                        so the failure shows up reliably on video. Without it the race is rare.
 */
public class SimulationPanel extends JPanel {

    private static final int SECTION_COUNT = 5;
    // Defaults: total quota (200) equals the student count, but random choice overfills the small sections,
    // so "section full" really happens. If total quota is far above the student count, no section ever
    // fills up and the unsynchronized run shows nothing (found with 50/60/70/80/90).
    private static final int[] DEFAULT_QUOTAS = {20, 30, 40, 50, 60};
    private static final int DEFAULT_STUDENTS = 200;
    private static final long DELAY_MILLIS = 2;

    private final JSpinner[] quotaSpinners = new JSpinner[SECTION_COUNT];
    private final JSpinner studentSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_STUDENTS, 1, 5000, 10));

    private final JCheckBox syncBox = new JCheckBox("Synchronized", true);
    private final JCheckBox delayBox = new JCheckBox("Widen race window (" + DELAY_MILLIS + " ms delay)", false);
    private final JButton runButton = new JButton("Run simulation");
    private final BarsPanel bars = new BarsPanel();
    private final JLabel countsLabel = new JLabel(" ");
    private final JLabel resultLabel = new JLabel(" ");
    private final JLabel exceptionsLabel = new JLabel(" ");

    private volatile List<Section> sections = new ArrayList<>();
    private final AtomicInteger enrolled = new AtomicInteger();
    private final AtomicInteger rejectedFull = new AtomicInteger();
    private final Map<String, AtomicInteger> unexpected = new ConcurrentHashMap<>();
    private javax.swing.Timer liveRefresh;

    public SimulationPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel title = new JLabel("Scenario 1 - simultaneous enrollment");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        controls.add(title);
        controls.add(Box.createHorizontalStrut(20));
        controls.add(syncBox);
        controls.add(delayBox);
        controls.add(runButton);
        runButton.addActionListener(e -> startRun());

        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT));
        settings.add(new JLabel("Students (threads):"));
        narrow(studentSpinner, 5);
        settings.add(studentSpinner);
        settings.add(Box.createHorizontalStrut(15));
        settings.add(new JLabel("Quotas:"));
        for (int i = 0; i < SECTION_COUNT; i++) {
            quotaSpinners[i] = new JSpinner(new SpinnerNumberModel(DEFAULT_QUOTAS[i], 1, 1000, 5));
            quotaSpinners[i].addChangeListener(e -> showEmptySections());
            narrow(quotaSpinners[i], 4);
            settings.add(new JLabel("SEC-" + (i + 1)));
            settings.add(quotaSpinners[i]);
        }

        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        controls.setAlignmentX(LEFT_ALIGNMENT);
        settings.setAlignmentX(LEFT_ALIGNMENT);
        north.add(controls);
        north.add(settings);

        JPanel bottom = new JPanel(new GridLayout(0, 1, 0, 4));
        bottom.add(countsLabel);
        bottom.add(resultLabel);
        bottom.add(exceptionsLabel);

        add(north, BorderLayout.NORTH);
        add(bars, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        showEmptySections();   // empty bars before the first run
    }

    private static void narrow(JSpinner spinner, int columns) {
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(columns);
    }

    private void showEmptySections() {
        if (!runButton.isEnabled()) {
            return;   // never replace the sections of a running simulation
        }
        sections = buildSections();
        enrolled.set(0);
        rejectedFull.set(0);
        unexpected.clear();
        resultLabel.setText(" ");
        updateLabels(false);
        bars.repaint();
    }

    /** Fresh, empty sections for one run, with the quotas from the spinners. One course, no time slots. */
    private List<Section> buildSections() {
        Course course = new Course("SIM101", "Simulation course", 3, "SIM", 1);
        List<Section> list = new ArrayList<>();
        for (int i = 0; i < SECTION_COUNT; i++) {
            int quota = (Integer) quotaSpinners[i].getValue();
            list.add(new Section("SEC-" + (i + 1), course, "Simulation", quota, new ArrayList<>(), null));
        }
        return list;
    }

    private void setControlsEnabled(boolean enabled) {
        runButton.setEnabled(enabled);
        syncBox.setEnabled(enabled);
        delayBox.setEnabled(enabled);
        studentSpinner.setEnabled(enabled);
        for (JSpinner sp : quotaSpinners) {
            sp.setEnabled(enabled);
        }
    }

    private void startRun() {
        ArrayList<Section> secs = new ArrayList<>(buildSections());   // read spinners before disabling
        int studentCount = (Integer) studentSpinner.getValue();
        setControlsEnabled(false);

        boolean sync = syncBox.isSelected();
        long delay = delayBox.isSelected() ? DELAY_MILLIS : 0;

        sections = secs;
        enrolled.set(0);
        rejectedFull.set(0);
        unexpected.clear();
        resultLabel.setText("Running...");
        exceptionsLabel.setText(" ");

        // Students are first-year (entered this academic year), so the year rule never blocks them.
        LocalDate today = LocalDate.now();
        short entryYear = (short) (today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1);
        ArrayList<Student> students = new ArrayList<>();
        for (int i = 1; i <= studentCount; i++) {
            students.add(new Student("SIM-" + i, "Student", String.valueOf(i), entryYear, "SIM"));
        }
        EnrollmentManager manager = new EnrollmentManager(new PrerequisiteChecker(), new TimetableConflictChecker());

        liveRefresh = new javax.swing.Timer(40, e -> {
            bars.repaint();
            updateLabels(false);
        });
        liveRefresh.start();

        Thread coordinator = new Thread(() -> {
            CountDownLatch startGate = new CountDownLatch(1);   // all threads start enrolling at the same moment
            List<Thread> threads = new ArrayList<>();
            Random random = new Random();
            for (Student st : students) {
                String sectionId = secs.get(random.nextInt(secs.size())).getSectionId();
                Thread t = new Thread(() -> {
                    try {
                        startGate.await();
                        manager.enrollStudent(secs, sectionId, students, st.getId(), sync, delay);
                        enrolled.incrementAndGet();
                    } catch (SectionFullException e) {
                        rejectedFull.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (RuntimeException e) {
                        // Anything else is unexpected; in unsynchronized mode this is typically the
                        // ArrayList inside Section being corrupted by concurrent add() calls.
                        unexpected.computeIfAbsent(e.getClass().getSimpleName(), k -> new AtomicInteger())
                                .incrementAndGet();
                    }
                }, "student-" + st.getId());
                threads.add(t);
                t.start();
            }
            startGate.countDown();
            for (Thread t : threads) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            SwingUtilities.invokeLater(this::finishRun);
        }, "simulation-coordinator");
        coordinator.start();
    }

    private void finishRun() {
        liveRefresh.stop();
        bars.repaint();
        updateLabels(true);
        setControlsEnabled(true);
    }

    private void updateLabels(boolean finished) {
        int unexpectedTotal = 0;
        StringBuilder types = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : unexpected.entrySet()) {
            unexpectedTotal += e.getValue().get();
            types.append(e.getKey()).append(" x").append(e.getValue().get()).append("   ");
        }
        countsLabel.setText("Enrolled: " + enrolled.get() + "   |   Rejected (section full): " + rejectedFull.get()
                + "   |   Unexpected exceptions: " + unexpectedTotal + "   |   Students: " + studentSpinner.getValue());
        exceptionsLabel.setText(types.length() == 0 ? " " : "Exception types: " + types);
        if (!finished) {
            return;
        }

        List<String> over = new ArrayList<>();
        List<String> mismatch = new ArrayList<>();
        for (Section s : sections) {
            if (s.getEnrolledCount() > s.getQuota()) {
                over.add(s.getSectionId());
            }
            if (s.getEnrolledCount() != s.getStudents().size()) {
                mismatch.add(s.getSectionId());
            }
        }
        String mode = syncBox.isSelected() ? "Synchronized" : "NOT synchronized";
        if (over.isEmpty() && mismatch.isEmpty() && unexpectedTotal == 0) {
            resultLabel.setForeground(new Color(20, 120, 40));
            resultLabel.setText(mode + ": every section within quota, counters consistent.");
        } else {
            resultLabel.setForeground(new Color(180, 30, 30));
            resultLabel.setText(mode + ": over quota " + over + "   counter != list size " + mismatch);
        }
    }

    /** One horizontal bar per section. Green up to the quota, red beyond it. */
    private class BarsPanel extends JPanel {
        BarsPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            List<Section> secs = sections;
            if (secs.isEmpty()) {
                return;
            }
            int scale = 1;
            for (Section s : secs) {
                scale = Math.max(scale, Math.max(s.getQuota(), s.getEnrolledCount()));
            }
            scale = (int) Math.ceil(scale * 1.1);

            int left = 90, right = 230, top = 25;
            int width = Math.max(50, getWidth() - left - right);
            int rowH = Math.max(40, (getHeight() - 2 * top) / secs.size());
            int barH = Math.min(30, rowH - 14);

            for (int i = 0; i < secs.size(); i++) {
                Section s = secs.get(i);
                int count = s.getEnrolledCount();      // read without the lock: display only
                int listSize = s.getStudents().size();
                int quota = s.getQuota();
                int y = top + i * rowH;

                g.setColor(Color.DARK_GRAY);
                g.drawString(s.getSectionId(), 15, y + barH / 2 + 5);

                g.setColor(new Color(235, 235, 235));
                g.fillRect(left, y, width, barH);

                int okPx = width * Math.min(count, quota) / scale;
                g.setColor(new Color(70, 150, 90));
                g.fillRect(left, y, okPx, barH);
                if (count > quota) {
                    int overPx = width * (count - quota) / scale;
                    g.setColor(new Color(200, 50, 50));
                    g.fillRect(left + okPx, y, overPx, barH);
                }

                int quotaX = left + width * quota / scale;   // quota marker
                g.setColor(Color.BLACK);
                g.setStroke(new BasicStroke(2f));
                g.drawLine(quotaX, y - 4, quotaX, y + barH + 4);

                String text = count + "/" + quota + " (" + (100 * count / quota) + "%)";
                if (listSize != count) {
                    text += "  list: " + listSize;
                }
                g.setColor(count > quota ? new Color(180, 30, 30) : Color.DARK_GRAY);
                g.drawString(text, left + width + 12, y + barH / 2 + 5);
            }
        }
    }
}
