/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - table with names and values, divided into sections.
 */
package meshviewer;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Data and colors of the table with information.
 */
class InfoTable extends AbstractTableModel {

    // kinds of rows
    private static final int NORMAL  = 0;
    private static final int SECTION = 1;
    private static final int VALUES  = 2;
    private static final int VECTORS = 3;

    // colors of kinds of rows
    private static final Color[] COLORS = {
        Color.WHITE, new Color(200, 217, 235), new Color(255, 242, 204), new Color(217, 242, 217)
    };

    private static final class Row {

        private final int    kind;
        private final String name;
        private final String value;

        private Row(int _kind, String _name, String _value) {
            kind = _kind;
            name = _name;
            value = _value;
        }
    }

    private final class Renderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
            JTable _table, Object _value, boolean _selected, boolean _focus, int _row, int _column
        ) {
            int kind;

            super.getTableCellRendererComponent(_table, _value, _selected, false, _row, _column);
            kind = rows.get(_row).kind;
            if (!_selected)
                setBackground(COLORS[kind]);
            if (kind != NORMAL)
                setFont(getFont().deriveFont(Font.BOLD));
            setToolTipText(_value.toString());

            // numbers are easier to compare on the right
            if (_column == 1 && _value.toString().matches("-?[0-9]+(\\.[0-9]+)?"))
                setHorizontalAlignment(SwingConstants.RIGHT);
            else
                setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    private final List<Row> rows = new ArrayList<>();

    InfoTable(JTable _table) {
        _table.setModel(this);
        _table.setDefaultRenderer(Object.class, new Renderer());
    }

    void clear() {
        rows.clear();
        fireTableDataChanged();
    }

    private void addRow(int _kind, String _name, Object _value) {
        rows.add(new Row(_kind, _name, String.valueOf(_value)));
        fireTableRowsInserted(rows.size() - 1, rows.size() - 1);
    }

    void addSection(String _name) {
        addRow(SECTION, _name, "");
    }

    void add(String _name, Object _value) {
        addRow(NORMAL, _name, _value);
    }

    /**
     * Adds a dataset, marked if it is shown by the grid or by arrows.
     */
    void addDataset(String _name, String _value, boolean _values, boolean _vectors) {
        addRow(_values ? VALUES : _vectors ? VECTORS : NORMAL, _name, _value);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return 2;
    }

    @Override
    public String getColumnName(int _column) {
        return _column == 0 ? "Property" : "Value";
    }

    @Override
    public Object getValueAt(int _row, int _column) {
        return _column == 0 ? rows.get(_row).name : rows.get(_row).value;
    }
}
