package medsys.ui;

import medsys.exception.PharmacyException;
import medsys.exception.UnauthorizedException;

/**
 * ABSTRACT CLASS for every screen with numbered options.
 *
 * run() holds the loop that is the same for all menus: show the title,
 * list the options, read a choice and handle errors. Each subclass only
 * says WHAT its options are (getOptions) and WHAT they do (handleOption).
 */
public abstract class Menu {

    protected final AppContext ctx;
    private final String title;
    private boolean skipPause;

    protected Menu(AppContext ctx, String title) {
        this.ctx = ctx;
        this.title = title;
    }

    /** The option labels; option 1 is index 0. */
    protected abstract String[] getOptions();

    /** Runs the option the user picked. */
    protected abstract void handleOption(int choice) throws PharmacyException;

    /** Text of option [0]. Subclasses may override (e.g. "Logout", "Exit"). */
    protected String getExitLabel() {
        return "Back";
    }

    /** Extra lines shown under the title. Subclasses may override. */
    protected void showBanner() {
    }

    /** Opens another menu; when it closes, this menu is shown again right away. */
    protected void open(Menu subMenu) {
        subMenu.run();
        skipPause = true;
    }

    public void run() {
        while (true) {
            ConsoleIO.title(title);
            showBanner();
            String[] options = getOptions();
            for (int i = 0; i < options.length; i++) {
                System.out.printf("  [%d] %s%n", i + 1, options[i]);
            }
            System.out.printf("  [0] %s%n", getExitLabel());
            ConsoleIO.line('-');

            int choice = ConsoleIO.readInt("Choose an option: ", 0, options.length);
            if (choice == 0) {
                return;
            }

            skipPause = false;
            try {
                handleOption(choice);
            } catch (UnauthorizedException e) {
                ConsoleIO.error("ACCESS DENIED - " + e.getMessage());
            } catch (PharmacyException e) {
                ConsoleIO.error(e.getMessage());
            } catch (IllegalArgumentException e) {
                ConsoleIO.error("Invalid data - " + e.getMessage());
            }
            if (!skipPause) {
                ConsoleIO.pause();
            }
        }
    }
}
