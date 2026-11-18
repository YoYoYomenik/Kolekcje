package ui;
import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame{
    private final JTextField login = new JTextField(18);
    private final JPasswordField haslo = new JPasswordField(18);

    public LoginWindow(){
        setTitle("Logowanie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));

        formPanel.add(new JLabel("Login:"));
        formPanel.add(login);

        formPanel.add(new JLabel("Hasło:"));
        formPanel.add(haslo);

        JButton loginButton = new JButton("Zaloguj");
        formPanel.add(new JLabel());
        formPanel.add(loginButton);

        add(formPanel, BorderLayout.CENTER);

        loginButton.addActionListener(event -> handleLogin());

        setVisible(true);
    }

    private void handleLogin() {
        String username = login.getText().trim();
        char[] password = haslo.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Wpisz login i hasło.", "Brak danych", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // W tym miejscu później sprawdzisz dane przez osobną klasę logiki.
        JOptionPane.showMessageDialog(this, "Pola zostały wypełnione.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginWindow::new);
    }
}
