package medsys.model;

import medsys.exception.UnauthorizedException;

import java.util.Set;

/**
 * ABSTRACT CLASS + INHERITANCE: a User IS-A Person who can log in.
 * Admin and Pharmacist extend this class and decide their own permissions.
 *
 * ENCAPSULATION: the password has no getter. Other classes can only ask
 * "is this the right password?" through authenticate().
 */
public abstract class User extends Person {

    private static final long serialVersionUID = 1L;

    private final String username;
    private String password;

    protected User(String id, String name, String contactNumber, String username, String password) {
        super(id, name, contactNumber);
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        this.username = username.trim().toLowerCase();
        setPassword(password);
    }

    /** ABSTRACTION: each subclass lists what it is allowed to do. */
    public abstract Set<Permission> getPermissions();

    public String getUsername() {
        return username;
    }

    public boolean authenticate(String passwordAttempt) {
        return password.equals(passwordAttempt);
    }

    public void changePassword(String currentPassword, String newPassword) {
        if (!authenticate(currentPassword)) {
            throw new IllegalArgumentException("Your current password is wrong.");
        }
        setPassword(newPassword);
    }

    private void setPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("The password must have 6 or more letters or numbers.");
        }
        this.password = password;
    }

    public boolean hasPermission(Permission permission) {
        return getPermissions().contains(permission);
    }

    /** Throws an exception when this user is not allowed to do the action. */
    public void checkPermission(Permission permission) throws UnauthorizedException {
        if (!hasPermission(permission)) {
            throw new UnauthorizedException("Sorry, a " + getRole() + " account cannot "
                    + permission.getDescription() + ". Please ask an Administrator.");
        }
    }
}
