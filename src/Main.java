import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;
import ui.ClientRequestService;
import ui.LoginFrame;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    /*public static void main(String[] args) {

        Laptop dell = new Laptop("Latitude", "Dell", LaptopCondition.Sprawny,
                2022, 2500.0, "DELL001", "Intel i5", "Intel Iris Xe", 16);
        Laptop lenovo = new Laptop("ThinkPad", "Lenovo", LaptopCondition.Uszkodzony,
                2020, 1800.0, "LEN001", "Intel i7", "Intel UHD", 16);
        Laptop hp = new Laptop("Pavilion", "HP", LaptopCondition.W_naprawie,
                2021, 2100.0, "HP001", "AMD Ryzen 5", "Radeon", 8);

        Branch oddzial = new Branch("Radomsko", 5);
        System.out.println("Czy oddział jest pusty? " + oddzial.isEmpty());
        oddzial.addLaptop(dell);
        oddzial.addLaptop(lenovo);
        oddzial.addLaptop(hp);

        System.out.println("\n--- Dane laptopa ---");
        dell.print();
        System.out.println("Model: " + dell.getModel() + ", marka: " + dell.getBrand()
                + ", cena: " + dell.getPrice() + ", stan: " + dell.getCondition());
        System.out.println("Porównanie Dell i Lenovo: " + dell.compareTo(lenovo));

        oddzial.changeCondition(lenovo, LaptopCondition.W_trakcie_testow);
        oddzial.changeYear(lenovo, 2021);
        hp.setCondition(LaptopCondition.Sprawny);
        hp.setYear(2022);
        System.out.println("Liczba sprawnych: " + oddzial.countByCondition(LaptopCondition.Sprawny));
        System.out.println("Liczba laptopów: " + oddzial.totalLaptopValue());
        System.out.println("Zapełnienie: " + oddzial.getCapacity() + "%");

        System.out.println("\n--- Wszystkie laptopy ---");
        oddzial.summary();
        System.out.println("\n--- Sortowanie według modelu ---");
        for (Laptop laptop : oddzial.sortByName()) laptop.print();
        System.out.println("\n--- Sortowanie według ceny ---");
        for (Laptop laptop : oddzial.sortByPrice()) laptop.print();
        System.out.println("\n--- Wyszukiwanie modelu ThinkPad ---");
        for (Laptop laptop : oddzial.search("ThinkPad")) laptop.print();
        System.out.println("\n--- Wyszukiwanie fragmentu 'del' ---");
        for (Laptop laptop : oddzial.searchPartial("del")) laptop.print();
        System.out.println("\n--- Najdroższy laptop ---");
        oddzial.max().print();

        oddzial.sellLaptop(dell);
        oddzial.removeLaptop(hp);
        System.out.println("Liczba laptopów po sprzedaży i usunięciu: " + oddzial.totalLaptopValue());

        StoreManager manager = new StoreManager();
        Branch warszawa = manager.addBranch("Warszawa", 9);
        warszawa.addLaptop(new Laptop("Inspiron", "Dell", LaptopCondition.Sprawny,
                2023, 3200.0, "WAR001", "Intel i5", "Intel Iris Xe", 16));
        warszawa.addLaptop(new Laptop("IdeaPad", "Lenovo", LaptopCondition.W_naprawie,
                2022, 2400.0, "WAR002", "AMD Ryzen 5", "Radeon", 8));
        Branch lodz = manager.addBranch("Łódź", 5);
        lodz.addLaptop(new Laptop("ThinkPad", "Lenovo", LaptopCondition.Uszkodzony,
                2020, 1800.0, "LEN001", "Intel i7", "Intel UHD", 16));
        System.out.println("\nLiczba pustych oddziałów: " + manager.findEmpty().size());
        //manager.summary();
        warszawa.summary();
        //lodz.summary();

        warszawa.zajecia2();
        warszawa.summary();
        //lodz.summary();

        manager.removeBranch("Łódź");
        System.out.println("--- Oddziały po usunięciu Łodzi ---");
        //manager.summary();
    }
}
        manager.summary();
    }*/

        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> {
                // Tworzymy wspólny magazyn danych aplikacji.
                StoreManager manager = createDemoStore();

                // Tworzymy usługę raz — oba panele dostaną tę samą instancję.
                ClientRequestService requestService =
                        new ClientRequestService();

                // Uruchamiamy ekran logowania.
                LoginFrame loginFrame =
                        new LoginFrame(manager, requestService);

                loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                loginFrame.pack();
                loginFrame.setLocationRelativeTo(null);
                loginFrame.setVisible(true);
            });
        }

        private static StoreManager createDemoStore() {
            StoreManager manager = new StoreManager();

            // Dodajemy przykładowe oddziały.
            Branch radomsko = manager.addBranch("Radomsko", 10);
            Branch lodz = manager.addBranch("Łódź", 10);

            // Dodajemy przykładowe laptopy do Radomska.
            radomsko.addLaptop(new Laptop(
                    "Latitude",
                    "Dell",
                    LaptopCondition.Sprawny,
                    2022,
                    2500.0,
                    "DELL001",
                    "Intel i5",
                    "Intel Iris Xe",
                    16
            ));

            radomsko.addLaptop(new Laptop(
                    "ThinkPad",
                    "Lenovo",
                    LaptopCondition.Uszkodzony,
                    2020,
                    1800.0,
                    "LEN001",
                    "Intel i7",
                    "Intel UHD",
                    16
            ));

            // Dodajemy przykładowego laptopa do Łodzi.
            lodz.addLaptop(new Laptop(
                    "Pavilion",
                    "HP",
                    LaptopCondition.W_naprawie,
                    2021,
                    2100.0,
                    "HP001",
                    "AMD Ryzen 5",
                    "Radeon",
                    8
            ));

            return manager;
        }
    }
