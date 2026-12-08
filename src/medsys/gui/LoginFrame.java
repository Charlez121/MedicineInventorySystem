package medsys.gui;

import medsys.AppConfig;
import medsys.model.User;
import medsys.ui.AppContext;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * The first window: asks for a username and password.
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AppContext ctx;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame(AppContext ctx) {
        super("Sign in - " + AppConfig.SYSTEM_NAME);
        this.ctx = ctx;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(Ui.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel name = new JLabel(AppConfig.SYSTEM_NAME, SwingConstants.CENTER);
        name.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        name.setForeground(Color.WHITE);
        JLabel hospital = new JLabel(AppConfig.HOSPITAL_NAME, SwingConstants.CENTER);
        hospital.setFont(Ui.BASE);
        hospital.setForeground(new Color(0xCCFBF1));
        header.add(name);
        header.add(hospital);

        FormPanel form = new FormPanel();
        form.addRow("", Ui.hint("Type your username and password, then press Sign in."));
        form.addRow("Username", usernameField);
        form.addRow("Password", passwordField);

        JButton login = Ui.primaryButton("Sign in", e -> login());
        getRootPane().setDefaultButton(login);
        JLabel hint = new JLabel("Try:  admin / admin123   or   pharma / pharma123");
        hint.setFont(Ui.BASE.deriveFont(12f));
        hint.setForeground(Color.GRAY);

        JPanel bottom = new JPanel(new BorderLayout());
        Ui.pad(bottom, 12);
        bottom.add(hint, BorderLayout.WEST);
        bottom.add(login, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        Ui.attempt(this, () -> {
            User user = ctx.getAuthService().login(usernameField.getText(),
                    new String(passwordField.getPassword()));
            ctx.setCurrentUser(user);
            dispose();
            new MainFrame(ctx).setVisible(true);
        });
        passwordField.setText("");
    }
}
