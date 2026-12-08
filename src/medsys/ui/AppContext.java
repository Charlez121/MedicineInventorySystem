package medsys.ui;

import medsys.data.DataStore;
import medsys.data.PharmacyData;
import medsys.model.User;
import medsys.service.AuthService;
import medsys.service.DispensingService;
import medsys.service.InventoryService;
import medsys.service.PatientService;

import java.io.IOException;

/**
 * Everything a menu needs: the services, the logged-in user and saving.
 * One AppContext object is shared by all menus.
 */
public class AppContext {

    private final PharmacyData data;
    private final DataStore dataStore;
    private final AuthService authService;
    private final InventoryService inventoryService;
    private final PatientService patientService;
    private final DispensingService dispensingService;
    private User currentUser;

    public AppContext(PharmacyData data, DataStore dataStore) {
        this.data = data;
        this.dataStore = dataStore;
        this.authService = new AuthService(data);
        this.inventoryService = new InventoryService(data);
        this.patientService = new PatientService(data);
        this.dispensingService = new DispensingService(data);
    }

    /** Writes all data to the data file. Called after every change. */
    public void save() {
        try {
            dataStore.save(data);
        } catch (IOException e) {
            ConsoleIO.warning("Changes could not be saved to file: " + e.getMessage());
        }
    }

    public PharmacyData getData() {
        return data;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    public PatientService getPatientService() {
        return patientService;
    }

    public DispensingService getDispensingService() {
        return dispensingService;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
