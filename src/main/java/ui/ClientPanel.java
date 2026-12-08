package ui;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;
import repository.LaptopRepository;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ClientPanel extends JPanel {

    private final BranchTableModel branchModel;
    private final LaptopTableModel laptopModel;
    private final ClientRequestService requestService;
    private final LaptopRepository laptopRepository = new LaptopRepository();

    private final JTable branchTable;
    private final JTable laptopTable;

    public ClientPanel(StoreManager storeManager, ClientRequestService requestService) {
        this.requestService = requestService;
        this.laptopModel = new LaptopTableModel(requestService);

        setLayout(new BorderLayout(8, 8));

        branchModel = new BranchTableModel(storeManager.getBranches());

        branchTable = new JTable(branchModel);
        laptopTable = new JTable(laptopModel);

        branchTable.setAutoCreateRowSorter(true);
        laptopTable.setAutoCreateRowSorter(true);

        JButton sortLoadButton = new JButton("Sortuj oddziały według zapełnienia");
        sortLoadButton.addActionListener(event -> sortBranchesByLoad());

        JTextField searchField = new JTextField(16);

        JComboBox<Object> conditionBox = new JComboBox<>();
        conditionBox.addItem("Wszystkie stany");

        for (LaptopCondition condition : LaptopCondition.values()) {
            conditionBox.addItem(condition);
        }

        searchField.addActionListener(event ->
                laptopModel.setSearchText(searchField.getText())
        );

        conditionBox.addActionListener(event -> {
            Object selected = conditionBox.getSelectedItem();

            if (selected instanceof LaptopCondition) {
                laptopModel.setConditionFilter(
                        (LaptopCondition) selected
                );
            } else {
                laptopModel.setConditionFilter(null);
            }
        });

        JButton findMaxButton = new JButton("Znajdź najdroższy laptop");
        findMaxButton.addActionListener(event -> {findLaptop();});

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(sortLoadButton);
        topPanel.add(new JLabel("Marka lub model:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("Stan:"));
        topPanel.add(conditionBox);
        topPanel.add(findMaxButton);
        add(topPanel, BorderLayout.NORTH);

        JPanel branchesPanel = new JPanel(new BorderLayout(5, 5));
        branchesPanel.add(new JLabel("Oddziały"), BorderLayout.NORTH);
        branchesPanel.add(
                new JScrollPane(branchTable),
                BorderLayout.CENTER
        );

        JPanel laptopsPanel = new JPanel(new BorderLayout(5, 5));
        laptopsPanel.add(
                new JLabel("Laptopy w wybranym oddziale"),
                BorderLayout.NORTH
        );
        laptopsPanel.add(
                new JScrollPane(laptopTable),
                BorderLayout.CENTER
        );

        JSplitPane tables = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                branchesPanel,
                laptopsPanel
        );
        tables.setResizeWeight(0.35);
        add(tables, BorderLayout.CENTER);

        JButton reserveButton = new JButton("Zarezerwuj laptop");
        reserveButton.addActionListener(
                event -> reserveSelectedLaptop()
        );

        JButton contactButton = new JButton("Poproś o kontakt");
        contactButton.addActionListener(
                event -> requestContactForSelectedLaptop()
        );

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionsPanel.add(reserveButton);
        actionsPanel.add(contactButton);
        add(actionsPanel, BorderLayout.SOUTH);

        branchTable.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) {
                return;
            }

            int selectedViewRow = branchTable.getSelectedRow();

            if (selectedViewRow >= 0) {
                int selectedModelRow =
                        branchTable.convertRowIndexToModel(selectedViewRow);

                Branch selectedBranch =
                        branchModel.getBranchAt(selectedModelRow);

                laptopModel.setLaptops(laptopRepository.findByBranchId(selectedBranch.getId()));
            } else {
                laptopModel.setLaptops(Collections.emptyList());
            }
        });

        if (branchModel.getRowCount() > 0) {
            branchTable.setRowSelectionInterval(0, 0);
        }
    }

    private void sortBranchesByLoad() {
        branchTable.getRowSorter().setSortKeys(
                Collections.singletonList(
                        new RowSorter.SortKey(
                                1,
                                SortOrder.DESCENDING
                        )
                )
        );
    }

    private void findLaptop() {
        Branch branch = getSelectedBranch();

        if (branch == null) {
            return;
        }

        List<Laptop> laptops =
                laptopRepository.findByBranchId(branch.getId());

        if (laptops.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Wybrany oddział nie ma laptopów."
            );
            return;
        }

        Laptop mostExpensiveLaptop = null;

        for (Laptop laptop : laptops) {
            if (mostExpensiveLaptop == null
                    || laptop.getPrice() > mostExpensiveLaptop.getPrice()) {
                mostExpensiveLaptop = laptop;
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "Najdroższy laptop w oddziale "
                        + branch.getBranchName()
                        + ":\n"
                        + mostExpensiveLaptop.getBrand()
                        + " "
                        + mostExpensiveLaptop.getModel()
                        + "\nCena: "
                        + mostExpensiveLaptop.getPrice() + " zł",
                "Najdroższy laptop",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private Laptop getSelectedLaptop() {
        int viewRow = laptopTable.getSelectedRow();

        if (viewRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Najpierw wybierz laptopa."
            );
            return null;
        }

        int modelRow =
                laptopTable.convertRowIndexToModel(viewRow);

        return laptopModel.getLaptopAt(modelRow);
    }

    private Branch getSelectedBranch() {
        int viewRow = branchTable.getSelectedRow();

        if (viewRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Najpierw wybierz oddział."
            );
            return null;
        }

        int modelRow =
                branchTable.convertRowIndexToModel(viewRow);

        return branchModel.getBranchAt(modelRow);
    }

    private void reserveSelectedLaptop() {
        Laptop laptop = getSelectedLaptop();

        if (laptop == null) {
            return;
        }

        if (!requestService.reserve(laptop)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie można zarezerwować laptopa. "
                            + "Może być już zarezerwowany albo niesprawny."
            );
            return;
        }

        laptopModel.refreshReservationStatus();

        JOptionPane.showMessageDialog(
                this,
                "Laptop został zarezerwowany."
        );
    }

    private void requestContactForSelectedLaptop() {
        Laptop laptop = getSelectedLaptop();

        if (laptop == null) {
            return;
        }

        Branch branch = getSelectedBranch();

        if (branch == null) {
            return;
        }

        String contact = JOptionPane.showInputDialog(
                this,
                "Podaj swój adres e-mail lub numer telefonu:"
        );

        if (contact == null) {
            return;
        }

        try {
            requestService.requestContact(branch, laptop, contact);

            JOptionPane.showMessageDialog(
                    this,
                    "Prośba o kontakt została zapisana."
            );
        } catch (InvalidContactException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Nieprawidłowe dane",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private static class BranchTableModel
            extends AbstractTableModel {

        private final String[] columns = {
                "Oddział",
                "Zapełnienie (%)"
        };

        private final List<Branch> branches;

        private BranchTableModel(List<Branch> branches) {
            this.branches = new ArrayList<>(branches);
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

            if (column == 0) {
                return branch.getBranchName();
            }

            return branch.getCapacity();
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 1 ? Double.class : String.class;
        }

        private Branch getBranchAt(int row) {
            return branches.get(row);
        }
    }

    private static class LaptopTableModel
            extends AbstractTableModel {

        private final String[] columns = {
                "Marka",
                "Model",
                "Cena",
                "Stan techniczny",
                "Rezerwacja"
        };

        private final List<Laptop> allLaptops = new ArrayList<>();
        private final List<Laptop> visibleLaptops = new ArrayList<>();

        private final ClientRequestService requestService;

        private String searchText = "";
        private LaptopCondition conditionFilter;

        private LaptopTableModel(
                ClientRequestService requestService
        ) {
            this.requestService = requestService;
        }

        @Override
        public int getRowCount() {
            return visibleLaptops.size();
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
            Laptop laptop = visibleLaptops.get(row);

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

        private Laptop getLaptopAt(int row) {
            return visibleLaptops.get(row);
        }

        private void refreshReservationStatus() {
            fireTableDataChanged();
        }

        private void setLaptops(List<Laptop> laptops) {
            allLaptops.clear();
            allLaptops.addAll(laptops);
            applyFilters();
        }

        private void setSearchText(String text) {
            searchText = text;
            applyFilters();
        }

        private void setConditionFilter(
                LaptopCondition condition
        ) {
            conditionFilter = condition;
            applyFilters();
        }

        private void applyFilters() {
            visibleLaptops.clear();

            String phrase =
                    searchText.trim().toLowerCase(Locale.ROOT);

            for (Laptop laptop : allLaptops) {
                boolean matchesText =
                        laptop.getBrand()
                                .toLowerCase(Locale.ROOT)
                                .contains(phrase)
                                || laptop.getModel()
                                .toLowerCase(Locale.ROOT)
                                .contains(phrase);

                boolean matchesCondition =
                        conditionFilter == null
                                || laptop.getCondition() == conditionFilter;

                if (matchesText && matchesCondition) {
                    visibleLaptops.add(laptop);
                }
            }

            fireTableDataChanged();
        }
    }
}