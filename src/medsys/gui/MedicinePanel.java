package medsys.gui;

import medsys.model.Batch;
import medsys.model.Category;
import medsys.model.Medicine;
import medsys.model.Permission;
import medsys.service.InventoryService;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Tab 1 - Medicine Management: view, search, filter, add, update and delete medicines.
 */
public class MedicinePanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private final InventoryService inventory;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<Object> categoryBox = new JComboBox<>();
    private final JLabel countLabel = new JLabel();
    private final ListTableModel<Medicine> model = new ListTableModel<Medicine>()
            .column("Code", Medicine::getId)
            .column("Medicine", Medicine::getGenericName)
            .column("Brand", Medicine::getBrandName)
            .column("Dose", Medicine::getStrength)
            .column("Type", Medicine::getDosageForm)
            .column("Used for", Medicine::getCategory)
            .column("Needs Prescription", m -> Ui.yesNo(m.requiresPrescription()))
            .column("Price", Double.class, Medicine::getUnitPrice)
            .column("In Stock", Integer.class, Medicine::getAvailableStock)
            .column("Order More At", Integer.class, Medicine::getReorderLevel)
            .column("Stock", m -> Ui.stockText(m.getStockStatus()))
            .column("Expires First On", m -> m.getNearestExpiry() == null ? "-" : TextUtil.date(m.getNearestExpiry()));
    private final JTable table = Ui.table(model);

    public MedicinePanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        this.inventory = ctx.getInventoryService();

        categoryBox.addItem("Show all");
        for (Category category : Category.values()) {
            categoryBox.addItem(category);
        }
        categoryBox.addActionListener(e -> refresh());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        add(Ui.header("Medicines",
                "All medicines in the pharmacy. Type a name to search. Double-click a medicine to see more about it.",
                new JLabel("   Search:"), searchField, new JLabel("  Used for:"), categoryBox, countLabel),
                BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Ui.row(
                Ui.primaryButton("+ Add New Medicine", e -> addMedicine()),
                Ui.button("Edit", e -> updateMedicine()),
                Ui.button("Delete", e -> deleteMedicine()),
                Ui.button("See More Info", e -> showDetails()),
                Ui.hint("   Click a medicine in the list first, then press a button.")), BorderLayout.SOUTH);
        Ui.onDoubleClick(table, this::showDetails);
    }

    @Override
    public String getTabTitle() {
        return "Medicines";
    }

    @Override
    public void refresh() {
        List<Medicine> list;
        Object category = categoryBox.getSelectedItem();
        if (category instanceof Category) {
            list = inventory.searchMedicines((Category) category);
        } else {
            list = inventory.getAllMedicines();
        }
        String key = searchField.getText().trim().toLowerCase();
        if (!key.isEmpty()) {
            list.retainAll(inventory.searchMedicines(key));
        }
        model.setRows(list);
        countLabel.setText("   Showing " + list.size() + " medicine(s)");
    }

    private Medicine selectedOrWarn() {
        Medicine medicine = Ui.selected(table, model);
        if (medicine == null) {
            Ui.error(this, "Pick a medicine", "Please click a medicine in the list first.");
        }
        return medicine;
    }

    private void addMedicine() {
        Ui.attempt(this, () -> {
            user().checkPermission(Permission.MANAGE_MEDICINES);   // stop early, like the console version
            MedicineForm form = new MedicineForm();
            Ui.form(this, "Add a New Medicine", form, () -> {
                Medicine medicine = form.build(inventory);   // checks the input, then gets a new ID
                inventory.addMedicine(user(), medicine);
                dataChanged();
                if (Ui.confirm(this, "Added " + medicine.getDisplayName() + " (code " + medicine.getId()
                        + ").\n\nIt has no stock yet. Do you want to add stock now?")) {
                    ReceiveStockForm.open(this, ctx, medicine);
                    dataChanged();
                }
            });
        });
    }

    private void updateMedicine() {
        Medicine medicine = selectedOrWarn();
        if (medicine == null) {
            return;
        }
        Ui.attempt(this, () -> {
            user().checkPermission(Permission.MANAGE_MEDICINES);
            JTextField brand = new JTextField(medicine.getBrandName(), 20);
            JTextField price = new JTextField(String.valueOf(medicine.getUnitPrice()));
            JTextField reorder = new JTextField(String.valueOf(medicine.getReorderLevel()));
            JCheckBox rx = new JCheckBox("Needs a doctor's prescription", medicine.requiresPrescription());
            rx.setEnabled(!medicine.isPrescriptionFixed());

            FormPanel form = new FormPanel();
            form.addRow("Medicine", new JLabel(medicine.getId() + " - " + medicine.getGenericName() + " "
                    + medicine.getStrength()));
            form.addRow("Brand name", brand);
            form.addRow("Price for one (PHP)", price);
            form.addRow("Order more when stock is at", reorder);
            form.addRow("", rx);

            Ui.form(this, "Edit Medicine", form, () -> {
                inventory.updateMedicine(user(), medicine, brand.getText().trim(),
                        Ui.parseDouble(price.getText(), "Price", 0.01),
                        Ui.parseInt(reorder.getText(), "Order more when stock is at", 0, 1000000),
                        rx.isSelected());
                dataChanged();
            });
        });
    }

    private void deleteMedicine() {
        Medicine medicine = selectedOrWarn();
        if (medicine == null) {
            return;
        }
        Ui.attempt(this, () -> {
            user().checkPermission(Permission.MANAGE_MEDICINES);
            if (Ui.confirm(this, "Delete " + medicine.getDisplayName() + "?\nThis cannot be undone.")) {
                inventory.removeMedicine(user(), medicine.getId());
                dataChanged();
                Ui.info(this, "Medicine deleted.");
            }
        });
    }

    private void showDetails() {
        Medicine m = selectedOrWarn();
        if (m == null) {
            return;
        }
        StringBuilder out = new StringBuilder();
        out.append(m.getId()).append(" - ").append(m.getDisplayName()).append("\n\n");
        field(out, "Type", m.getDosageForm());
        field(out, "About", m.getFormDetails());
        field(out, "Used for", m.getCategory().getLabel());
        field(out, "Prescription", m.requiresPrescription() ? "Yes, a doctor's prescription is needed" : "Not needed");
        field(out, "Price", TextUtil.money(m.getUnitPrice()) + " per " + m.getUnit());
        field(out, "Can be given", m.getAvailableStock() + " " + m.getUnit() + "(s)");
        field(out, "Expired", m.getExpiredStock() + " " + m.getUnit() + "(s)");
        field(out, "Order more at", String.valueOf(m.getReorderLevel()));
        field(out, "Stock", Ui.stockText(m.getStockStatus()));
        field(out, "Total cost", TextUtil.money(m.getStockValue()));
        field(out, "How to store", m.getStorageInstructions());
        out.append("\nDELIVERIES (batches), the one that expires first is on top\n");
        out.append(String.format("%-12s %8s %12s %10s  %-12s %s%n", "Batch No.", "Left", "Expires", "Days left",
                "Status", "From"));
        out.append(TextUtil.repeat('-', 80)).append('\n');
        if (m.getBatches().isEmpty()) {
            out.append("(no stock yet)\n");
        }
        for (Batch b : m.getBatches()) {
            out.append(String.format("%-12s %8d %12s %10d  %-12s %s%n", b.getBatchNumber(), b.getQuantity(),
                    TextUtil.date(b.getExpirationDate()), b.getDaysUntilExpiry(), Ui.expiryText(b.getExpiryStatus()),
                    b.getSupplier()));
        }
        Ui.showText(this, "Medicine Info", out.toString());
    }

    private static void field(StringBuilder out, String name, String value) {
        out.append(String.format("%-16s: %s%n", name, value));
    }
}
