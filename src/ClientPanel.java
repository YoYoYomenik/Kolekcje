import model.Branch;
import model.Laptop;
import model.StoreManager;
import model.LaptopCondition;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ClientPanel extends JPanel {

    private final BranchTableModel branchModel;
    private final LaptopTableModel laptopModel = new LaptopTableModel();

    private final JTable branchTable;
    private final JTable laptopTable;

    public ClientPanel(StoreManager storeManager) {
        setLayout(new BorderLayout(8, 8));

        // Model oddziałów dostaje listę z menedżera sklepu.
        branchModel = new BranchTableModel(storeManager.getBranches());

        branchTable = new JTable(branchModel);
        laptopTable = new JTable(laptopModel);

        // Pozwala sortować po kliknięciu nagłówka kolumny.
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
                laptopModel.setConditionFilter((LaptopCondition) selected);
            } else {
                laptopModel.setConditionFilter(null);
            }
        });

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(sortLoadButton);
        topPanel.add(new JLabel("Marka lub model:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("Stan:"));
        topPanel.add(conditionBox);

        add(topPanel, BorderLayout.NORTH);

        JPanel branchesPanel = new JPanel(new BorderLayout(5, 5));
        branchesPanel.add(new JLabel("Oddziały"), BorderLayout.NORTH);
        branchesPanel.add(new JScrollPane(branchTable), BorderLayout.CENTER);

        JPanel laptopsPanel = new JPanel(new BorderLayout(5, 5));
        laptopsPanel.add(new JLabel("Laptopy w wybranym oddziale"), BorderLayout.NORTH);
        laptopsPanel.add(new JScrollPane(laptopTable), BorderLayout.CENTER);

        JSplitPane tables = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, branchesPanel, laptopsPanel);
        tables.setResizeWeight(0.35);
        add(tables, BorderLayout.CENTER);

        // Po zaznaczeniu oddziału odświeżamy tabelę laptopów.
        branchTable.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) {
                return;
            }

            int selectedViewRow = branchTable.getSelectedRow();

            if (selectedViewRow >= 0) {
                // Potrzebne, ponieważ tabela może być posortowana.
                int selectedModelRow = branchTable.convertRowIndexToModel(selectedViewRow);

                Branch selectedBranch = branchModel.getBranchAt(selectedModelRow);

                laptopModel.setLaptops(selectedBranch.sortByName());
            }
        });

        // Po uruchomieniu od razu wybieramy pierwszy oddział, jeśli istnieje.
        if (branchModel.getRowCount() > 0) {
            branchTable.setRowSelectionInterval(0, 0);
        }
    }

    private void sortBranchesByLoad() {
        branchTable.getRowSorter().setSortKeys(
                Collections.singletonList(new RowSorter.SortKey(1, SortOrder.DESCENDING)
                )
        );
    }

    private static class BranchTableModel extends AbstractTableModel {
        private final String[] columns = {"Oddział", "Zapełnienie (%)"};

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
            if (column == 1) {
                return Double.class;
            }
            return String.class;
        }

        private Branch getBranchAt(int row) {
            return branches.get(row);
        }
    }

    private static class LaptopTableModel extends AbstractTableModel {
        private final String[] columns = {
                "Marka", "Model", "Cena", "Stan techniczny"
        };

        private final List<Laptop> allLaptops = new ArrayList<>();
        private final List<Laptop> visibleLaptops = new ArrayList<>();

        private String searchText = "";
        private LaptopCondition conditionFilter = null;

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

        private void setLaptops(List<Laptop> laptops) {
            allLaptops.clear();
            allLaptops.addAll(laptops);
            applyFilters();
        }

        private void setSearchText(String text) {
            searchText = text;
            applyFilters();
        }

        private void setConditionFilter(LaptopCondition condition) {
            conditionFilter = condition;
            applyFilters();
        }

        private void applyFilters() {
            visibleLaptops.clear();

            String phrase = searchText.trim().toLowerCase(Locale.ROOT);

            for (Laptop laptop : allLaptops) {
                boolean matchesText =
                        laptop.getBrand().toLowerCase(Locale.ROOT).contains(phrase)
                                || laptop.getModel().toLowerCase(Locale.ROOT).contains(phrase);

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