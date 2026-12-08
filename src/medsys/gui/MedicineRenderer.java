package medsys.gui;

import medsys.model.Medicine;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;

/**
 * Shows a medicine in a drop-down list as "Paracetamol 500 mg (Tablet) - 120 left".
 */
public class MedicineRenderer extends DefaultListCellRenderer {

    private static final long serialVersionUID = 1L;

    public static final MedicineRenderer INSTANCE = new MedicineRenderer();

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                                                  boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof Medicine) {
            Medicine m = (Medicine) value;
            setText(m.getDisplayName() + " (" + m.getDosageForm() + ") - "
                    + m.getAvailableStock() + " left" + (m.requiresPrescription() ? " - needs prescription" : ""));
        }
        return this;
    }
}
