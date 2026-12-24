package gui;

import model.Instructor;
import model.Role;
import model.Student;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** Main window after login: a menu of buttons on the left, the chosen screen on the right. */
public class MainFrame extends JFrame {
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    public MainFrame(AppContext ctx) {
        super("Course Registration System");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        menu.setPreferredSize(new Dimension(200, 0));

        Role role = ctx.getCurrentAccount().getRole();
        switch (role) {
            case STUDENT -> buildStudentMenu();
            case INSTRUCTOR -> buildInstructorMenu();
            case ADMIN -> buildAdminMenu();
        }

        menu.add(Box.createVerticalGlue());
        JButton logout = menuButtonStyle(new JButton("Log out"));
        logout.addActionListener(e -> {
            ctx.setCurrentAccount(null);
            new LoginFrame(ctx).setVisible(true);
            dispose();
        });
        menu.add(logout);

        JLabel header = new JLabel("  Logged in: " + headerName() + " (" + role + ")");
        header.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));

        JPanel main = new JPanel(new BorderLayout());
        main.add(header, BorderLayout.NORTH);
        main.add(new JScrollPane(menu), BorderLayout.WEST);
        main.add(content, BorderLayout.CENTER);
        setContentPane(main);

        setSize(1100, 700);
        setLocationRelativeTo(null);
        if (!menuButtons.isEmpty()) {
            menuButtons.values().iterator().next().doClick();   // open the first screen
        }
    }

    private void buildStudentMenu() {
        addPage("My courses", new PlaceholderPanel("My courses", "Current enrollments (ACTIVE and WAITLISTED)."));
        addPage("Course registration", new PlaceholderPanel("Course registration",
                "Search sections by course code, instructor, day; enroll / drop / join waitlist. (Arda)"));
        addPage("My timetable", new PlaceholderPanel("My timetable",
                "Weekly grid of active enrollments, conflicts highlighted. (Arda)"));
        addPage("Transcript", new PlaceholderPanel("Transcript", "Completed courses with grades and GPA."));
    }

    private void buildInstructorMenu() {
        addPage("My sections", new PlaceholderPanel("My sections", "Sections this instructor teaches."));
        addPage("Grade entry", new GradeEntryPanel(ctx));
    }

    private void buildAdminMenu() {
        addPage("Courses & sections", new PlaceholderPanel("Courses & sections", "Add / edit courses and sections."));
        addPage("Classroom assignment", new PlaceholderPanel("Classroom assignment", "Assign classrooms to sections."));
        addPage("Registration period", new PlaceholderPanel("Registration period", "Open / close registration."));
        addPage("Reports", new PlaceholderPanel("Reports", "Start long reports (Scenario 2). (Arda)"));
        addPage("Simulation", new SimulationPanel());
    }

    private void addPage(String name, JPanel page) {
        content.add(page, name);
        JButton b = menuButtonStyle(new JButton(name));
        b.addActionListener(e -> {
            cards.show(content, name);
            for (JButton other : menuButtons.values()) {
                other.setFont(other.getFont().deriveFont(Font.PLAIN));
            }
            b.setFont(b.getFont().deriveFont(Font.BOLD));
        });
        menuButtons.put(name, b);
        menu.add(b);
        menu.add(Box.createVerticalStrut(6));
    }

    private static JButton menuButtonStyle(JButton b) {
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        return b;
    }

    private String headerName() {
        Student s = ctx.getCurrentStudent();
        if (s != null) {
            return s.getName() + " " + s.getSurname() + " - " + s.getId();
        }
        Instructor i = ctx.getCurrentInstructor();
        if (i != null) {
            return i.getName() + " " + i.getSurname();
        }
        return ctx.getCurrentAccount().getUserId();
    }
}
