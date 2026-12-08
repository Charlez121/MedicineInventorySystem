package medsys;

import java.time.format.DateTimeFormatter;

/**
 * System-wide settings kept in one place.
 * Change a value here (e.g. the hospital name) and the whole system follows.
 */
public final class AppConfig {

    public static final String SYSTEM_NAME = "Medicine Inventory and Dispensing System";
    public static final String HOSPITAL_NAME = "City General Hospital - Pharmacy Department";
    public static final String CURRENCY = "PHP";

    /** A batch is "near expiry" when it expires within this many days. */
    public static final int NEAR_EXPIRY_DAYS = 90;

    /** Where the system saves its data and its exported reports. */
    public static final String DATA_FILE = "data/pharmacy.dat";
    public static final String REPORTS_FOLDER = "reports";

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private AppConfig() {
        // Only constants here, so no objects of this class are ever needed.
    }
}
