package medsys.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * GENERICS: one table model that can show a list of ANY kind of object.
 * Each column says how to read its value from a row object, e.g.
 * {@code model.column("Name", Patient::getName)}.
 */
public class ListTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final List<String> names = new ArrayList<>();
    private final List<Class<?>> types = new ArrayList<>();
    private final List<Function<T, Object>> getters = new ArrayList<>();
    private List<T> rows = new ArrayList<>();

    /** A text column. */
    public ListTableModel<T> column(String name, Function<T, Object> getter) {
        return column(name, Object.class, getter);
    }

    /** A column of a given type (Integer, Double...) so it sorts as numbers. */
    public ListTableModel<T> column(String name, Class<?> type, Function<T, Object> getter) {
        names.add(name);
        types.add(type);
        getters.add(getter);
        return this;
    }

    public void setRows(List<T> newRows) {
        rows = new ArrayList<>(newRows);
        fireTableDataChanged();
    }

    public T getRow(int index) {
        return rows.get(index);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return names.size();
    }

    @Override
    public String getColumnName(int column) {
        return names.get(column);
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return types.get(column);
    }

    @Override
    public Object getValueAt(int row, int column) {
        return getters.get(column).apply(rows.get(row));
    }
}
