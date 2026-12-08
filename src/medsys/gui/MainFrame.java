package medsys.gui;

import medsys.AppConfig;
import medsys.model.User;
import medsys.service.InventoryService;
import medsys.ui.AppContext;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * The main window: a header, an alert bar and one tab per menu
 * of the console version.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AppContext ctx;
    private final JTabbedPane tabs = new JTabbedPane();
    private final List<TabPanel> panels = new ArrayList<>();
    private final JLabel alertLabel = new JLabel();

    public MainFrame(AppContext ctx) {
        super(AppConfig.SYSTEM_NAME);
        this.ctx = ctx;
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ctx.save();
                System.exit(0);
            }
        });

        // POLYMORPHISM: every tab is a TabPanel, each with its own refresh().
        panels.add(new MedicinePanel(ctx, this));
        panels.add(new StockPanel(ctx, this));
        panels.add(new DispensePanel(ctx, this));
        panels.add(new PatientPanel(ctx, this));
        panels.add(new ExpiryPanel(ctx, this));
        panels.add(new ReportPanel(ctx, this));
        panels.add(new TransactionPanel(ctx, this));
        panels.add(new UserPanel(ctx, this));
        for (TabPanel panel : panels) {
            tabs.addTab(panel.getTabTitle(), panel);
        }
        tabs.setFont(Ui.BOLD);
        tabs.addChangeListener(e -> refreshCurrent());

        JPanel top = new JPanel(new BorderLayout());
        top.add(buildHeader(), BorderLayout.NORTH);
        top.add(buildAlertBar(), BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        refreshAlerts();
        refreshCurrent();
        setMinimumSize(new Dimension(1000, 640));
        setSize(1200, 760);
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Ui.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        JLabel system = new JLabel(AppConfig.SYSTEM_NAME);
        system.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        system.setForeground(Color.WHITE);
        JLabel hospital = new JLabel(AppConfig.HOSPITAL_NAME);
        hospital.setForeground(new Color(0xCCFBF1));
        names.add(system);
        names.add(hospital);

        User user = ctx.getCurrentUser();
        JLabel who = new JLabel("Hello, " + user.getName() + "  (" + user.getRole() + ")");
        who.setForeground(Color.WHITE);
        who.setFont(Ui.BOLD);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        right.setOpaque(false);
        right.add(who);
        right.add(Ui.button("Sign out", e -> logout()));

        header.add(names, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildAlertBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        bar.setBackground(Ui.ALERT_BG);
        alertLabel.setFont(Ui.BOLD);
        bar.add(alertLabel);
        return bar;
    }

    /** Called by a tab after it changes data: save, then update what is on screen. */
    public void dataChanged() {
        ctx.save();
        refreshAlerts();
        refreshCurrent();
    }

    private void refreshCurrent() {
        TabPanel current = (TabPanel) tabs.getSelectedComponent();
        if (current != null) {
            current.refresh();
        }
    }

    private void refreshAlerts() {
        InventoryService inventory = ctx.getInventoryService();
        int expired = inventory.getExpiredBatches().size();
        int near = inventory.getNearExpiryBatches().size();
        int low = inventory.getLowStockMedicines().size();
        if (expired + near + low == 0) {
            alertLabel.setText("All good! Nothing is expired or running low.");
            alertLabel.setForeground(Ui.OK);
        } else {
            alertLabel.setText("Needs attention:    " + expired + " already expired    |    " + near
                    + " will expire in the next " + AppConfig.NEAR_EXPIRY_DAYS + " days    |    " + low
                    + " running low or empty    (see the Stock and Expiring tabs)");
            alertLabel.setForeground(expired > 0 ? Ui.DANGER : Ui.WARNING);
        }
    }

    private void logout() {
        ctx.save();
        ctx.setCurrentUser(null);
        dispose();
        new LoginFrame(ctx).setVisible(true);
    }
}
