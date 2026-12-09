package ui;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;
import repository.BranchRepository;
import repository.LaptopRepository;
import repository.RatingRepository;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ClientPanel extends JPanel {

    private final ClientRequestService requestService;

    private final BranchRepository branchRepository =
            new BranchRepository();

    private final LaptopRepository laptopRepository =
            new LaptopRepository();

    private final RatingRepository ratingRepository =
            new RatingRepository();

    private final BranchTableModel branchModel;
    private final LaptopTableModel laptopModel =
            new LaptopTableModel();

    private final ConditionCountTableModel conditionCountModel =
            new ConditionCountTableModel();

    private final JTable branchTable;
    private final JTable laptopTable;

    private final JLabel criteriaLabel =
            new JLabel("Wybierz oddział.");

    private final JTextField searchField =
            new JTextField(14);

    private final JComboBox<Object> conditionBox =
            new JComboBox<>();

    public ClientPanel(
            StoreManager storeManager,
            ClientRequestService requestService
    ) {
        this.requestService = requestService;

        branchModel = new BranchTableModel(
                branchRepository.findAllWithLaptops(),
                ratingRepository.findStatisticsByBranch()
        );

        setLayout(new BorderLayout(8, 8));

        branchTable = new JTable(branchModel);
        laptopTable = new JTable(laptopModel);

        branchTable.setAutoCreateRowSorter(true);
        laptopTable.setAutoCreateRowSorter(true);

        conditionBox.addItem("Wszystkie stany");

        for (LaptopCondition condition : LaptopCondition.values()) {
            conditionBox.addItem(condition);
        }

        searchField.addActionListener(
                event -> refreshSelectedBranchLaptops()
        );

        conditionBox.addActionListener(
                event -> refreshSelectedBranchLaptops()
        );

        JButton sortButton =
                new JButton("Sortuj według zapełnienia");

        sortButton.addActionListener(event ->
                branchTable.getRowSorter().setSortKeys(
                        Collections.singletonList(
                                new RowSorter.SortKey(
                                        1,
                                        SortOrder.DESCENDING
                                )
                        )
                )
        );

        JButton findMaxButton =
                new JButton("Znajdź najdroższy laptop");

        findMaxButton.addActionListener(
                event -> findLaptop()
        );

        JButton rateButton =
                new JButton("Oceń oddział");

        rateButton.addActionListener(
                event -> rateSelectedBranch()
        );

        JPanel topPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        topPanel.add(sortButton);
        topPanel.add(new JLabel("Marka lub model:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("Stan:"));
        topPanel.add(conditionBox);
        topPanel.add(findMaxButton);
        topPanel.add(rateButton);

        add(topPanel, BorderLayout.NORTH);

        JPanel branchesPanel =
                new JPanel(new BorderLayout(4, 4));

        branchesPanel.add(
                new JLabel("Oddziały"),
                BorderLayout.NORTH
        );

        branchesPanel.add(
                new JScrollPane(branchTable),
                BorderLayout.CENTER
        );

        JTable conditionCountTable =
                new JTable(conditionCountModel);

        JPanel criteriaPanel =
                new JPanel(new BorderLayout(4, 4));

        criteriaPanel.add(
                new JLabel("Liczba laptopów według stanu (Criteria API)"),
                BorderLayout.NORTH
        );

        criteriaPanel.add(
                new JScrollPane(conditionCountTable),
                BorderLayout.CENTER
        );

        criteriaPanel.add(
                criteriaLabel,
                BorderLayout.SOUTH
        );

        JPanel laptopPanel =
                new JPanel(new BorderLayout(4, 4));

        laptopPanel.add(
                new JLabel("Laptopy w wybranym oddziale"),
                BorderLayout.NORTH
        );

        JSplitPane laptopStats =
                new JSplitPane(
                        JSplitPane.VERTICAL_SPLIT,
                        new JScrollPane(laptopTable),
                        criteriaPanel
                );

        laptopStats.setResizeWeight(0.7);
        laptopPanel.add(laptopStats, BorderLayout.CENTER);

        JSplitPane content =
                new JSplitPane(
                        JSplitPane.HORIZONTAL_SPLIT,
                        branchesPanel,
                        laptopPanel
                );

        content.setResizeWeight(0.38);
        add(content, BorderLayout.CENTER);

        JButton reserveButton =
                new JButton("Zarezerwuj laptop");

        reserveButton.addActionListener(
                event -> reserveSelectedLaptop()
        );

        JButton contactButton =
                new JButton("Poproś o kontakt");

        contactButton.addActionListener(
                event -> requestContactForSelectedLaptop()
        );

        JPanel actionsPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        actionsPanel.add(reserveButton);
        actionsPanel.add(contactButton);

        add(actionsPanel, BorderLayout.SOUTH);

        branchTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                refreshSelectedBranchLaptops();
            }
        });

        if (branchModel.getRowCount() > 0) {
            branchTable.setRowSelectionInterval(0, 0);
        }
    }

    private Branch selectedBranch() {
        int viewRow = branchTable.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow =
                branchTable.convertRowIndexToModel(viewRow);

        return branchModel.getBranchAt(modelRow);
    }

    private Laptop selectedLaptop() {
        int viewRow = laptopTable.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow =
                laptopTable.convertRowIndexToModel(viewRow);

        return laptopModel.getLaptopAt(modelRow);
    }

    private LaptopCondition selectedCondition() {
        Object value = conditionBox.getSelectedItem();

        if (value instanceof LaptopCondition) {
            return (LaptopCondition) value;
        }

        return null;
    }

    private void refreshSelectedBranchLaptops() {
        Branch branch = selectedBranch();

        if (branch == null) {
            laptopModel.setLaptops(Collections.emptyList());
            conditionCountModel.setCounts(Collections.emptyMap());
            criteriaLabel.setText("Wybierz oddział.");
            return;
        }

        List<Laptop> laptops =
                laptopRepository.searchByBranch(
                        branch.getId(),
                        searchField.getText(),
                        selectedCondition()
                );

        laptopModel.setLaptops(laptops);

        Map<LaptopCondition, Long> counts =
                laptopRepository.countByConditionForBranch(
                        branch.getId()
                );

        conditionCountModel.setCounts(counts);

        long total = counts.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        criteriaLabel.setText(
                "Oddział: " + branch.getBranchName()
                        + " | Laptopów łącznie: " + total
        );
    }

    private void findLaptop() {
        Branch branch = selectedBranch();

        if (branch == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Najpierw wybierz oddział."
            );
            return;
        }

        try {
            List<Laptop> laptops =
                    laptopRepository.findByBranchId(branch.getId());

            Laptop mostExpensive = laptops.stream()
                    .max(
                            java.util.Comparator.comparingDouble(
                                    Laptop::getPrice
                            )
                    )
                    .orElse(null);

            if (mostExpensive == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Wybrany oddział nie ma laptopów."
                );
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Najdroższy laptop w oddziale "
                            + branch.getBranchName()
                            + ":\n"
                            + mostExpensive.getBrand()
                            + " "
                            + mostExpensive.getModel()
                            + "\nCena: "
                            + mostExpensive.getPrice()
                            + " zł",
                    "Najdroższy laptop",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (RuntimeException exception) {
            showError(
                    "Nie udało się pobrać laptopów",
                    exception
            );
        }
    }

    private void rateSelectedBranch() {
        Branch branch = selectedBranch();

        if (branch == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Najpierw wybierz oddział."
            );
            return;
        }

        JComboBox<Integer> scoreBox =
                new JComboBox<>(
                        new Integer[]{0, 1, 2, 3, 4, 5}
                );

        JTextArea commentArea =
                new JTextArea(4, 24);

        JPanel form =
                new JPanel(new BorderLayout(4, 4));

        JPanel scorePanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        scorePanel.add(new JLabel("Ocena 0–5:"));
        scorePanel.add(scoreBox);

        form.add(scorePanel, BorderLayout.NORTH);
        form.add(
                new JScrollPane(commentArea),
                BorderLayout.CENTER
        );
        form.add(
                new JLabel("Komentarz (opcjonalny):"),
                BorderLayout.SOUTH
        );

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Oceń oddział",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            ratingRepository.add(
                    branch.getId(),
                    (Integer) scoreBox.getSelectedItem(),
                    commentArea.getText()
            );

            branchModel.setBranches(
                    branchRepository.findAllWithLaptops(),
                    ratingRepository.findStatisticsByBranch()
            );

            selectBranch(branch.getId());
        } catch (RuntimeException exception) {
            showError(
                    "Nie udało się zapisać oceny",
                    exception
            );
        }
    }

    private void selectBranch(Long id) {
        for (int modelRow = 0;
             modelRow < branchModel.getRowCount();
             modelRow++) {

            if (branchModel.getBranchAt(modelRow).getId() == id) {
                int viewRow =
                        branchTable.convertRowIndexToView(modelRow);

                if (viewRow >= 0) {
                    branchTable.setRowSelectionInterval(
                            viewRow,
                            viewRow
                    );
                }

                return;
            }
        }
    }

    private void reserveSelectedLaptop() {
        Laptop laptop = selectedLaptop();

        if (laptop == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Najpierw wybierz laptopa."
            );
            return;
        }

        try {
            if (!requestService.reserve(laptop)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Nie można zarezerwować laptopa. "
                                + "Może być już zarezerwowany albo niesprawny."
                );
                return;
            }

            laptopModel.fireTableDataChanged();

            JOptionPane.showMessageDialog(
                    this,
                    "Laptop został zarezerwowany."
            );
        } catch (RuntimeException exception) {
            showError(
                    "Nie udało się zapisać rezerwacji",
                    exception
            );
        }
    }

    private void requestContactForSelectedLaptop() {
        Laptop laptop = selectedLaptop();
        Branch branch = selectedBranch();

        if (laptop == null || branch == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Wybierz oddział i laptopa."
            );
            return;
        }

        String contact = JOptionPane.showInputDialog(
                this,
                "Podaj e-mail lub numer telefonu:"
        );

        if (contact == null) {
            return;
        }

        try {
            requestService.requestContact(
                    branch,
                    laptop,
                    contact
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Prośba o kontakt została zapisana."
            );
        } catch (InvalidContactException | RuntimeException exception) {
            showError(
                    "Nie udało się zapisać prośby o kontakt",
                    exception
            );
        }
    }

    private void showError(String title, Exception exception) {
        JOptionPane.showMessageDialog(
                this,
                title + ": " + exception.getMessage(),
                "Błąd",
                JOptionPane.ERROR_MESSAGE
        );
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

        private Map<Long, RatingRepository.RatingStats> ratings =
                Collections.emptyMap();

        BranchTableModel(
                List<Branch> branches,
                Map<Long, RatingRepository.RatingStats> ratings
        ) {
            setBranches(branches, ratings);
        }

        void setBranches(
                List<Branch> values,
                Map<Long, RatingRepository.RatingStats> stats
        ) {
            branches.clear();
            branches.addAll(values);
            ratings = Map.copyOf(stats);
            fireTableDataChanged();
        }

        Branch getBranchAt(int row) {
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
                    ratings.get(branch.getId());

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

    private static class LaptopTableModel
            extends AbstractTableModel {

        private final String[] columns = {
                "Marka",
                "Model",
                "Cena",
                "Stan",
                "Rezerwacja"
        };

        private final List<Laptop> laptops =
                new ArrayList<>();

        void setLaptops(List<Laptop> values) {
            laptops.clear();
            laptops.addAll(values);
            fireTableDataChanged();
        }

        Laptop getLaptopAt(int row) {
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

            return switch (column) {
                case 0 -> laptop.getBrand();
                case 1 -> laptop.getModel();
                case 2 -> laptop.getPrice();
                case 3 -> laptop.getCondition();
                case 4 -> laptop.isReserved()
                        ? "Zarezerwowany"
                        : "Dostępny";
                default -> "";
            };
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 2 -> Double.class;
                case 3 -> LaptopCondition.class;
                default -> String.class;
            };
        }
    }

    private static class ConditionCountTableModel
            extends AbstractTableModel {

        private final LaptopCondition[] conditions =
                LaptopCondition.values();

        private final String[] columns = {
                "Stan",
                "Liczba laptopów"
        };

        private Map<LaptopCondition, Long> counts =
                new EnumMap<>(LaptopCondition.class);

        void setCounts(Map<LaptopCondition, Long> values) {
            counts = new EnumMap<>(LaptopCondition.class);
            counts.putAll(values);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return conditions.length;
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
            if (column == 0) {
                return conditions[row];
            }

            return counts.getOrDefault(conditions[row], 0L);
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0
                    ? LaptopCondition.class
                    : Long.class;
        }
    }
}