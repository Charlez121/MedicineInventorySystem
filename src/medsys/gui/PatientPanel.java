package medsys.gui;

import medsys.model.Patient;
import medsys.service.PatientService;
import medsys.transaction.DispenseTransaction;
import medsys.ui.AppContext;
import medsys.util.TextUtil;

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
 * Tab 4 - Patient Records: register, search, update and view medication history.
 */
public class PatientPanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private final PatientService patients;
    private final JTextField searchField = new JTextField(18);
    private final ListTableModel<Patient> model = new ListTableModel<Patient>()
            .column("Patient No.", Patient::getId)
            .column("Name", Patient::getName)
            .column("Age", Integer.class, Patient::getAge)
            .column("Sex", Patient::getSex)
            .column("Room", Patient::getWard)
            .column("Phone", Patient::getContactNumber);
    private final JTable table = Ui.table(model);

    public PatientPanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        this.patients = ctx.getPatientService();

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        add(Ui.header("Patients",
                "Everyone who can get medicine. Double-click a patient to see the medicine they were given.",
                new JLabel("   Search name:"), searchField), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Ui.row(
                Ui.primaryButton("+ Add New Patient", e -> register()),
                Ui.button("Edit Room / Phone", e -> update()),
                Ui.button("Medicine Given", e -> history()),
                Ui.hint("   Click a patient in the list first, then press a button.")), BorderLayout.SOUTH);
        Ui.onDoubleClick(table, this::history);
    }

    @Override
    public String getTabTitle() {
        return "Patients";
    }

    @Override
    public void refresh() {
        String key = searchField.getText().trim();
        model.setRows(key.isEmpty() ? patients.getAllPatients() : patients.searchPatients(key));
    }

    private Patient selectedOrWarn() {
        Patient patient = Ui.selected(table, model);
        if (patient == null) {
            Ui.error(this, "Pick a patient", "Please click a patient in the list first.");
        }
        return patient;
    }

    private void register() {
        JTextField name = new JTextField(22);
        JTextField age = new JTextField();
        JComboBox<String> sex = new JComboBox<>(new String[] {"Male", "Female"});
        JTextField ward = new JTextField();
        JTextField contact = new JTextField();

        FormPanel form = new FormPanel();
        form.addRow("", Ui.hint("Boxes marked * must be filled in."));
        form.addRow("Full name *", name);
        form.addRow("Age *", age);
        form.addRow("Sex", sex);
        form.addRow("Room", ward);
        form.addRow("", Ui.hint("Leave empty if the patient is not staying in the hospital."));
        form.addRow("Phone number", contact);

        Ui.form(this, "Add New Patient", form, () -> {
            Patient patient = patients.registerPatient(user(),
                    Ui.required(name.getText(), "Full name"),
                    Ui.parseInt(age.getText(), "Age", 0, 130),
                    sex.getSelectedIndex() == 0 ? "M" : "F",
                    ward.getText().trim(),
                    contact.getText().trim());
            dataChanged();
            Ui.info(this, "Added " + patient.getName() + ". Patient number: " + patient.getId());
        });
    }

    private void update() {
        Patient patient = selectedOrWarn();
        if (patient == null) {
            return;
        }
        JTextField ward = new JTextField(patient.getWard(), 22);
        JTextField contact = new JTextField(patient.getContactNumber());
        FormPanel form = new FormPanel();
        form.addRow("Patient", new JLabel(patient.getId() + " - " + patient.getName()));
        form.addRow("Room", ward);
        form.addRow("Phone number", contact);

        Ui.form(this, "Edit Patient", form, () -> {
            patients.updatePatient(user(), patient, ward.getText().trim(), contact.getText().trim());
            dataChanged();
        });
    }

    private void history() {
        Patient patient = selectedOrWarn();
        if (patient == null) {
            return;
        }
        List<DispenseTransaction> records = patients.getMedicationHistory(patient);
        StringBuilder out = new StringBuilder();
        out.append("MEDICINE GIVEN TO ").append(patient.getName()).append(" - ").append(patient.getId())
                .append(" (").append(patient.getAge()).append("/").append(patient.getSex()).append(", ")
                .append(patient.getWard()).append(")\n\n");
        String row = "%-16s %-32s %8s %12s  %s%n";
        out.append(String.format(row, "When", "Medicine", "How Many", "Price", "Doctor"));
        out.append(TextUtil.repeat('-', 96)).append('\n');
        double total = 0;
        for (DispenseTransaction t : records) {
            out.append(String.format(row, TextUtil.dateTime(t.getTimestamp()),
                    TextUtil.fit(t.getMedicine().getDisplayName(), 32), t.getQuantity(),
                    TextUtil.money(t.getTotalAmount()), t.getPrescribedBy()));
            total += t.getTotalAmount();
        }
        if (records.isEmpty()) {
            out.append("(this patient has not been given any medicine yet)\n");
        }
        out.append(TextUtil.repeat('-', 96)).append('\n');
        out.append(records.size()).append(" time(s), total price ").append(TextUtil.money(total)).append('\n');
        Ui.showText(this, "Medicine Given", out.toString());
    }
}
