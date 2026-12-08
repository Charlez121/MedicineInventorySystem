package medsys.gui;

import medsys.model.Medicine;
import medsys.model.Permission;
import medsys.transaction.StockInTransaction;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;
import java.time.LocalDate;

/**
 * The "Receive Stock" form: records a delivery as a new batch of a medicine.
 */
public final class ReceiveStockForm {

    private ReceiveStockForm() {
    }

    /**
     * Opens the form. If a medicine is given it is picked already.
     * Returns true when stock was received.
     */
    public static boolean open(Component parent, AppContext ctx, Medicine preselected) throws Exception {
        ctx.getCurrentUser().checkPermission(Permission.RECEIVE_STOCK);

        JComboBox<Medicine> medicineBox = new JComboBox<>(
                ctx.getInventoryService().getAllMedicines().toArray(new Medicine[0]));
        if (preselected != null) {
            medicineBox.setSelectedItem(preselected);
        }
        medicineBox.setRenderer(MedicineRenderer.INSTANCE);
        JTextField lot = new JTextField(20);
        JTextField quantity = new JTextField();
        JTextField expiry = new JTextField(LocalDate.now().plusYears(2).toString());
        JTextField supplier = new JTextField();

        FormPanel form = new FormPanel();
        form.addRow("", Ui.hint("Fill this in when a new delivery of medicine arrives."));
        form.addRow("Medicine", medicineBox);
        form.addRow("How many arrived? *", quantity);
        form.addRow("Expiration date *", expiry);
        form.addRow("", Ui.hint("Year-month-day, like 2027-01-31"));
        form.addRow("Batch number", lot);
        form.addRow("", Ui.hint("Found on the box. Leave it empty and we will make one for you."));
        form.addRow("From (supplier)", supplier);

        return Ui.form(parent, "Add Stock", form, () -> {
            Medicine medicine = (Medicine) medicineBox.getSelectedItem();
            if (medicine == null) {
                throw new IllegalArgumentException("Please pick a medicine.");
            }
            int qty = Ui.parseInt(quantity.getText(), "How many arrived?", 1, 1000000);
            LocalDate expiryDate = Ui.parseDate(expiry.getText(), "Expiration date");
            StockInTransaction t = ctx.getInventoryService().receiveStock(ctx.getCurrentUser(), medicine.getId(),
                    lot.getText(), qty, expiryDate, supplier.getText().trim());
            Ui.info(parent, "Added " + t.getQuantity() + " " + medicine.getUnit() + "(s) of "
                    + medicine.getDisplayName() + ".\n\nBatch number: " + t.getBatchNumber() + "\nExpires on: "
                    + TextUtil.date(t.getExpirationDate()));
        });
    }
}
