package ui;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;
import repository.*;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import persistence.JpaUtil;
import java.io.IOException;
import javax.swing.JFileChooser;

public class AdminPanel extends JPanel {

    private final StoreManager storeManager;
    private final ClientRequestService requestService;

    private final BranchTableModel branchModel;
    private final LaptopTableModel laptopModel;

    private final JTable branchTable;
    private final JTable laptopTable;

    private final BranchRepository branchRepository = new BranchRepository();
    private final LaptopRepository laptopRepository = new LaptopRepository();
    private final RatingRepository ratingRepository = new RatingRepository();

    public AdminPanel(StoreManager storeManager, ClientRequestService requestService) {
        this.storeManager = storeManager;
        this.requestService = requestService;

        setLayout(new BorderLayout(8, 8));

        branchModel = new BranchTableModel(branchRepository.findAllWithLaptops(), ratingRepository.findStatisticsByBranch());
        laptopModel = new LaptopTableModel(requestService);

        branchTable = new JTable(branchModel);
        laptopTable = new JTable(laptopModel);

        branchTable.setAutoCreateRowSorter(true);
        laptopTable.setAutoCreateRowSorter(true);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addBranchButton = new JButton("Dodaj oddział");
        JButton removeBranchButton = new JButton("Usuń oddział");
        JButton addLaptopButton = new JButton("Dodaj laptop");
        JButton removeLaptopButton = new JButton("Usuń laptop");
        JButton editLaptopButton = new JButton("Edytuj cenę i stan");
        JButton requestsButton = new JButton("Prośby o kontakt");
        JButton exportCsvButton = new JButton("Eksport CSV");
        JButton importCsvButton = new JButton("Import CSV");

        buttonsPanel.add(exportCsvButton);
        buttonsPanel.add(importCsvButton);
        buttonsPanel.add(addBranchButton);
        buttonsPanel.add(removeBranchButton);
        buttonsPanel.add(addLaptopButton);
        buttonsPanel.add(removeLaptopButton);
        buttonsPanel.add(editLaptopButton);
        buttonsPanel.add(requestsButton);

        add(buttonsPanel, BorderLayout.NORTH);

        JPanel branchesPanel = new JPanel(new BorderLayout(5, 5));
        branchesPanel.add(new JLabel("Oddziały"), BorderLayout.NORTH);
        branchesPanel.add(new JScrollPane(branchTable), BorderLayout.CENTER);

        JPanel laptopsPanel = new JPanel(new BorderLayout(5, 5));
        laptopsPanel.add(new JLabel("Laptopy w wybranym oddziale"), BorderLayout.NORTH);
        laptopsPanel.add(new JScrollPane(laptopTable), BorderLayout.CENTER);

        JSplitPane tables = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, branchesPanel, laptopsPanel);
        tables.setResizeWeight(0.35);

        add(tables, BorderLayout.CENTER);

        branchTable.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) {
                return;
            }

            Branch selectedBranch = getSelectedBranch();

            if (selectedBranch == null) {
                laptopModel.setLaptops(new ArrayList<>());
            } else {
                refreshLaptops();
            }
        });

        addBranchButton.addActionListener(event -> addBranch());
        removeBranchButton.addActionListener(event -> removeBranch());
        addLaptopButton.addActionListener(event -> addLaptop());
        removeLaptopButton.addActionListener(event -> removeLaptop());
        editLaptopButton.addActionListener(event -> editLaptop());
        requestsButton.addActionListener(event -> showContactRequests());

        exportCsvButton.addActionListener(
                event -> exportSelectedBranchCsv()
        );

        importCsvButton.addActionListener(
                event -> importBranchCsv()
        );


        if (branchModel.getRowCount() > 0) {
            branchTable.setRowSelectionInterval(0, 0);
        }
    }

    private Branch getSelectedBranch() {
        int viewRow = branchTable.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow = branchTable.convertRowIndexToModel(viewRow);
        return branchModel.getBranchAt(modelRow);
    }

    private Laptop getSelectedLaptop() {
        int viewRow = laptopTable.getSelectedRow();

        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz laptopa.");
            return null;
        }

        int modelRow = laptopTable.convertRowIndexToModel(viewRow);
        return laptopModel.getLaptopAt(modelRow);
    }

    private void addBranch() {
        JTextField nameField = new JTextField();
        JTextField capacityField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 1));
        form.add(new JLabel("Nazwa oddziału:"));
        form.add(nameField);
        form.add(new JLabel("Maksymalna liczba laptopów:"));
        form.add(capacityField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Dodaj oddział",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String name = nameField.getText().trim();
            int capacity = Integer.parseInt(capacityField.getText().trim());

            if (name.isEmpty() || capacity <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Podaj nazwę oddziału i dodatnią pojemność."
                );
                return;
            }

            storeManager.addBranch(name, capacity);
            refreshBranches();

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pojemność musi być liczbą całkowitą."
            );
        }
    }

    private void removeBranch() {
        Branch branch = getSelectedBranch();

        if (branch == null) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz oddział.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Czy na pewno usunąć oddział „"
                        + branch.getBranchName() + "”?",
                "Potwierdź usunięcie",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            storeManager.removeBranch(branch.getBranchName());
            laptopModel.setLaptops(new ArrayList<>());
            refreshBranchTable();
        }
    }

    private void addLaptop() {
        Branch branch = getSelectedBranch();

        if (branch == null) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz oddział.");
            return;
        }

        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField serviceTagField = new JTextField();
        JTextField cpuField = new JTextField();
        JTextField gpuField = new JTextField();
        JTextField ramField = new JTextField();

        JComboBox<LaptopCondition> conditionBox =
                new JComboBox<>(LaptopCondition.values());

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Marka:"));
        form.add(brandField);
        form.add(new JLabel("Model:"));
        form.add(modelField);
        form.add(new JLabel("Cena:"));
        form.add(priceField);
        form.add(new JLabel("Stan:"));
        form.add(conditionBox);
        form.add(new JLabel("Rok produkcji:"));
        form.add(yearField);
        form.add(new JLabel("Numer serwisowy:"));
        form.add(serviceTagField);
        form.add(new JLabel("Procesor:"));
        form.add(cpuField);
        form.add(new JLabel("Karta graficzna:"));
        form.add(gpuField);
        form.add(new JLabel("RAM w GB:"));
        form.add(ramField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Dodaj laptop do oddziału „" + branch.getBranchName() + "”",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            LaptopCondition condition = (LaptopCondition) conditionBox.getSelectedItem();
            int year = Integer.parseInt(yearField.getText().trim());
            String serviceTag = serviceTagField.getText().trim();
            String cpu = cpuField.getText().trim();
            String gpu = gpuField.getText().trim();
            int ram = Integer.parseInt(ramField.getText().trim());

            if (brand.isEmpty() || model.isEmpty()
                    || serviceTag.isEmpty() || price <= 0
                    || year <= 0 || ram <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Uzupełnij wymagane pola. Cena, rok i RAM muszą być dodatnie."
                );
                return;
            }

            Laptop laptop = new Laptop(
                    model,
                    brand,
                    condition,
                    year,
                    price,
                    serviceTag,
                    cpu,
                    gpu,
                    ram
            );


            laptopRepository.add(laptop, branch.getId());
            refreshBranchTable();
            selectBranchById(branch.getId());
            refreshLaptops();

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cena, rok i RAM muszą mieć poprawny format liczbowy."
            );
        }
    }

    private void removeLaptop() {
        Branch branch = getSelectedBranch();
        Laptop laptop = getSelectedLaptop();

        if (branch == null || laptop == null) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Czy na pewno usunąć laptop "
                        + laptop.getBrand() + " " + laptop.getModel() + "?",
                "Potwierdź usunięcie",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = laptopRepository.deleteById(laptop.getId());

            if (!deleted) {
                JOptionPane.showMessageDialog(this, "Nie znaleziono laptopa w bazie.");
                return;
            }

            refreshBranchTable();
            selectBranchById(branch.getId());
            refreshLaptops();

        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie udało się usunąć laptopa: " + exception.getMessage(),
                    "Błąd usuwania",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void editLaptop() {
        Laptop laptop = getSelectedLaptop();
        if (laptop == null) {
            return;
        }

        Branch branch = getSelectedBranch();
        if (branch == null) {
            return;
        }

        JTextField priceField = new JTextField(
                String.valueOf(laptop.getPrice())
        );

        JComboBox<LaptopCondition> conditionBox =
                new JComboBox<>(LaptopCondition.values());
        conditionBox.setSelectedItem(laptop.getCondition());

        JPanel form = new JPanel(new GridLayout(0, 1));
        form.add(new JLabel("Nowa cena:"));
        form.add(priceField);
        form.add(new JLabel("Nowy stan:"));
        form.add(conditionBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Edytuj laptop",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            // Zamiana przecinka pozwala wpisać np. 2499,99
            double newPrice = Double.parseDouble(
                    priceField.getText().trim().replace(',', '.')
            );

            if (!Double.isFinite(newPrice) || newPrice <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cena musi być większa od zera."
                );
                return;
            }

            LaptopCondition newCondition =
                    (LaptopCondition) conditionBox.getSelectedItem();

            boolean updated = laptopRepository.updatePriceAndCondition(
                    laptop.getId(),
                    newPrice,
                    newCondition
            );

            if (!updated) {
                JOptionPane.showMessageDialog(
                        this,
                        "Nie znaleziono laptopa w bazie."
                );
                return;
            }

            refreshBranchTable();
            selectBranchById(branch.getId());
            refreshLaptops();

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cena musi być poprawną liczbą."
            );
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie udało się zapisać zmian: " + exception.getMessage(),
                    "Błąd edycji",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showContactRequests() {
        List<ClientRequestService.ContactRequest> requests =
                requestService.getContactRequests();

        if (requests.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Brak próśb o kontakt.");
            return;
        }

        StringBuilder message = new StringBuilder();

        for (ClientRequestService.ContactRequest request : requests) {
            message.append("Oddział: ")
                    .append(request.getBranch().getBranchName())
                    .append("\nLaptop: ")
                    .append(request.getLaptop().getBrand())
                    .append(" ")
                    .append(request.getLaptop().getModel())
                    .append("\nKontakt klienta: ")
                    .append(request.getContact())
                    .append("\n\n");
        }

        JTextArea textArea = new JTextArea(message.toString(), 15, 40);
        textArea.setEditable(false);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(textArea),
                "Prośby o kontakt",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void refreshBranches() {
        branchModel.setBranches(branchRepository.findAllWithLaptops(), ratingRepository.findStatisticsByBranch());

        if (branchModel.getRowCount() > 0) {
            branchTable.setRowSelectionInterval(0, 0);
        }
    }

    private void refreshLaptops() {
        Branch branch = getSelectedBranch();

        if (branch == null) {
            laptopModel.setLaptops(new ArrayList<>());
        } else {
            laptopModel.setLaptops(laptopRepository.findByBranchId(branch.getId()));
        }
    }

    private void selectBranchById(Long branchId) {
        for (int modelRow = 0; modelRow < branchModel.getRowCount(); modelRow++) {
            if (branchModel.getBranchAt(modelRow).getId() == branchId) {
                int viewRow = branchTable.convertRowIndexToView(modelRow);

                if (viewRow >= 0) {
                    branchTable.setRowSelectionInterval(viewRow, viewRow);
                }
                return;
            }
        }
    }

    private void exportSelectedBranchCsv() {
        Branch branch = getSelectedBranch();

        if (branch == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Najpierw wybierz oddział."
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Zapisz oddział do pliku CSV");
        chooser.setSelectedFile(
                new java.io.File(branch.getBranchName() + ".csv")
        );

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            storeManager.exportBranchToCsv(
                    branch.getId(),
                    chooser.getSelectedFile().getAbsolutePath()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Eksport oddziału zakończony."
            );
        } catch (IOException | RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie udało się wyeksportować CSV: "
                            + exception.getMessage(),
                    "Błąd eksportu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void importBranchCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Wybierz plik CSV oddziału");

        if (chooser.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            storeManager.importBranchFromCsv(
                    chooser.getSelectedFile().getAbsolutePath()
            );

            refreshBranchTable();

            if (branchModel.getRowCount() > 0) {
                branchTable.setRowSelectionInterval(0, 0);
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Import oddziału zakończony."
            );
        } catch (IOException | RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie udało się zaimportować CSV: "
                            + exception.getMessage(),
                    "Błąd importu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void refreshBranchTable() {
        branchModel.setBranches(branchRepository.findAllWithLaptops(), ratingRepository.findStatisticsByBranch());
    }

    private static class BranchTableModel
            extends AbstractTableModel {

        private final String[] columns = {
                "Oddział",
                "Zapełnienie (%)",
                "Liczba ocen",
                "Średnia ocena"
        };

        private final List<Branch> branches =
                new ArrayList<>();

        private java.util.Map<Long, RatingRepository.RatingStats> ratingStats =
                java.util.Collections.emptyMap();

        private BranchTableModel(
                List<Branch> branches,
                java.util.Map<Long, RatingRepository.RatingStats> ratingStats
        ) {
            setBranches(branches, ratingStats);
        }

        private void setBranches(
                List<Branch> newBranches,
                java.util.Map<Long, RatingRepository.RatingStats> newRatingStats
        ) {
            branches.clear();
            branches.addAll(newBranches);
            ratingStats = new java.util.HashMap<>(newRatingStats);
            fireTableDataChanged();
        }

        private Branch getBranchAt(int row) {
            return branches.get(row);
        }

        @Override
        public int getRowCount() {
            return branches.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Branch branch = branches.get(row);
            RatingRepository.RatingStats stats =
                    ratingStats.get(branch.getId());

            return switch (column) {
                case 0 -> branch.getBranchName();
                case 1 -> branch.getCapacity();
                case 2 -> stats == null ? 0L : stats.getCount();
                case 3 -> stats == null ? null : stats.getAverage();
                default -> "";
            };
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 1, 3 -> Double.class;
                case 2 -> Long.class;
                default -> String.class;
            };
        }
    }

    private static class LaptopTableModel extends AbstractTableModel {
        private final String[] columns = {
                "Marka", "Model", "Cena", "Stan", "Rezerwacja"
        };

        private final List<Laptop> laptops = new ArrayList<>();
        private final ClientRequestService requestService;

        private LaptopTableModel(ClientRequestService requestService) {
            this.requestService = requestService;
        }

        private void setLaptops(List<Laptop> newLaptops) {
            laptops.clear();
            laptops.addAll(newLaptops);
            fireTableDataChanged();
        }

        private Laptop getLaptopAt(int row) {
            return laptops.get(row);
        }

        @Override
        public int getRowCount() {
            return laptops.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Laptop laptop = laptops.get(row);

            switch (column) {
                case 0:
                    return laptop.getBrand();
                case 1:
                    return laptop.getModel();
                case 2:
                    return laptop.getPrice();
                case 3:
                    return laptop.getCondition();
                case 4:
                    return requestService.isReserved(laptop)
                            ? "Zarezerwowany"
                            : "Dostępny";
                default:
                    return "";
            }
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (column == 2) {
                return Double.class;
            }
            if (column == 3) {
                return LaptopCondition.class;
            }
            return String.class;
        }
    }
}