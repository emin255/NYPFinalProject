package gui;

import model.Semester;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/** Admin: shows the registration window and opens / closes it (Semester.openRegistration / closeRegistration). */
public class RegistrationPeriodPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final JLabel info = new JLabel(" ");
    private final JLabel state = new JLabel(" ");
    private final JTextField untilField = new JTextField(10);
    private final JButton openButton = new JButton("Open registration");
    private final JButton closeButton = new JButton("Close registration now");

    public RegistrationPeriodPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Registration period");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        state.setFont(state.getFont().deriveFont(Font.BOLD, 14f));

        JPanel body = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 4, 6, 4);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3; body.add(info, c);
        c.gridy = 1; body.add(state, c);
        c.gridwidth = 1;
        c.gridy = 2; body.add(new JLabel("Open from today until (YYYY-MM-DD):"), c);
        c.gridx = 1; body.add(untilField, c);
        c.gridx = 2; body.add(openButton, c);
        c.gridx = 0; c.gridy = 3; body.add(closeButton, c);

        openButton.addActionListener(e -> open());
        closeButton.addActionListener(e -> close());

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrap.add(body);
        add(title, BorderLayout.NORTH);
        add(wrap, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Semester s = ctx.getStore().getSemester();
        boolean has = s != null;
        openButton.setEnabled(has);
        closeButton.setEnabled(has);
        if (!has) {
            info.setText("No semester defined.");
            state.setText(" ");
            return;
        }
        info.setText(s.getName() + ": registration window " + s.getEnrollStartDate() + " to " + s.getEnrollEndDate());
        boolean open = ctx.isRegistrationOpen();
        state.setText(open ? "Registration is OPEN today" : "Registration is CLOSED today");
        state.setForeground(open ? new Color(20, 120, 40) : new Color(180, 30, 30));
        if (untilField.getText().isBlank()) {
            untilField.setText(s.getEnrollEndDate().isAfter(LocalDate.now())
                    ? s.getEnrollEndDate().toString() : LocalDate.now().plusDays(7).toString());
        }
    }

    private void open() {
        try {
            LocalDate until = LocalDate.parse(untilField.getText().trim());
            ctx.getStore().getSemester().openRegistration(LocalDate.now(), until);
            ctx.save(this);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Date must be YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
        refresh();
    }

    private void close() {
        if (JOptionPane.showConfirmDialog(this, "Close registration now?", "Confirm",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        ctx.getStore().getSemester().closeRegistration(LocalDate.now());
        ctx.save(this);
        refresh();
    }
}
