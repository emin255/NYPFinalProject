package gui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Student weekly timetable: MON-FRI columns, 08:00-20:00 rows. Each ACTIVE section is a block;
 * a block that overlaps another active block is drawn red (conflict). Waitlisted sections are not shown.
 */
public class TimetablePanel extends JPanel implements Refreshable {
    private static final int FIRST_HOUR = 8;
    private static final int LAST_HOUR = 20;

    private final AppContext ctx;
    private final Grid grid = new Grid();
    private final JLabel summary = new JLabel(" ");

    public TimetablePanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel title = new JLabel("My timetable");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        add(title, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
        refresh();
    }

    /** One drawn block: a time slot of an active section. */
    private record Block(Section section, TimeSlot slot, boolean conflict) {
    }

    @Override
    public void refresh() {
        List<Section> active = new ArrayList<>();
        Student me = ctx.getCurrentStudent();
        if (me != null) {
            for (Enrollment e : me.getCurrentEnrollments()) {
                if (e.getStatus() == STATUS.ACTIVE) {
                    active.add(e.getSection());
                }
            }
        }
        List<Block> blocks = new ArrayList<>();
        int conflicts = 0;
        for (Section s : active) {
            for (TimeSlot t : s.getTimeSlots()) {
                boolean conflict = false;
                for (Section other : active) {
                    if (other == s) {
                        continue;
                    }
                    for (TimeSlot o : other.getTimeSlots()) {
                        if (o.getDay() == t.getDay() && o.getStartHour().isBefore(t.getEndHour())
                                && t.getStartHour().isBefore(o.getEndHour())) {
                            conflict = true;
                        }
                    }
                }
                if (conflict) {
                    conflicts++;
                }
                blocks.add(new Block(s, t, conflict));
            }
        }
        grid.blocks = blocks;
        grid.repaint();
        summary.setText(active.size() + " active section(s)" + (conflicts > 0
                ? "   |   " + conflicts + " time slot(s) in conflict (red)" : "   |   no conflicts"));
        summary.setForeground(conflicts > 0 ? new Color(180, 30, 30) : Color.DARK_GRAY);
    }

    private static class Grid extends JPanel {
        private List<Block> blocks = new ArrayList<>();

        Grid() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            DAY[] days = DAY.values();
            int left = 60, top = 30;
            int colW = (getWidth() - left - 10) / days.length;
            int hours = LAST_HOUR - FIRST_HOUR;
            double hourH = (getHeight() - top - 10) / (double) hours;

            g.setColor(Color.DARK_GRAY);
            for (int d = 0; d < days.length; d++) {
                String name = days[d].name().charAt(0) + days[d].name().substring(1).toLowerCase();
                g.drawString(name, left + d * colW + colW / 2 - 25, 20);
            }
            for (int h = 0; h <= hours; h++) {
                int y = top + (int) (h * hourH);
                g.setColor(new Color(230, 230, 230));
                g.drawLine(left, y, left + days.length * colW, y);
                g.setColor(Color.GRAY);
                g.drawString(String.format("%02d:00", FIRST_HOUR + h), 10, y + 5);
            }
            for (int d = 0; d <= days.length; d++) {
                g.setColor(new Color(230, 230, 230));
                g.drawLine(left + d * colW, top, left + d * colW, top + (int) (hours * hourH));
            }

            for (Block b : blocks) {
                int col = b.slot().getDay().ordinal();
                double startH = b.slot().getStartHour().getHour() + b.slot().getStartHour().getMinute() / 60.0;
                double endH = b.slot().getEndHour().getHour() + b.slot().getEndHour().getMinute() / 60.0;
                int x = left + col * colW + 3;
                int y = top + (int) ((startH - FIRST_HOUR) * hourH) + 1;
                int h = (int) ((endH - startH) * hourH) - 2;
                g.setColor(b.conflict() ? new Color(220, 80, 80, 200) : new Color(90, 140, 210, 200));
                g.fillRoundRect(x, y, colW - 6, h, 8, 8);
                g.setColor(Color.WHITE);
                g.drawString(b.section().getCourse().getCourseCode(), x + 6, y + 16);
                g.drawString(b.slot().getStartHour() + "-" + b.slot().getEndHour(), x + 6, y + 31);
            }
        }
    }
}
