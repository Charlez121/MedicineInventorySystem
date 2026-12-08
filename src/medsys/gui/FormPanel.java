package medsys.gui;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * A simple two-column form: a label on the left, an input on the right.
 */
public class FormPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private int nextRow = 0;

    public FormPanel() {
        super(new GridBagLayout());
        Ui.pad(this, 12);
    }

    /** Adds one "Label: [input]" line and returns the label (so it can be hidden or renamed). */
    public JLabel addRow(String label, JComponent input) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(Ui.BASE);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = nextRow;
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.LINE_START;
        c.gridx = 0;
        add(jLabel, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 4);
        add(input, c);

        nextRow++;
        return jLabel;
    }
}
