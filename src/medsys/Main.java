package medsys;

import medsys.data.DataStore;
import medsys.data.PharmacyData;
import medsys.data.SampleData;
import medsys.ui.AppContext;
import medsys.ui.LoginScreen;

import java.io.IOException;

/**
 * Medicine Inventory and Dispensing System - program entry point.
 *
 * Loads the saved data (or creates sample data on the first run),
 * then shows the login screen.
 */
public class Main {

    public static void main(String[] args) {
        DataStore store = new DataStore(AppConfig.DATA_FILE);
        PharmacyData data = loadOrCreate(store);

        AppContext ctx = new AppContext(data, store);
        new LoginScreen(ctx).run();

        ctx.save();
        System.out.println();
        System.out.println("All data saved. Thank you for using the " + AppConfig.SYSTEM_NAME + ". Goodbye!");
    }

    /** Also used by the Swing GUI (medsys.gui.GuiMain), so both versions share the same data file. */
    public static PharmacyData loadOrCreate(DataStore store) {
        if (store.exists()) {
            try {
                PharmacyData data = store.load();
                System.out.println("Data loaded from " + store.getPath());
                return data;
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.out.println("[WARNING] The saved data could not be read (" + e.getMessage()
                        + "). Starting again with sample data.");
            }
        }
        PharmacyData data = SampleData.create();
        try {
            store.save(data);
        } catch (IOException e) {
            System.out.println("[WARNING] Could not create the data file: " + e.getMessage());
        }
        System.out.println("First run: sample data created and saved to " + store.getPath());
        return data;
    }
}
