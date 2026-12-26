package gui;

import model.Classroom;
import model.Section;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/** Admin: pick a section and a classroom; SectionManager.assignClassroom checks capacity and double booking. */
public class ClassroomAssignmentPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            "Section", "Course", "Schedule", "Quota", "Classroom", "Capacity");
    private final JTable table = new JTable(model);
    private final JComboBox<Classroom> roomBox = new JComboBox<>();
    private List<Section> shown = new ArrayList<>();

    public ClassroomAssignmentPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Classroom assignment");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton assign = new JButton("Assign to selected section");
        assign.addActionListener(e -> assign());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(new JLabel("Classroom:"));
        bottom.add(roomBox);
        bottom.add(assign);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    @Override
    public void refresh() {
        shown = new ArrayList<>(ctx.getStore().getSections());
        List<Object[]> rows = new ArrayList<>();
        for (Section s : shown) {
            rows.add(new Object[]{s.getSectionId(), s.getCourse().getCourseCode(), UiFormat.timeSlots(s), s.getQuota(),
                    UiFormat.classroom(s), s.getClassroom() == null ? "-" : s.getClassroom().getCapacity()});
        }
        model.setRows(rows);
        roomBox.removeAllItems();
        for (Classroom c : ctx.getStore().getClassrooms()) {
            roomBox.addItem(c);
        }
    }

    private void assign() {
        int row = table.getSelectedRow();
        Classroom room = (Classroom) roomBox.getSelectedItem();
        if (row < 0 || room == null) {
            JOptionPane.showMessageDialog(this, "Select a section and a classroom.");
            return;
        }
        Section s = shown.get(row);
        try {
            boolean ok = ctx.getSectionManager().assignClassroom(ctx.getStore().getSections(), s.getSectionId(), room);
            if (ok) {
                ctx.save(this);
            } else {
                JOptionPane.showMessageDialog(this, room.getRoomId() + " is already booked at one of "
                        + s.getSectionId() + "'s times.", "Double booking", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not possible", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }
}
