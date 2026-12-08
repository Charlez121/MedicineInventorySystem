package medsys.gui;

import medsys.exception.PharmacyException;
import medsys.exception.UnauthorizedException;
import medsys.model.ExpiryStatus;
import medsys.model.StockStatus;
import medsys.util.TextUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Small helpers shared by every screen of the GUI: colours, fonts,
 * buttons, tables, message boxes and input checking.
 */
public final class Ui {

    public static final Color PRIMARY = new Color(0x0F766E);
    public static final Color PRIMARY_DARK = new Color(0x115E59);
    public static final Color DANGER = new Color(0xB91C1C);
    public static final Color WARNING = new Color(0xB45309);
    public static final Color OK = new Color(0x15803D);
    public static final Color STRIPE = new Color(0xF3F7F7);
    public static final Color ALERT_BG = new Color(0xFEF3C7);

    public static final Font BASE = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font BOLD = BASE.deriveFont(Font.BOLD);
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    /** Any GUI action that may fail with an exception. */
    public interface Action {
        void run() throws Exception;
    }

    private Ui() {
    }

    // ------------------------------------------------------------------
    // Running actions safely
    // ------------------------------------------------------------------

    /**
     * Runs an action and turns any expected error into a message box,
     * so a mistake never crashes the program.
     */
    public static void attempt(Component parent, Action action) {
        try {
            action.run();
        } catch (UnauthorizedException e) {
            error(parent, "Not allowed", e.getMessage());
        } catch (PharmacyException | IllegalArgumentException e) {
            error(parent, "Please check", e.getMessage());
        } catch (Exception e) {
            error(parent, "Something went wrong", "Something went wrong: " + e.getMessage());
        }
    }

    /**
     * Shows a form in an OK/Cancel dialog. When OK is pressed the action runs;
     * if the input is wrong, the error is shown and the form opens again with
     * what the user typed. Returns true once the action succeeds, false on Cancel.
     */
    public static boolean form(Component parent, String title, JComponent form, Action onOk) {
        while (true) {
            int choice = JOptionPane.showConfirmDialog(parent, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return false;
            }
            boolean[] ok = {false};
            attempt(parent, () -> {
                onOk.run();
                ok[0] = true;
            });
            if (ok[0]) {
                return true;
            }
        }
    }

    // ------------------------------------------------------------------
    // Message boxes
    // ------------------------------------------------------------------

    public static void error(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Are you sure?",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Shows long text (a slip, a report, details) in a scrollable monospaced box. */
    public static void showText(Component parent, String title, String text) {
        JTextArea area = textArea(text);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(720, 420));
        JOptionPane.showMessageDialog(parent, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }

    public static JTextArea textArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(MONO);
        area.setEditable(false);
        area.setCaretPosition(0);
        area.setMargin(new java.awt.Insets(8, 8, 8, 8));
        return area;
    }

    // ------------------------------------------------------------------
    // Components
    // ------------------------------------------------------------------

    public static JButton button(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(BASE);
        button.setFocusPainted(false);
        button.addActionListener(listener);
        return button;
    }

    public static JButton primaryButton(String text, ActionListener listener) {
        JButton button = button(text, listener);
        button.setFont(BOLD);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        return button;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE);
        label.setForeground(PRIMARY_DARK);
        return label;
    }

    /** Small grey text that explains something in plain words. */
    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BASE.deriveFont(12f));
        label.setForeground(Color.GRAY);
        return label;
    }

    /**
     * The top of every page: a big title, a short line saying what the page
     * is for, and any buttons or filters on the right of the title.
     */
    public static JPanel header(String title, String help, Component... extras) {
        Component[] first = new Component[extras.length + 1];
        first[0] = title(title);
        System.arraycopy(extras, 0, first, 1, extras.length);
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.add(row(first));
        panel.add(row(hint(help)));
        return panel;
    }

    // ------------------------------------------------------------------
    // Plain words for statuses
    // ------------------------------------------------------------------

    public static final String NONE_LEFT = "None left";
    public static final String RUNNING_LOW = "Running low";
    public static final String EXPIRED = "Expired";
    public static final String EXPIRES_SOON = "Expires soon";

    public static String stockText(StockStatus status) {
        switch (status) {
            case OUT_OF_STOCK: return NONE_LEFT;
            case LOW_STOCK:    return RUNNING_LOW;
            default:           return "Enough";
        }
    }

    public static String expiryText(ExpiryStatus status) {
        switch (status) {
            case EXPIRED:     return EXPIRED;
            case NEAR_EXPIRY: return EXPIRES_SOON;
            default:          return "Good";
        }
    }

    public static String yesNo(boolean value) {
        return value ? "Yes" : "No";
    }

    /** A row of components laid out left to right. */
    public static JPanel row(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (Component c : components) {
            panel.add(c);
        }
        return panel;
    }

    public static void pad(JComponent component, int size) {
        component.setBorder(BorderFactory.createEmptyBorder(size, size, size, size));
    }

    /** A table with striped rows, sorting, and red/orange colouring for warnings. */
    public static JTable table(ListTableModel<?> model) {
        JTable table = new JTable(model) {
            private static final long serialVersionUID = 1L;

            // Fill the window when there is room; show a side scroll bar when there is not.
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getPreferredSize().width < getParent().getWidth();
            }
        };
        table.setFont(BASE);
        table.setRowHeight(28);
        table.getTableHeader().setFont(BOLD);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        StatusRenderer renderer = new StatusRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(Long.class, renderer);
        table.setDefaultRenderer(Double.class, renderer);
        // Make each column wide enough for its title and its longest value.
        model.addTableModelListener(e -> fitColumns(table));
        fitColumns(table);
        return table;
    }

    /** Sets each column's width so its title and values are not cut off. */
    private static void fitColumns(JTable table) {
        java.awt.FontMetrics metrics = table.getFontMetrics(BOLD);   // bold is the widest text we show
        for (int col = 0; col < table.getColumnCount(); col++) {
            int width = metrics.stringWidth(table.getColumnName(col));
            // Read the model, not the table: the table's sorter may not have caught up yet.
            for (int row = 0; row < table.getModel().getRowCount(); row++) {
                Object value = table.getModel().getValueAt(row, col);
                String text = value instanceof Double ? TextUtil.number((Double) value) : String.valueOf(value);
                width = Math.max(width, metrics.stringWidth(text));
            }
            table.getColumnModel().getColumn(col).setPreferredWidth(Math.min(width + 16, 450));
        }
    }

    /** Runs the action when a table row is double-clicked. */
    public static void onDoubleClick(JTable table, Runnable action) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    action.run();
                }
            }
        });
    }

    /** The row object behind the selected table line, or null if nothing is selected. */
    public static <T> T selected(JTable table, ListTableModel<T> model) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return model.getRow(table.convertRowIndexToModel(viewRow));
    }

    // ------------------------------------------------------------------
    // Reading input
    // ------------------------------------------------------------------

    public static String required(String text, String field) {
        if (TextUtil.isBlank(text)) {
            throw new IllegalArgumentException("Please fill in \"" + field + "\".");
        }
        return text.trim();
    }

    public static int parseInt(String text, String field, int min, int max) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value < min || value > max) {
                throw new IllegalArgumentException("\"" + field + "\" must be from " + min + " to " + max + ".");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + field + "\" must be a whole number, like 10.");
        }
    }

    public static double parseDouble(String text, String field, double min) {
        try {
            double value = Double.parseDouble(text.trim());
            if (value < min) {
                throw new IllegalArgumentException("\"" + field + "\" must be at least " + min + ".");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + field + "\" must be a number, like 12.50.");
        }
    }

    public static LocalDate parseDate(String text, String field) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + field + "\" must be a date written as year-month-day, like 2027-01-31.");
        }
    }

    // ------------------------------------------------------------------
    // Table cell colouring
    // ------------------------------------------------------------------

    private static class StatusRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (value instanceof Double) {
                setText(TextUtil.number((Double) value));
            }
            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
                String text = value == null ? "" : value.toString();
                if (text.equals(EXPIRED) || text.equals(NONE_LEFT)) {
                    setForeground(DANGER);
                    setFont(BOLD);
                } else if (text.equals(EXPIRES_SOON) || text.equals(RUNNING_LOW)) {
                    setForeground(WARNING);
                    setFont(BOLD);
                } else {
                    setForeground(Color.BLACK);
                    setFont(BASE);
                }
            }
            return this;
        }
    }
}
