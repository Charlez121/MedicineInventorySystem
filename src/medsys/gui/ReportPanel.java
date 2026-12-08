package medsys.gui;

import medsys.model.Permission;
import medsys.model.User;
import medsys.report.DispensingReport;
import medsys.report.ExpiryReport;
import medsys.report.InventorySummaryReport;
import medsys.report.LowStockReport;
import medsys.report.Report;
import medsys.report.ReportExporter;
import medsys.ui.AppContext;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tab 6 - Reports: generate any report, read it on screen and save it to a text file.
 */
public class ReportPanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private static final String INVENTORY = "All medicine and stock";
    private static final String LOW_STOCK = "Medicine running low";
    private static final String EXPIRY = "Expired and expiring medicine";
    private static final String DISPENSING = "Medicine given out (pick dates)";

    private final JComboBox<String> reportBox = new JComboBox<>(
            new String[] {INVENTORY, LOW_STOCK, EXPIRY, DISPENSING});
    private final JTextField fromField = new JTextField(9);
    private final JTextField toField = new JTextField(9);
    private final JLabel fromLabel = new JLabel("From:");
    private final JLabel toLabel = new JLabel("To:");
    private final JTextArea output = Ui.textArea("Pick a report from the list above, then press Show Report.");
    private Report current;

    public ReportPanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        fromField.setText(LocalDate.now().minusDays(30).toString());
        toField.setText(LocalDate.now().toString());
        reportBox.addActionListener(e -> updateDateFields());
        updateDateFields();

        add(Ui.header("Reports",
                "Pick a report and press Show Report. Press Save to keep a copy as a text file in the \"reports\" folder.",
                new JLabel("   "), reportBox, fromLabel, fromField, toLabel, toField,
                Ui.primaryButton("Show Report", e -> generate()),
                Ui.button("Save", e -> saveCurrent()),
                Ui.button("Save All Reports", e -> saveAll())), BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
    }

    @Override
    public String getTabTitle() {
        return "Reports";
    }

    @Override
    public void refresh() {
        // Reports are made on request, so there is nothing to reload.
    }

    private void updateDateFields() {
        boolean dated = DISPENSING.equals(reportBox.getSelectedItem());
        fromLabel.setVisible(dated);
        fromField.setVisible(dated);
        toLabel.setVisible(dated);
        toField.setVisible(dated);
        revalidate();
    }

    private void generate() {
        Ui.attempt(this, () -> {
            User user = user();
            user.checkPermission(Permission.VIEW_REPORTS);
            Object choice = reportBox.getSelectedItem();
            Report report;   // POLYMORPHISM: any kind of Report
            if (INVENTORY.equals(choice)) {
                report = new InventorySummaryReport(ctx.getInventoryService(), user);
            } else if (LOW_STOCK.equals(choice)) {
                report = new LowStockReport(ctx.getInventoryService(), user);
            } else if (EXPIRY.equals(choice)) {
                report = new ExpiryReport(ctx.getInventoryService(), user);
            } else {
                LocalDate from = Ui.parseDate(fromField.getText(), "From");
                LocalDate to = Ui.parseDate(toField.getText(), "To");
                if (to.isBefore(from)) {
                    throw new IllegalArgumentException("The \"To\" date must be the same as or after the \"From\" date.");
                }
                report = new DispensingReport(ctx.getDispensingService(), user, from, to);
            }
            current = report;
            output.setText(report.generate());
            output.setCaretPosition(0);
        });
    }

    private void saveCurrent() {
        if (current == null) {
            Ui.error(this, "No report yet", "Please press Show Report first, then Save.");
            return;
        }
        Ui.attempt(this, () -> Ui.info(this, "Saved! You can find the file here:\n" + ReportExporter.export(current)));
    }

    private void saveAll() {
        Ui.attempt(this, () -> {
            User user = user();
            user.checkPermission(Permission.VIEW_REPORTS);
            List<Report> reports = new ArrayList<>();
            reports.add(new InventorySummaryReport(ctx.getInventoryService(), user));
            reports.add(new LowStockReport(ctx.getInventoryService(), user));
            reports.add(new ExpiryReport(ctx.getInventoryService(), user));
            reports.add(new DispensingReport(ctx.getDispensingService(), user, LocalDate.now().minusDays(30),
                    LocalDate.now()));
            StringBuilder saved = new StringBuilder("Saved! You can find the files here:\n");
            for (Report report : reports) {
                saved.append(ReportExporter.export(report)).append('\n');
            }
            Ui.info(this, saved.toString());
        });
    }
}
