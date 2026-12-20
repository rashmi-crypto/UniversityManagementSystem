package university.management.system.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Vector;

/**
 * Zero-dependency replacement for rs2xml.jar (DbUtils.resultSetToTableModel)
 * plus styling helpers for clean, sortable, read-only JTables.
 */
public final class TableUtils {
    private TableUtils() {
    }

    public static DefaultTableModel buildModel(String[] keys, String[] headers, List<Map<String, String>> rows) {
        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Map<String, String> row : rows) {
            Object[] data = new Object[keys.length];
            for (int i = 0; i < keys.length; i++) {
                data[i] = row.getOrDefault(keys[i], "");
            }
            model.addRow(data);
        }
        return model;
    }

    public static DefaultTableModel resultSetToTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();
        Vector<String> colNames = new Vector<>();
        for (int i = 1; i <= colCount; i++) {
            colNames.add(meta.getColumnLabel(i));
        }
        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= colCount; i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }
        return new DefaultTableModel(data, colNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void styleTable(JTable table) {
        table.setFont(UiTheme.FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(UiTheme.BORDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(UiTheme.TEXT_DARK);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(UiTheme.FONT_LABEL);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(UiTheme.TEXT_DARK);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UiTheme.ROW_ALT);
                    c.setForeground(UiTheme.TEXT_DARK);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
    }

    public static String getSelectedValue(JTable table, int modelColumn) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object val = table.getModel().getValueAt(modelRow, modelColumn);
        return val == null ? "" : val.toString();
    }
}
