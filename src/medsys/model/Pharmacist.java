package medsys.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * INHERITANCE: Pharmacist IS-A User. Pharmacists handle the daily work
 * (receiving stock, dispensing, disposal, reports) but cannot change the
 * medicine list or manage user accounts.
 */
public class Pharmacist extends User {

    private static final long serialVersionUID = 1L;

    private String licenseNumber;

    public Pharmacist(String id, String name, String contactNumber, String username, String password,
                      String licenseNumber) {
        super(id, name, contactNumber, username, password);
        setLicenseNumber(licenseNumber);
    }

    @Override
    public String getRole() {
        return "Pharmacist";
    }

    /** POLYMORPHISM: same method as Admin, different result. */
    @Override
    public Set<Permission> getPermissions() {
        return EnumSet.of(Permission.RECEIVE_STOCK, Permission.DISPENSE, Permission.DISPOSE_EXPIRED,
                Permission.MANAGE_PATIENTS, Permission.VIEW_REPORTS);
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("A pharmacist must have a license number.");
        }
        this.licenseNumber = licenseNumber.trim().toUpperCase();
    }
}
