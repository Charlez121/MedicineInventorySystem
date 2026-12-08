package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.model.Admin;
import medsys.model.Permission;
import medsys.model.Pharmacist;
import medsys.model.User;
import medsys.service.AuthService;

/**
 * Manage login accounts (Admin) and change your own password (everyone).
 */
public class UserMenu extends Menu {

    private final AuthService auth;

    public UserMenu(AppContext ctx) {
        super(ctx, "USER ACCOUNTS");
        this.auth = ctx.getAuthService();
    }

    @Override
    protected String[] getOptions() {
        return new String[] {
            "View all user accounts (Admin)",
            "Add pharmacist account (Admin)",
            "Add administrator account (Admin)",
            "Change my password"
        };
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        User user = ctx.getCurrentUser();
        switch (choice) {
            case 1:
                user.checkPermission(Permission.MANAGE_USERS);
                Display.userTable(auth.getAllUsers());
                break;
            case 2:
            case 3:
                addUser(user, choice == 2);
                break;
            case 4:
                changePassword(user);
                break;
            default:
                break;
        }
    }

    private void addUser(User actor, boolean pharmacist) throws PharmacyException {
        actor.checkPermission(Permission.MANAGE_USERS);
        ConsoleIO.subtitle(pharmacist ? "ADD PHARMACIST ACCOUNT" : "ADD ADMINISTRATOR ACCOUNT");

        String name = ConsoleIO.readRequired("Full name      : ");
        String contact = ConsoleIO.readLine("Contact number : ");
        String username;
        while (true) {
            username = ConsoleIO.readRequired("Username       : ");
            if (!auth.isUsernameTaken(username)) {
                break;
            }
            ConsoleIO.error("That username is already taken.");
        }
        String password = ConsoleIO.readRequired("Password (min. 6 characters): ");

        User newUser;   // POLYMORPHISM: either subclass can be stored in a User variable
        if (pharmacist) {
            String license = ConsoleIO.readRequired("PRC license no.: ");
            newUser = new Pharmacist(auth.generateUserId(), name, contact, username, password, license);
        } else {
            newUser = new Admin(auth.generateUserId(), name, contact, username, password);
        }
        auth.registerUser(actor, newUser);
        ctx.save();
        ConsoleIO.success(newUser.getRole() + " account '" + newUser.getUsername() + "' created ("
                + newUser.getId() + ").");
    }

    private void changePassword(User user) {
        String current = ConsoleIO.readRequired("Current password : ");
        String newPassword = ConsoleIO.readRequired("New password     : ");
        String again = ConsoleIO.readRequired("Repeat new password: ");
        if (!newPassword.equals(again)) {
            ConsoleIO.error("The new passwords do not match. Password not changed.");
            return;
        }
        user.changePassword(current, newPassword);   // throws IllegalArgumentException if wrong
        ctx.save();
        ConsoleIO.success("Password changed.");
    }
}
