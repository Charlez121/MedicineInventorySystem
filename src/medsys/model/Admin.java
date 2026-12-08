package medsys.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * INHERITANCE: Admin IS-A User. The administrator (e.g. the chief pharmacist)
 * can do everything, including managing medicines and user accounts.
 */
public class Admin extends User {

    private static final long serialVersionUID = 1L;

    public Admin(String id, String name, String contactNumber, String username, String password) {
        super(id, name, contactNumber, username, password);
    }

    @Override
    public String getRole() {
        return "Administrator";
    }

    /** POLYMORPHISM: same method as Pharmacist, different result. */
    @Override
    public Set<Permission> getPermissions() {
        return EnumSet.allOf(Permission.class);
    }
}
