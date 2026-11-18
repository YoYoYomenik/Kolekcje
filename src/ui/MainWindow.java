package ui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;

public class MainWindow {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Logowanie");

            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(900, 600);
            window.setLocationRelativeTo(null);
            window.setVisible(true);

            JTextField login = new JTextField(20);
            login.addActionListener(event -> {
                //wpisywanie loginu
            });

            JTextField haslo = new JTextField(20);
            login.addActionListener(event -> {
                //wpisywanie hasla
            });


            JPanel logowanie = new JPanel(new BorderLayout());
            JPanel buttonsPanel = new JPanel();

            logowanie.add(new JLabel("Login:"));
            logowanie.add(login);
            logowanie.add(new JLabel("Hasło:"));
            logowanie.add(haslo);

            buttonsPanel.add(new JButton("Zaloguj"));

            /* funkcja przycisku
            JButton addButton = new JButton("Dodaj oddział");
            addButton.addActionListener(event -> {
                System.out.println("Kliknięto dodawanie oddziału");
            });
            */

            logowanie.add(buttonsPanel, BorderLayout.NORTH);
            window.add(logowanie);
        });
    }
}
