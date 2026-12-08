package medsys.gui;

import medsys.AppConfig;
import medsys.Main;
import medsys.data.DataStore;
import medsys.data.PharmacyData;
import medsys.ui.AppContext;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the Swing (window) version of the system.
 *
 * It uses the same services and the same data file as the console
 * version (medsys.Main), so records made in one show up in the other.
 */
public class GuiMain {

    public static void main(String[] args) {
        useNimbusLook();
        DataStore store = new DataStore(AppConfig.DATA_FILE);
        PharmacyData data = Main.loadOrCreate(store);
        AppContext ctx = new AppContext(data, store);

        SwingUtilities.invokeLater(() -> new LoginFrame(ctx).setVisible(true));
    }

    private static void useNimbusLook() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.put("nimbusBase", Ui.PRIMARY_DARK);
                    UIManager.put("nimbusFocus", Ui.PRIMARY);
                    UIManager.put("nimbusSelectionBackground", Ui.PRIMARY);
                    UIManager.put("control", new java.awt.Color(0xF7F9F9));
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // Keep the default look if Nimbus is not available.
        }
    }
}
