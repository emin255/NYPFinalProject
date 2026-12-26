package gui;

import model.*;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Instructor grade entry: pick one of your sections, every student still ACTIVE in it is listed
 * (sorted by student number). Number and name are read-only; only the letter grade can be chosen.
 * Rows left empty are not graded, so grades can be entered in several sittings.
 */
public class GradeEntryPanel extends JPanel implements Refreshable {
    private static final String NO_GRADE = "-";

    private final AppContext ctx;
    private final JComboBox<Section> sectionBox = new JComboBox<>();
    private final GradeTableModel model = new GradeTableModel();
    private final JTable table = new JTable(model);

    public GradeEntryPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel title = new JLabel("Grade entry");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        top.add(title);
        top.add(Box.createHorizontalStrut(20));
        top.add(new JLabel("Section:"));
        top.add(sectionBox);
        sectionBox.addActionListener(e -> reloadRows());

        String[] choices = new String[LetterGrade.values().length + 1];
        choices[0] = NO_GRADE;
        for (int i = 0; i < LetterGrade.values().length; i++) {
            choices[i + 1] = LetterGrade.values()[i].name();
        }
        table.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(new JComboBox<>(choices)));
        table.setRowHeight(24);

        JButton save = new JButton("Save grades");
        save.addActionListener(e -> saveGrades());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(save);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        reloadSections();
    }

    @Override
    public void refresh() {
        reloadSections();
    }

    private void reloadSections() {
        sectionBox.removeAllItems();
        Instructor me = ctx.getCurrentInstructor();
        if (me != null) {
            for (Section s : me.getGivenSection()) {
                sectionBox.addItem(s);
            }
        }
        reloadRows();
    }

    /** Students still ACTIVE in the chosen section, sorted by student number. */
    private void reloadRows() {
        List<Student> rows = new ArrayList<>();
        Section section = (Section) sectionBox.getSelectedItem();
        if (section != null) {
            for (Student st : section.getStudents()) {
                for (Enrollment e : st.getCurrentEnrollments()) {
                    if (e.getSection().equals(section) && e.getStatus() == STATUS.ACTIVE) {
                        rows.add(st);
                        break;
                    }
                }
            }
        }
        rows.sort(Comparator.comparing(Student::getId, GradeEntryPanel::compareIds));
        model.setRows(rows);
    }

    /** Numeric ids compare as numbers ("9" before "10"); anything else alphabetically. */
    private static int compareIds(String a, String b) {
        if (a.matches("\\d+") && b.matches("\\d+") && a.length() != b.length()) {
            return Integer.compare(a.length(), b.length());
        }
        return a.compareTo(b);
    }

    private void saveGrades() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();   // keep the value the user is still choosing
        }
        Section section = (Section) sectionBox.getSelectedItem();
        if (section == null) {
            return;
        }
        ArrayList<SWG> grades = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            String g = model.getGrade(i);
            if (!NO_GRADE.equals(g)) {
                grades.add(new SWG(model.getStudent(i).getId(), LetterGrade.valueOf(g)));
            }
        }
        if (grades.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No grades selected.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Save " + grades.size()
                + " grade(s)? Graded students are moved to their transcripts and leave this list.",
                "Confirm", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            ctx.getCurrentInstructor().enterGrades(ctx.getStore().getSections(), section.getSectionId(), grades);
            ctx.save(this);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not save grades", JOptionPane.ERROR_MESSAGE);
        }
        reloadRows();
    }

    private static class GradeTableModel extends AbstractTableModel {
        private final String[] columns = {"Student no", "Name", "Grade"};
        private List<Student> students = new ArrayList<>();
        private List<String> grades = new ArrayList<>();

        void setRows(List<Student> rows) {
            students = rows;
            grades = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                grades.add(NO_GRADE);
            }
            fireTableDataChanged();
        }

        Student getStudent(int row) { return students.get(row); }
        String getGrade(int row) { return grades.get(row); }

        @Override public int getRowCount() { return students.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int c) { return columns[c]; }
        @Override public boolean isCellEditable(int r, int c) { return c == 2; }   // only the grade

        @Override
        public Object getValueAt(int r, int c) {
            Student s = students.get(r);
            return switch (c) {
                case 0 -> s.getId();
                case 1 -> s.getName() + " " + s.getSurname();
                default -> grades.get(r);
            };
        }

        @Override
        public void setValueAt(Object value, int r, int c) {
            if (c == 2 && value != null) {
                grades.set(r, value.toString());
                fireTableCellUpdated(r, c);
            }
        }
    }
}
