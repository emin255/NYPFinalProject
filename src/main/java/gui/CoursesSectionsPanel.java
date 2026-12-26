package gui;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Admin: two tabs. Courses: add / edit / delete courses and their prerequisites.
 * Sections: create / update / delete sections through SectionManager (ids are generated, CODE-n).
 * Each tab: table on top, form below; selecting a row loads it into the form.
 */
public class CoursesSectionsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;

    // ---- courses tab ----
    private final ReadOnlyTableModel courseModel = new ReadOnlyTableModel(
            "Code", "Title", "Credits", "Department", "Year", "Prerequisites");
    private final JTable courseTable = new JTable(courseModel);
    private final JTextField cCode = new JTextField(10);
    private final JTextField cTitle = new JTextField(22);
    private final JTextField cCredits = new JTextField(4);
    private final JTextField cDept = new JTextField(6);
    private final JTextField cYear = new JTextField(3);
    private final JTextField cPrereqs = new JTextField(18);
    private List<Course> shownCourses = new ArrayList<>();

    // ---- sections tab ----
    private final ReadOnlyTableModel sectionModel = new ReadOnlyTableModel(
            "Section", "Course", "Instructor", "Schedule", "Classroom", "Enrolled / Quota");
    private final JTable sectionTable = new JTable(sectionModel);
    private final JLabel sId = new JLabel("(new)");
    private final JComboBox<Course> sCourse = new JComboBox<>();
    private final JComboBox<Instructor> sInstructor = new JComboBox<>();
    private final JTextField sQuota = new JTextField(4);
    private final JTextField sSlots = new JTextField(24);
    private final JComboBox<Object> sRoom = new JComboBox<>();
    private List<Section> shownSections = new ArrayList<>();
    private static final String NO_ROOM = "(none)";

    public CoursesSectionsPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel title = new JLabel("Courses & sections");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Courses", buildCoursesTab());
        tabs.addTab("Sections", buildSectionsTab());
        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        sInstructor.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean f) {
                String text = v instanceof Instructor in ? in.getName() + " " + in.getSurname() + " (" + in.getId() + ")" : "";
                return super.getListCellRendererComponent(l, text, i, sel, f);
            }
        });
        refresh();
    }

    // =========================== courses ===========================

    private JPanel buildCoursesTab() {
        courseTable.setRowHeight(24);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadCourse();
            }
        });
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Code")); row1.add(cCode);
        row1.add(new JLabel("Title")); row1.add(cTitle);
        row1.add(new JLabel("Credits")); row1.add(cCredits);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Dept")); row2.add(cDept);
        row2.add(new JLabel("Year")); row2.add(cYear);
        row2.add(new JLabel("Prerequisites (codes, comma)")); row2.add(cPrereqs);
        JPanel form = new JPanel(new GridLayout(2, 1));
        form.add(row1);
        form.add(row2);

        JButton newB = new JButton("New");
        JButton saveB = new JButton("Save");
        JButton delB = new JButton("Delete");
        newB.addActionListener(e -> clearCourseForm());
        saveB.addActionListener(e -> saveCourse());
        delB.addActionListener(e -> deleteCourse());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(newB); buttons.add(saveB); buttons.add(delB);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private void loadCourse() {
        int row = courseTable.getSelectedRow();
        if (row < 0 || row >= shownCourses.size()) {
            return;
        }
        Course c = shownCourses.get(row);
        cCode.setText(c.getCourseCode());
        cCode.setEditable(false);   // the code is the id: never changed
        cTitle.setText(c.getTitle());
        cCredits.setText(String.valueOf(c.getCredits()));
        cDept.setText(c.getDepartment());
        cYear.setText(String.valueOf(c.getYear()));
        cPrereqs.setText(prereqText(c));
    }

    private void clearCourseForm() {
        courseTable.clearSelection();
        cCode.setEditable(true);
        for (JTextField f : new JTextField[]{cCode, cTitle, cCredits, cDept, cYear, cPrereqs}) {
            f.setText("");
        }
    }

    private static String prereqText(Course c) {
        List<String> codes = new ArrayList<>();
        for (Course p : c.getPrerequisites()) {
            codes.add(p.getCourseCode());
        }
        return String.join(", ", codes);
    }

    private Course findCourse(String code) {
        for (Course c : ctx.getStore().getCourses()) {
            if (c.getCourseCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    private void saveCourse() {
        try {
            String code = cCode.getText().trim().toUpperCase();
            int credits = Integer.parseInt(cCredits.getText().trim());
            int year = Integer.parseInt(cYear.getText().trim());
            List<Course> prereqs = new ArrayList<>();
            for (String p : cPrereqs.getText().split(",")) {
                if (!p.isBlank()) {
                    Course pc = findCourse(p.trim());
                    if (pc == null) {
                        throw new IllegalArgumentException("Unknown prerequisite course " + p.trim());
                    }
                    prereqs.add(pc);
                }
            }
            Course existing = findCourse(code);
            if (existing == null) {
                Course c = new Course(code, cTitle.getText().trim(), credits, cDept.getText().trim(), year);
                for (Course p : prereqs) {
                    c.addPrerequisite(p);
                }
                ctx.getStore().getCourses().add(c);
            } else if (!cCode.isEditable()) {
                // update: plain fields first, then prerequisites (restore the old list if a cycle is found)
                List<Course> old = new ArrayList<>(existing.getPrerequisites());
                existing.setTitle(cTitle.getText().trim());
                existing.setCredits(credits);
                existing.setDepartment(cDept.getText().trim());
                existing.setYear(year);
                for (Course p : old) {
                    existing.removePrerequisite(p);
                }
                try {
                    for (Course p : prereqs) {
                        existing.addPrerequisite(p);
                    }
                } catch (IllegalArgumentException cycle) {
                    for (Course p : new ArrayList<>(existing.getPrerequisites())) {
                        existing.removePrerequisite(p);
                    }
                    for (Course p : old) {
                        existing.addPrerequisite(p);
                    }
                    throw cycle;
                }
            } else {
                throw new IllegalArgumentException("Course " + code + " already exists");
            }
            ctx.save(this);
            refresh();
            clearCourseForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Credits and year must be whole numbers.");
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not saved", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteCourse() {
        int row = courseTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a course first.");
            return;
        }
        Course c = shownCourses.get(row);
        for (Section s : ctx.getStore().getSections()) {
            if (s.getCourse().equals(c)) {
                JOptionPane.showMessageDialog(this, "Course has sections (e.g. " + s.getSectionId() + "); delete them first.");
                return;
            }
        }
        for (Course other : ctx.getStore().getCourses()) {
            if (other.getPrerequisites().contains(c)) {
                JOptionPane.showMessageDialog(this, c.getCourseCode() + " is a prerequisite of " + other.getCourseCode() + ".");
                return;
            }
        }
        if (JOptionPane.showConfirmDialog(this, "Delete " + c.getCourseCode() + "?", "Confirm",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            ctx.getStore().getCourses().remove(c);
            ctx.save(this);
            refresh();
            clearCourseForm();
        }
    }

    // =========================== sections ===========================

    private JPanel buildSectionsTab() {
        sectionTable.setRowHeight(24);
        sectionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sectionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSection();
            }
        });
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Id")); row1.add(sId);
        row1.add(new JLabel("Course")); row1.add(sCourse);
        row1.add(new JLabel("Instructor")); row1.add(sInstructor);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Quota")); row2.add(sQuota);
        row2.add(new JLabel("Times (MON 09:00-11:00, WED ...)")); row2.add(sSlots);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.add(new JLabel("Classroom")); row3.add(sRoom);
        JPanel form = new JPanel(new GridLayout(3, 1));
        form.add(row1);
        form.add(row2);
        form.add(row3);

        JButton newB = new JButton("New");
        JButton saveB = new JButton("Save");
        JButton delB = new JButton("Delete");
        newB.addActionListener(e -> clearSectionForm());
        saveB.addActionListener(e -> saveSection());
        delB.addActionListener(e -> deleteSection());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(newB); buttons.add(saveB); buttons.add(delB);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JScrollPane(sectionTable), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private Section selectedSection() {
        int row = sectionTable.getSelectedRow();
        return (row < 0 || row >= shownSections.size()) ? null : shownSections.get(row);
    }

    private void loadSection() {
        Section s = selectedSection();
        if (s == null) {
            return;
        }
        sId.setText(s.getSectionId());
        sCourse.setSelectedItem(s.getCourse());
        for (int i = 0; i < sInstructor.getItemCount(); i++) {
            if (sInstructor.getItemAt(i).getId().equals(s.getInstructorId())) {
                sInstructor.setSelectedIndex(i);
            }
        }
        sQuota.setText(String.valueOf(s.getQuota()));
        sSlots.setText(UiFormat.timeSlotsText(s.getTimeSlots()));
        sRoom.setSelectedItem(s.getClassroom() == null ? NO_ROOM : s.getClassroom());
    }

    private void clearSectionForm() {
        sectionTable.clearSelection();
        sId.setText("(new)");
        sQuota.setText("");
        sSlots.setText("");
        sRoom.setSelectedItem(NO_ROOM);
    }

    private void saveSection() {
        try {
            Course course = (Course) sCourse.getSelectedItem();
            Instructor instructor = (Instructor) sInstructor.getSelectedItem();
            if (course == null || instructor == null) {
                throw new IllegalArgumentException("Choose a course and an instructor.");
            }
            int quota = Integer.parseInt(sQuota.getText().trim());
            ArrayList<TimeSlot> slots = UiFormat.parseTimeSlots(sSlots.getText());
            Classroom room = sRoom.getSelectedItem() instanceof Classroom c ? c : null;
            ArrayList<Section> sections = ctx.getStore().getSections();
            Section editing = selectedSection();

            if (editing == null) {
                Section s = ctx.getSectionManager().createSection(sections, course, instructor.getId(), quota, slots);
                sections.add(s);
                instructor.addGivenSection(s);
                if (room != null && !ctx.getSectionManager().assignClassroom(sections, s.getSectionId(), room)) {
                    JOptionPane.showMessageDialog(this, s.getSectionId() + " was created without a classroom: "
                            + room.getRoomId() + " is booked at one of its times.");
                }
            } else {
                ctx.getSectionManager().updateSection(sections, editing.getSectionId(), course, instructor.getId(),
                        quota, slots, room, ctx.getStore().getStudents(), ctx.getStore().getInstructors());
            }
            ctx.save(this);
            refresh();
            clearSectionForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quota must be a whole number.");
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not saved", JOptionPane.WARNING_MESSAGE);
            refresh();   // an update may have been partly applied before the error
        }
    }

    private void deleteSection() {
        Section s = selectedSection();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Select a section first.");
            return;
        }
        String warning = s.getEnrolledCount() + s.getWaitlist().size() > 0
                ? " Its " + s.getEnrolledCount() + " enrolled and " + s.getWaitlist().size() + " waiting students will be dropped."
                : "";
        if (JOptionPane.showConfirmDialog(this, "Delete " + s.getSectionId() + "?" + warning, "Confirm",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            ctx.getSectionManager().deleteSection(ctx.getStore().getSections(), s.getSectionId(),
                    ctx.getStore().getInstructors());
            ctx.save(this);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not deleted", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
        clearSectionForm();
    }

    // =========================== shared ===========================

    @Override
    public void refresh() {
        shownCourses = new ArrayList<>(ctx.getStore().getCourses());
        List<Object[]> cRows = new ArrayList<>();
        for (Course c : shownCourses) {
            cRows.add(new Object[]{c.getCourseCode(), c.getTitle(), c.getCredits(), c.getDepartment(), c.getYear(), prereqText(c)});
        }
        courseModel.setRows(cRows);

        shownSections = new ArrayList<>(ctx.getStore().getSections());
        List<Object[]> sRows = new ArrayList<>();
        for (Section s : shownSections) {
            sRows.add(new Object[]{s.getSectionId(), s.getCourse().getCourseCode(),
                    UiFormat.instructorName(s, ctx.getStore().getInstructors()), UiFormat.timeSlots(s),
                    UiFormat.classroom(s), s.getEnrolledCount() + " / " + s.getQuota()});
        }
        sectionModel.setRows(sRows);

        sCourse.removeAllItems();
        for (Course c : ctx.getStore().getCourses()) {
            sCourse.addItem(c);
        }
        sInstructor.removeAllItems();
        for (Instructor i : ctx.getStore().getInstructors()) {
            sInstructor.addItem(i);
        }
        sRoom.removeAllItems();
        sRoom.addItem(NO_ROOM);
        for (Classroom r : ctx.getStore().getClassrooms()) {
            sRoom.addItem(r);
        }
    }
}
