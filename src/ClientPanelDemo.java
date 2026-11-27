import model.*;
import ui.AdminPanel;
import ui.ClientRequestService;

import javax.swing.*;

public class ClientPanelDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StoreManager manager = new StoreManager();

            Branch radomsko = manager.addBranch("Radomsko", 5);
            radomsko.addLaptop(new Laptop(
                    "Latitude", "Dell", LaptopCondition.Sprawny,
                    2022, 2500.0, "DELL001",
                    "Intel i5", "Intel Iris Xe", 16
            ));
            radomsko.addLaptop(new Laptop(
                    "ThinkPad", "Lenovo", LaptopCondition.Uszkodzony,
                    2020, 1800.0, "LEN001",
                    "Intel i7", "Intel UHD", 16
            ));

            Branch warszawa = manager.addBranch("Warszawa", 10);
            warszawa.addLaptop(new Laptop(
                    "Pavilion", "HP", LaptopCondition.W_naprawie,
                    2021, 2100.0, "HP001",
                    "AMD Ryzen 5", "Radeon", 8
            ));

            JFrame frame = new JFrame("Panel klienta");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ClientRequestService requestService = new ClientRequestService();
            frame.setContentPane(new AdminPanel(manager, requestService));
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}