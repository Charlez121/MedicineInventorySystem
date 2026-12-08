package medsys.model;

/**
 * ENUM: the actions a user may be allowed to do.
 * Each user type returns its own set of permissions.
 */
public enum Permission {

    MANAGE_MEDICINES("add, edit or delete medicines"),
    RECEIVE_STOCK("add new stock"),
    DISPENSE("give out medicine"),
    DISPOSE_EXPIRED("throw away expired medicine"),
    MANAGE_PATIENTS("add or edit patients"),
    VIEW_REPORTS("make reports"),
    MANAGE_USERS("add user accounts");

    private final String description;

    Permission(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
