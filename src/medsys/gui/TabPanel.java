package medsys.gui;

import medsys.model.User;
import medsys.ui.AppContext;

import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * ABSTRACTION: the base class of every tab in the main window.
 * Each tab knows how to reload its own data (refresh) and tells the
 * main window when it has changed something (dataChanged).
 */
public abstract class TabPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final AppContext ctx;
    private final MainFrame frame;

    protected TabPanel(AppContext ctx, MainFrame frame) {
        super(new BorderLayout(0, 8));
        this.ctx = ctx;
        this.frame = frame;
        Ui.pad(this, 12);
    }

    /** The text shown on the tab. */
    public abstract String getTabTitle();

    /** Reloads the tables from the current data. */
    public abstract void refresh();

    protected User user() {
        return ctx.getCurrentUser();
    }

    /** Saves to file and refreshes the alerts and this tab. */
    protected void dataChanged() {
        frame.dataChanged();
    }

    protected MainFrame frame() {
        return frame;
    }
}
