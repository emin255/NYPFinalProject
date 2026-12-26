package gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <nothing changed after review>
/** Simple table model for screens that only display rows (no cell can be edited). */
class ReadOnlyTableModel extends AbstractTableModel {
    private final String[] columns;
    private List<Object[]> rows = new ArrayList<>();

    ReadOnlyTableModel(String... columns) {
        this.columns = columns;
    }

    void setRows(List<Object[]> rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int c) { return columns[c]; }
    @Override public Object getValueAt(int r, int c) { return rows.get(r)[c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }
}
