package gui;

import model.Role;
import model.UserAccount;

import javax.swing.*;
import java.awt.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/**
 * Step 1: choose the role (Student / Instructor / Admin). Step 2: that role's login form.
 * A user can only log in with the role stored for the account in users.csv.
 */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private Role selectedRole;
    private final JLabel formTitle = new JLabel("", SwingConstants.CENTER);
    private final JTextField idField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);
    private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame(AppContext ctx) {
        super("Course Registration System - Login");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        root.add(buildRolePanel(), "role");
        root.add(buildFormPanel(), "form");
        setContentPane(root);
        setSize(420, 300);
        setLocationRelativeTo(null);
    }

    private JPanel buildRolePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 40, 6, 40);

        JLabel title = new JLabel("Log in as", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        p.add(title, c);
        p.add(roleButton("Student", Role.STUDENT), c);
        p.add(roleButton("Instructor", Role.INSTRUCTOR), c);
        p.add(roleButton("Admin", Role.ADMIN), c);
        return p;
    }

    private JButton roleButton(String text, Role role) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            selectedRole = role;
            formTitle.setText(text + " login");
            idField.setText("");
            passwordField.setText("");
            errorLabel.setText(" ");
            cards.show(root, "form");
            idField.requestFocusInWindow();
        });
        return b;
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        formTitle.setFont(formTitle.getFont().deriveFont(Font.BOLD, 16f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(formTitle, c);

        c.gridwidth = 1;
        c.gridy = 1; p.add(new JLabel("ID:"), c);
        c.gridx = 1; p.add(idField, c);
        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(passwordField, c);

        errorLabel.setForeground(new Color(180, 30, 30));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        p.add(errorLabel, c);

        JButton back = new JButton("Back");
        back.addActionListener(e -> cards.show(root, "role"));
        JButton login = new JButton("Log in");
        login.addActionListener(e -> tryLogin());
        passwordField.addActionListener(e -> tryLogin());   // Enter key

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(back);
        buttons.add(login);
        c.gridy = 4;
        p.add(buttons, c);
        return p;
    }

    private void tryLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        for (UserAccount a : ctx.getStore().getAccounts()) {
            if (a.getUserId().equals(id) && a.getRole() == selectedRole && a.checkPassword(password)) {
                ctx.setCurrentAccount(a);
                if (selectedRole == Role.STUDENT && ctx.getCurrentStudent() == null
                        || selectedRole == Role.INSTRUCTOR && ctx.getCurrentInstructor() == null) {
                    ctx.setCurrentAccount(null);
                    errorLabel.setText("Account has no matching " + selectedRole.name().toLowerCase() + " record");
                    return;
                }
                new MainFrame(ctx).setVisible(true);
                dispose();
                return;
            }
        }
        errorLabel.setText("Wrong ID or password for this role");
    }
}
