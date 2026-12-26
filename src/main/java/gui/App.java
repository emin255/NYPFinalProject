package gui;

import persistence.DataStore;
import persistence.FileStorage;
import persistence.SampleData;

import javax.swing.*;
import java.io.IOException;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/** Entry point: loads data/ (or creates sample data on the first run) and opens the login window. */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FileStorage storage = new FileStorage();
            DataStore store;
            try {
                store = storage.load();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not load data/: " + e.getMessage()
                        + "\nFix or delete the broken file and start again.", "Load error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            AppContext ctx = new AppContext(store, storage);
            if (store.getAccounts().isEmpty()) {
                SampleData.fill(store);
                ctx.save(null);
            }
            new LoginFrame(ctx).setVisible(true);
        });
    }
}
