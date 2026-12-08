package medsys.ui;

import medsys.AppConfig;
import medsys.exception.PharmacyException;
import medsys.model.User;

/**
 * The first screen: log in, read about the system, or exit.
 */
public class LoginScreen extends Menu {

    public LoginScreen(AppContext ctx) {
        super(ctx, AppConfig.SYSTEM_NAME.toUpperCase());
    }

    @Override
    protected String[] getOptions() {
        return new String[] {"Login", "About this system"};
    }

    @Override
    protected String getExitLabel() {
        return "Exit";
    }

    @Override
    protected void showBanner() {
        ConsoleIO.info(AppConfig.HOSPITAL_NAME);
        ConsoleIO.info("Demo accounts:  admin / admin123 (Administrator)   pharma / pharma123 (Pharmacist)");
        System.out.println();
    }

    @Override
    protected void handleOption(int choice) throws PharmacyException {
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                about();
                break;
            default:
                break;
        }
    }

    private void login() throws PharmacyException {
        ConsoleIO.subtitle("LOGIN");
        String username = ConsoleIO.readRequired("Username: ");
        String password = ConsoleIO.readRequired("Password: ");
        User user = ctx.getAuthService().login(username, password);   // throws if wrong

        ctx.setCurrentUser(user);
        ConsoleIO.success("Welcome, " + user.getName() + "! You are logged in as " + user.getRole() + ".");
        open(new MainMenu(ctx));

        ctx.setCurrentUser(null);
        ctx.save();
        ConsoleIO.success("You have been logged out.");
    }

    private void about() {
        ConsoleIO.subtitle("ABOUT");
        ConsoleIO.info(AppConfig.SYSTEM_NAME);
        ConsoleIO.info("An object-oriented information system for a hospital pharmacy that:");
        ConsoleIO.info("  - tracks medicine stocks per batch (lot number, quantity, expiry date)");
        ConsoleIO.info("  - records medicine dispensing to patients (FEFO: first-expiry, first-out)");
        ConsoleIO.info("  - monitors expiration dates and disposes expired stock");
        ConsoleIO.info("  - generates inventory, low stock, expiry and dispensing reports");
        ConsoleIO.info("");
        ConsoleIO.info("Data file : " + AppConfig.DATA_FILE + "   (delete it to restore the sample data)");
        ConsoleIO.info("Reports   : saved as .txt files in the '" + AppConfig.REPORTS_FOLDER + "' folder");
    }
}
