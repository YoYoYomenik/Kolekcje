package ui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MainWindow {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Sklep z laptopami");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(900, 600);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
