package gui;

import javax.swing.*;
import java.awt.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
/** Temporary page for screens that are not written yet. Replace with the real panel. */
public class PlaceholderPanel extends JPanel {
    public PlaceholderPanel(String title, String description) {
        super(new GridBagLayout());
        JPanel box = new JPanel(new GridLayout(0, 1, 0, 8));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 20f));
        box.add(t);
        box.add(new JLabel(description, SwingConstants.CENTER));
        JLabel todo = new JLabel("Not implemented yet", SwingConstants.CENTER);
        todo.setForeground(Color.GRAY);
        box.add(todo);
        add(box);
    }
}
