package medsys.gui;

import medsys.AppConfig;
import medsys.model.Medicine;
import medsys.model.Patient;
import medsys.model.StockStatus;
import medsys.transaction.DispenseTransaction;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ButtonGroup;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tab 3 - Dispense Medicine: give medicine to a patient (FEFO), print a slip,
 * and view today's or all dispensing records.
 */
public class DispensePanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Patient> patientBox = new JComboBox<>();
    private final JComboBox<Medicine> medicineBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField(8);
    private final JTextField prescribedByField = new JTextField(18);
    private final JLabel rxLabel = new JLabel(" ");
    private final JToggleButton todayButton = new JToggleButton("Today only", true);
    private final JToggleButton allButton = new JToggleButton("All days");
    private final ListTableModel<DispenseTransaction> model = new ListTableModel<DispenseTransaction>()
            .column("Record No.", DispenseTransaction::getId)
            .column("When", t -> TextUtil.dateTime(t.getTimestamp()))
            .column("Patient", t -> t.getPatient().getName())
            .column("Medicine", t -> t.getMedicine().getDisplayName())
            .column("How Many", Integer.class, DispenseTransaction::getQuantity)
            .column("Total Price", Double.class, DispenseTransaction::getTotalAmount)
            .column("Doctor", DispenseTransaction::getPrescribedBy)
            .column("Taken From Batch", DispenseTransaction::getBatchesUsedText)
            .column("Given By", DispenseTransaction::getPerformedBy);
    private final JTable table = Ui.table(model);

    public DispensePanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);

        patientBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Patient) {
                    Patient p = (Patient) value;
                    setText(p.getName() + " (" + p.getWard() + ")");
                }
                return this;
            }
        });
        medicineBox.setRenderer(MedicineRenderer.INSTANCE);
        medicineBox.addActionListener(e -> updateRxHint());

        FormPanel form = new FormPanel();
        form.addRow("1. Patient", patientBox);
        form.addRow("2. Medicine", medicineBox);
        form.addRow("3. How many?", quantityField);
        form.addRow("4. Doctor's name", prescribedByField);
        form.addRow("", rxLabel);
        form.addRow("", Ui.primaryButton("Give Medicine", e -> dispense()));

        // Keep the drop-downs from growing to the width of their longest entry.
        patientBox.setPreferredSize(new Dimension(300, 26));
        medicineBox.setPreferredSize(new Dimension(300, 26));

        JLabel fefo = new JLabel("<html><div style='width:280px;color:gray'>The medicine that will expire "
                + "first is given out first. Expired medicine is never given out. Only medicines that still "
                + "have stock are in the list.</div></html>");
        Ui.pad(fefo, 12);
        JPanel formAndNote = new JPanel(new BorderLayout());
        formAndNote.add(form, BorderLayout.NORTH);
        formAndNote.add(fefo, BorderLayout.CENTER);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Give medicine to a patient"));
        left.add(formAndNote, BorderLayout.NORTH);

        ButtonGroup group = new ButtonGroup();
        group.add(todayButton);
        group.add(allButton);
        todayButton.addActionListener(e -> refreshRecords());
        allButton.addActionListener(e -> refreshRecords());

        JPanel right = new JPanel(new BorderLayout());
        right.add(Ui.row(new JLabel("Medicine given out:"), todayButton, allButton,
                Ui.button("Show Receipt", e -> showSelectedSlip())), BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        Ui.onDoubleClick(table, this::showSelectedSlip);

        add(Ui.header("Give Medicine",
                "Fill in the boxes on the left and press Give Medicine. Double-click a row on the right to see its receipt."),
                BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    @Override
    public String getTabTitle() {
        return "Give Medicine";
    }

    @Override
    public void refresh() {
        Object patient = patientBox.getSelectedItem();
        patientBox.removeAllItems();
        for (Patient p : ctx.getPatientService().getAllPatients()) {
            patientBox.addItem(p);
        }
        if (patient != null) {
            patientBox.setSelectedItem(patient);
        }

        Object medicine = medicineBox.getSelectedItem();
        medicineBox.removeAllItems();
        for (Medicine m : ctx.getInventoryService().getAvailableMedicines()) {
            medicineBox.addItem(m);
        }
        if (medicine != null) {
            medicineBox.setSelectedItem(medicine);
        }
        updateRxHint();
        refreshRecords();
    }

    private void refreshRecords() {
        List<DispenseTransaction> records = todayButton.isSelected()
                ? ctx.getDispensingService().getDispenseRecords(LocalDate.now(), LocalDate.now())
                : ctx.getDispensingService().getDispenseRecords();
        records = new ArrayList<>(records);
        Collections.reverse(records);   // newest first
        model.setRows(records);
    }

    private void updateRxHint() {
        Medicine m = (Medicine) medicineBox.getSelectedItem();
        if (m != null && m.requiresPrescription()) {
            rxLabel.setText("This medicine needs a prescription. Type the doctor's name.");
            rxLabel.setForeground(Ui.DANGER);
        } else {
            rxLabel.setText("No prescription needed. The doctor's name is optional.");
            rxLabel.setForeground(Ui.OK);
        }
    }

    private void dispense() {
        Ui.attempt(this, () -> {
            Patient patient = (Patient) patientBox.getSelectedItem();
            Medicine medicine = (Medicine) medicineBox.getSelectedItem();
            if (patient == null) {
                throw new IllegalArgumentException("Please pick a patient. If the patient is new, add them first in the Patients tab.");
            }
            if (medicine == null) {
                throw new IllegalArgumentException("There is no medicine with stock left to give.");
            }
            int quantity = Ui.parseInt(quantityField.getText(), "How many?", 1, 1000000);
            String doctor = prescribedByField.getText().trim();

            DispenseTransaction record = ctx.getDispensingService().dispense(user(), patient.getId(),
                    medicine.getId(), quantity, doctor);   // the service rejects a blank name for Rx medicines
            dataChanged();
            quantityField.setText("");
            prescribedByField.setText("");
            Ui.showText(this, "Receipt", slip(record));

            if (medicine.getStockStatus() != StockStatus.IN_STOCK) {
                Ui.error(this, "Running low", medicine.getStockStatus() == StockStatus.OUT_OF_STOCK
                        ? medicine.getGenericName() + " has none left. Please order more."
                        : medicine.getGenericName() + " is running low. Only " + medicine.getAvailableStock()
                                + " left. Please order more soon.");
            }
        });
    }

    private void showSelectedSlip() {
        DispenseTransaction record = Ui.selected(table, model);
        if (record == null) {
            Ui.error(this, "Pick a row", "Please click a row in the list first.");
            return;
        }
        Ui.showText(this, "Receipt", slip(record));
    }

    private static String slip(DispenseTransaction t) {
        Medicine m = t.getMedicine();
        Patient p = t.getPatient();
        StringBuilder out = new StringBuilder();
        out.append(AppConfig.HOSPITAL_NAME).append("\n");
        out.append("MEDICINE RECEIPT\n");
        out.append(TextUtil.repeat('=', 64)).append("\n");
        line(out, "Record No.", t.getId());
        line(out, "When", TextUtil.dateTime(t.getTimestamp()));
        line(out, "Patient", p.getName() + " (" + p.getWard() + ")");
        line(out, "Medicine", m.getDisplayName() + " - " + m.getDosageForm());
        line(out, "How many", t.getQuantity() + " " + m.getUnit() + "(s)");
        line(out, "From batch", t.getBatchesUsedText());
        line(out, "Price for one", TextUtil.money(t.getUnitPrice()));
        line(out, "TOTAL", TextUtil.money(t.getTotalAmount()));
        line(out, "Doctor", t.getPrescribedBy());
        line(out, "Given by", t.getPerformedBy());
        line(out, "How to store", m.getStorageInstructions());
        out.append(TextUtil.repeat('=', 64)).append("\n");
        return out.toString();
    }

    private static void line(StringBuilder out, String name, String value) {
        out.append(String.format("%-15s: %s%n", name, value));
    }
}
