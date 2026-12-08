package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.model.Permission;
import medsys.model.User;
import medsys.report.DispensingReport;
import medsys.report.ExpiryReport;
import medsys.report.InventorySummaryReport;
import medsys.report.LowStockReport;
import medsys.report.Report;
import medsys.report.ReportExporter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Generate reports, show them on screen and save them as text files.
 */
public class ReportMenu extends Menu {

    public ReportMenu(AppContext ctx) {
        super(ctx, "REPORTS");
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "Inventory Summary Report",
            "Low Stock Report",
            "Expiry Monitoring Report",
            "Dispensing Report (by date range)",
            "Generate ALL reports and save them to files"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        User user = ctx.getCurrentUser();
        user.checkPermission(Permission.VIEW_REPORTS);

        switch (choice) {
            case 1:
                show(new InventorySummaryReport(ctx.getInventoryService(), user));
                break;
            case 2:
                show(new LowStockReport(ctx.getInventoryService(), user));
                break;
            case 3:
                show(new ExpiryReport(ctx.getInventoryService(), user));
                break;
            case 4: {
                LocalDate today = LocalDate.now();
                LocalDate from = ConsoleIO.readDateOrDefault("From date YYYY-MM-DD (ENTER = 30 days ago): ",
                        today.minusDays(30));
                LocalDate to = ConsoleIO.readDateOrDefault("To date   YYYY-MM-DD (ENTER = today)      : ", today);
                if (to.isBefore(from)) {
                    throw new IllegalArgumentException("The 'to' date cannot be earlier than the 'from' date.");
                }
                show(new DispensingReport(ctx.getDispensingService(), user, from, to));
                break;
            }
            case 5:
                saveAll(user);
                break;
            default:
                break;
        }
    }

    /** POLYMORPHISM: works with ANY kind of Report. */
    private void show(Report report) {
        System.out.println();
        System.out.print(report.generate());
        if (ConsoleIO.confirm("Save this report to a text file?")) {
            save(report);
        }
    }

    private void saveAll(User user) {
        List<Report> reports = new ArrayList<>();
        reports.add(new InventorySummaryReport(ctx.getInventoryService(), user));
        reports.add(new LowStockReport(ctx.getInventoryService(), user));
        reports.add(new ExpiryReport(ctx.getInventoryService(), user));
        reports.add(new DispensingReport(ctx.getDispensingService(), user, LocalDate.now().minusDays(30),
                LocalDate.now()));
        for (Report report : reports) {   // each one generates itself in its own way
            save(report);
        }
    }

    private void save(Report report) {
        try {
            ConsoleIO.success(report.getTitle() + " saved to " + ReportExporter.export(report));
        } catch (IOException e) {
            ConsoleIO.error("Could not save " + report.getTitle() + ": " + e.getMessage());
        }
    }
}
