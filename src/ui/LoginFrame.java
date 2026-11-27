package ui;

import model.StoreManager;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final StoreManager storeManager;
    private final ClientRequestService requestService;
    private final AuthenticationService authenticationService;

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame(StoreManager storeManager, ClientRequestService requestService) {
        this.storeManager = storeManager;
        this.requestService = requestService;
        this.authenticationService = new AuthenticationService();

        setTitle("Logowanie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        form.add(new JLabel("Login:"));
        form.add(usernameField);

        form.add(new JLabel("Hasło:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Zaloguj");
        form.add(new JLabel());
        form.add(loginButton);

        loginButton.addActionListener(event -> logIn());

        setContentPane(form);
        pack();
        setLocationRelativeTo(null);
    }

    private void logIn() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            UserAccount account = authenticationService.authenticate(username, password);

            if (account.getRole() == UserRole.ADMIN) {
                setTitle("Panel administratora");
                setContentPane(
                        new AdminPanel(storeManager, requestService)
                );
            } else {
                setTitle("Panel klienta");
                setContentPane(
                        new ClientPanel(storeManager, requestService)
                );
            }

            pack();
            setLocationRelativeTo(null);
            revalidate();
            repaint();

        } catch (InvalidCredentialsException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Błąd logowania",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}