package medsys.gui;

import medsys.model.Admin;
import medsys.model.Permission;
import medsys.model.Pharmacist;
import medsys.model.User;
import medsys.service.AuthService;
import medsys.ui.AppContext;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/**
 * Tab 8 - User Accounts: view users, add a pharmacist or admin, change your own password.
 */
public class UserPanel extends TabPanel {

    private static final long serialVersionUID = 1L;

    private static final String PHARMACIST = "Pharmacist";
    private static final String ADMIN = "Administrator";

    private final AuthService auth;
    private final ListTableModel<User> model = new ListTableModel<User>()
            .column("Account No.", User::getId)
            .column("Name", User::getName)
            .column("Username", User::getUsername)
            .column("Job", User::getRole)
            .column("Phone", User::getContactNumber)
            .column("Can Do", u -> u.getPermissions().size() == Permission.values().length
                    ? "Everything" : "Some things only");

    public UserPanel(AppContext ctx, MainFrame frame) {
        super(ctx, frame);
        this.auth = ctx.getAuthService();
        add(Ui.header("Accounts",
                "The people who can sign in to this program. Only an Administrator can add new accounts."),
                BorderLayout.NORTH);
        add(new JScrollPane(Ui.table(model)), BorderLayout.CENTER);
        add(Ui.row(
                Ui.primaryButton("+ Add New Account", e -> addUser()),
                Ui.button("Change My Password", e -> changePassword())), BorderLayout.SOUTH);
    }

    @Override
    public String getTabTitle() {
        return "Accounts";
    }

    @Override
    public void refresh() {
        model.setRows(auth.getAllUsers());
    }

    private void addUser() {
        Ui.attempt(this, () -> {
            user().checkPermission(Permission.MANAGE_USERS);
            JComboBox<String> role = new JComboBox<>(new String[] {PHARMACIST, ADMIN});
            JTextField name = new JTextField(20);
            JTextField contact = new JTextField();
            JTextField username = new JTextField();
            JPasswordField password = new JPasswordField();
            JTextField license = new JTextField();

            FormPanel form = new FormPanel();
            form.addRow("", Ui.hint("Boxes marked * must be filled in."));
            form.addRow("Job", role);
            form.addRow("Full name *", name);
            form.addRow("Phone number", contact);
            form.addRow("Username *", username);
            form.addRow("Password * (6 or more letters)", password);
            JLabel licenseLabel = form.addRow("PRC license number *", license);
            role.addActionListener(e -> {
                boolean pharmacist = PHARMACIST.equals(role.getSelectedItem());
                licenseLabel.setVisible(pharmacist);
                license.setVisible(pharmacist);
            });

            Ui.form(this, "Add New Account", form, () -> {
                String userName = Ui.required(username.getText(), "Username");
                if (auth.isUsernameTaken(userName)) {
                    throw new IllegalArgumentException("The username \"" + userName + "\" is already used. Please pick another one.");
                }
                String fullName = Ui.required(name.getText(), "Full name");
                String pass = new String(password.getPassword());
                if (pass.length() < 6) {
                    throw new IllegalArgumentException("The password must have 6 or more letters or numbers.");
                }
                User newUser;   // POLYMORPHISM: Admin or Pharmacist, both are Users
                if (PHARMACIST.equals(role.getSelectedItem())) {
                    String lic = Ui.required(license.getText(), "PRC license number");
                    newUser = new Pharmacist(auth.generateUserId(), fullName, contact.getText().trim(), userName,
                            pass, lic);
                } else {
                    newUser = new Admin(auth.generateUserId(), fullName, contact.getText().trim(), userName, pass);
                }
                auth.registerUser(user(), newUser);
                dataChanged();
                Ui.info(this, "Added an account for " + newUser.getName() + " (" + newUser.getRole() + ").");
            });
        });
    }

    private void changePassword() {
        JPasswordField current = new JPasswordField(18);
        JPasswordField fresh = new JPasswordField();
        JPasswordField again = new JPasswordField();
        FormPanel form = new FormPanel();
        form.addRow("Your password now", current);
        form.addRow("New password (6 or more)", fresh);
        form.addRow("Type the new password again", again);

        Ui.form(this, "Change My Password", form, () -> {
            String newPassword = new String(fresh.getPassword());
            if (!newPassword.equals(new String(again.getPassword()))) {
                throw new IllegalArgumentException("The two new passwords are not the same. Please type them again.");
            }
            user().changePassword(new String(current.getPassword()), newPassword);
            dataChanged();
            Ui.info(this, "Your password has been changed.");
        });
    }
}
