package medsys.gui;

import medsys.model.Category;
import medsys.model.Injectable;
import medsys.model.LiquidMedicine;
import medsys.model.Medicine;
import medsys.model.OralSolid;
import medsys.model.TopicalMedicine;
import medsys.service.InventoryService;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

/**
 * The "Add New Medicine" form. The fields at the bottom change with the
 * type of medicine, and build() creates the matching subclass of Medicine.
 */
public class MedicineForm extends FormPanel {

    private static final long serialVersionUID = 1L;

    private static final String ORAL = "Tablet or Capsule";
    private static final String LIQUID = "Syrup or Drops (liquid you drink)";
    private static final String INJECTION = "Injection (vial)";
    private static final String TOPICAL = "Ointment, Cream or Gel (for the skin)";

    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {ORAL, LIQUID, INJECTION, TOPICAL});
    private final JTextField genericName = new JTextField(22);
    private final JTextField brandName = new JTextField();
    private final JTextField strength = new JTextField();
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());
    private final JTextField price = new JTextField();
    private final JTextField reorderLevel = new JTextField("50");
    private final JComboBox<String> formBox = new JComboBox<>();
    private final JTextField size = new JTextField();
    private final JCheckBox rx = new JCheckBox("Needs a doctor's prescription");
    private final JCheckBox refrigerated = new JCheckBox("Keep in the fridge");
    private final JLabel formLabel;
    private final JLabel sizeLabel;

    public MedicineForm() {
        addRow("", Ui.hint("Boxes marked * must be filled in."));
        addRow("What kind is it?", typeBox);
        addRow("Medicine name *", genericName);
        addRow("Brand name", brandName);
        addRow("Dose * (like 500 mg)", strength);
        addRow("Used for", categoryBox);
        addRow("Price for one (PHP) *", price);
        addRow("Order more when stock is at *", reorderLevel);
        formLabel = addRow("Form", formBox);
        sizeLabel = addRow("Size", size);
        addRow("", rx);
        addRow("", refrigerated);
        typeBox.addActionListener(e -> updateTypeFields());
        updateTypeFields();
    }

    /** Shows only the fields that fit the chosen type of medicine. */
    private void updateTypeFields() {
        String type = (String) typeBox.getSelectedItem();
        formBox.removeAllItems();
        boolean injection = INJECTION.equals(type);
        if (ORAL.equals(type)) {
            addForms("Tablet", "Capsule");
        } else if (LIQUID.equals(type)) {
            addForms("Syrup", "Suspension", "Drops");
            sizeLabel.setText("mL in one bottle *");
        } else if (TOPICAL.equals(type)) {
            addForms("Ointment", "Cream", "Gel");
            sizeLabel.setText("Grams in one tube *");
        }
        boolean hasSize = LIQUID.equals(type) || TOPICAL.equals(type);
        formLabel.setVisible(!injection);
        formBox.setVisible(!injection);
        sizeLabel.setVisible(hasSize);
        size.setVisible(hasSize);
        refrigerated.setVisible(injection);
        // Injections are always prescription-only.
        rx.setEnabled(!injection);
        if (injection) {
            rx.setSelected(true);
        }
        revalidate();
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.pack();
        }
    }

    private void addForms(String... forms) {
        for (String form : forms) {
            formBox.addItem(form);
        }
    }

    /**
     * Checks the input and creates the right kind of Medicine.
     * POLYMORPHISM: the result is a Medicine, the object is a subclass.
     */
    public Medicine build(InventoryService inventory) {
        String generic = Ui.required(genericName.getText(), "Medicine name");
        String brand = brandName.getText().trim();
        String str = Ui.required(strength.getText(), "Dose");
        Category category = (Category) categoryBox.getSelectedItem();
        double unitPrice = Ui.parseDouble(price.getText(), "Price", 0.01);
        int reorder = Ui.parseInt(reorderLevel.getText(), "Order more when stock is at", 0, 1000000);
        String form = (String) formBox.getSelectedItem();
        String type = (String) typeBox.getSelectedItem();

        if (LIQUID.equals(type)) {
            int volume = Ui.parseInt(size.getText(), "mL in one bottle", 1, 5000);
            return new LiquidMedicine(inventory.generateMedicineId(), generic, brand, str, category, unitPrice,
                    reorder, rx.isSelected(), form, volume);
        }
        if (TOPICAL.equals(type)) {
            int grams = Ui.parseInt(size.getText(), "Grams in one tube", 1, 1000);
            return new TopicalMedicine(inventory.generateMedicineId(), generic, brand, str, category, unitPrice,
                    reorder, rx.isSelected(), form, grams);
        }
        if (INJECTION.equals(type)) {
            return new Injectable(inventory.generateMedicineId(), generic, brand, str, category, unitPrice,
                    reorder, refrigerated.isSelected());
        }
        return new OralSolid(inventory.generateMedicineId(), generic, brand, str, category, unitPrice, reorder,
                rx.isSelected(), form);
    }
}
