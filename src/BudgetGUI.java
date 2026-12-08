
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.time.YearMonth;

public class BudgetGUI extends JFrame {

    private final ExpenseManager expenseManager;
    private final BudgetManager budgetManager;
    private final FileRepository repository;
    private JComboBox<String> categoryFilter;

    private JTable expenseTable;
    private DefaultTableModel tableModel;
    private List<Expense> displayedExpenses;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;

    private JComboBox<YearMonth> monthSelector;

    private JLabel budgetLabel;
    private JLabel spendingLabel;
    private JLabel remainingLabel;

    private JButton setBudgetButton;

    public BudgetGUI() {
        expenseManager = new ExpenseManager();
        budgetManager = new BudgetManager(expenseManager);
        repository = new FileRepository();

        displayedExpenses = new ArrayList<>();

        setTitle("Budget Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeGUI();
        loadData();
        refreshMonthOptions();
        refreshTable();
    }

    private void initializeGUI() {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
            "Budget Management System", SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(
            BorderFactory.createEmptyBorder(15, 0, 15, 0)
        );

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel();

        monthSelector = new JComboBox<>();

        YearMonth currentMonth = YearMonth.now();

        for (int i = -12; i <= 12; i++) {
            monthSelector.addItem(currentMonth.plusMonths(i));
        }

        monthSelector.setSelectedItem(currentMonth);

        filterPanel.add(new JLabel("Month:"));
        filterPanel.add(monthSelector);

        String[] categories = {
            "All",
            "Food",
            "Transportation",
            "Shopping",
            "Entertainment",
            "Housing",
            "Other"
        };

        categoryFilter = new JComboBox<>(categories);

        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilter);

        topPanel.add(filterPanel, BorderLayout.CENTER);

        JPanel budgetPanel = new JPanel(new GridLayout(2, 1));

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3));

        budgetLabel = new JLabel(
            "Monthly Budget: $0.00", SwingConstants.CENTER
        );

        spendingLabel = new JLabel(
            "Total Spending: $0.00", SwingConstants.CENTER
        );

        remainingLabel = new JLabel(
            "Remaining Budget: $0.00", SwingConstants.CENTER
        );

        summaryPanel.add(budgetLabel);
        summaryPanel.add(spendingLabel);
        summaryPanel.add(remainingLabel);

        JPanel budgetButtonPanel = new JPanel();

        setBudgetButton = new JButton("Set Monthly Budget");

        budgetButtonPanel.add(setBudgetButton);

        budgetPanel.add(summaryPanel);
        budgetPanel.add(budgetButtonPanel);

        topPanel.add(budgetPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
            "Date", "Category", "Description", "Amount"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        expenseTable = new JTable(tableModel);

        expenseTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        expenseTable.setRowHeight(25);

        add(new JScrollPane(expenseTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        addButton = new JButton("Add Expense");
        editButton = new JButton("Edit Expense");
        deleteButton = new JButton("Delete Expense");
        addButton.addActionListener(e -> addExpense());
        editButton.addActionListener(e -> editExpense());
        deleteButton.addActionListener(e -> deleteExpense());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);
        categoryFilter.addActionListener(e -> refreshTable());
        monthSelector.addActionListener(e -> refreshTable());
        setBudgetButton.addActionListener(e -> setMonthlyBudget());
    }

    private void loadData() {
        try {
            for (Expense expense : repository.loadExpenses()) {
                expenseManager.addExpense(expense);
            }

            for (Map.Entry<YearMonth, BigDecimal> entry :
                    repository.loadBudgets().entrySet()) {

                budgetManager.setBudget(
                    entry.getKey(), entry.getValue()
                );
            }

        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load saved data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

            throw new IllegalStateException(
                "Application could not load saved data", e
            );
        }
    }

    private void refreshTable() {
        YearMonth selectedMonth =
            (YearMonth) monthSelector.getSelectedItem();

        String selectedCategory =
            (String) categoryFilter.getSelectedItem();

        displayedExpenses = new ArrayList<>();

        for (Expense expense :
                expenseManager.getExpensesByMonth(selectedMonth)) {

            if ("All".equals(selectedCategory) ||
                expense.getCategory().equalsIgnoreCase(selectedCategory)) {

                displayedExpenses.add(expense);
            }
        }

        tableModel.setRowCount(0);

        for (Expense expense : displayedExpenses) {
            tableModel.addRow(new Object[] {
                expense.getDate(),
                expense.getCategory(),
                expense.getDescription(),
                "$" + expense.getAmount().toPlainString()
            });
        }
        refreshBudgetSummary();
    }

    private void addExpense() {
        Expense expense = ExpenseDialog.showDialog(this, null);

        if (expense != null) {
            expenseManager.addExpense(expense);

            if (saveExpenses()) {
                refreshMonthOptions();
                refreshTable();
            } else {
                expenseManager.deleteExpense(expense.getId());
            }
        }
    }

    private boolean saveExpenses() {
        try {
            repository.saveExpenses(
                expenseManager.getAllExpenses()
            );

            return true;

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to save expenses: " + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    private Expense getSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an expense first."
            );

            return null;
        }

        return displayedExpenses.get(selectedRow);
    }

    private void editExpense() {
        Expense selectedExpense = getSelectedExpense();

        if (selectedExpense == null) {
            return;
        }

        Expense updatedExpense = ExpenseDialog.showDialog(
            this, selectedExpense
        );

        if (updatedExpense != null) {

            BigDecimal oldAmount = selectedExpense.getAmount();
            java.time.LocalDate oldDate = selectedExpense.getDate();
            String oldCategory = selectedExpense.getCategory();
            String oldDescription = selectedExpense.getDescription();

            expenseManager.editExpense(
                selectedExpense.getId(),
                updatedExpense.getAmount(),
                updatedExpense.getDate(),
                updatedExpense.getCategory(),
                updatedExpense.getDescription()
            );

            if (saveExpenses()) {
                refreshMonthOptions();
                refreshTable();
            } else {
                expenseManager.editExpense(
                    selectedExpense.getId(),
                    oldAmount,
                    oldDate,
                    oldCategory,
                    oldDescription
                );
            }
        }
    }

    private void deleteExpense() {
        Expense selectedExpense = getSelectedExpense();

        if (selectedExpense == null) {
            return;
        }

        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this expense?",
            "Delete Expense",
            JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            expenseManager.deleteExpense(
                selectedExpense.getId()
            );

            if (saveExpenses()) {
                refreshTable();
            } else {
                expenseManager.addExpense(selectedExpense);
                refreshTable();
            }
        }
    }

    private void includeMonth(YearMonth month) {
        for (int i = 0; i < monthSelector.getItemCount(); i++) {
            if (month.equals(monthSelector.getItemAt(i))) {
                return;
            }
        }

        monthSelector.addItem(month);
    }

    private void refreshMonthOptions() {
        for (Expense expense : expenseManager.getAllExpenses()) {
            includeMonth(YearMonth.from(expense.getDate()));
        }

        for (YearMonth month : budgetManager.getAllBudgets().keySet()) {
            includeMonth(month);
        }
    }

    private void refreshBudgetSummary() {
        YearMonth selectedMonth =
            (YearMonth) monthSelector.getSelectedItem();

        BigDecimal budget =
            budgetManager.getBudget(selectedMonth);

        BigDecimal spending =
            budgetManager.getTotalSpending(selectedMonth);

        BigDecimal remaining =
            budgetManager.getRemainingBudget(selectedMonth);

        budgetLabel.setText(
            "Monthly Budget: $" + budget.setScale(2).toPlainString()
        );

        spendingLabel.setText(
            "Total Spending: $" + spending.setScale(2).toPlainString()
        );

        remainingLabel.setText(
            "Remaining Budget: $" + remaining.setScale(2).toPlainString()
        );
    }


    private void setMonthlyBudget() {
        YearMonth selectedMonth =
            (YearMonth) monthSelector.getSelectedItem();

        String input = JOptionPane.showInputDialog(
            this,
            "Enter monthly budget for " + selectedMonth + ":",
            budgetManager.getBudget(selectedMonth).toPlainString()
        );

        if (input == null) {
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(input.trim());

            if (amount.signum() < 0) {
                throw new IllegalArgumentException(
                    "Budget cannot be negative."
                );
            }

            if (amount.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException(
                    "Budget cannot have more than two decimal places."
                );
            }

            amount = amount.setScale(2);

            Map<YearMonth, BigDecimal> updatedBudgets =
                budgetManager.getAllBudgets();

            updatedBudgets.put(selectedMonth, amount);

            repository.saveBudgets(updatedBudgets);

            budgetManager.setBudget(selectedMonth, amount);

            refreshBudgetSummary();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid non-negative budget amount.",
                "Input Error",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to save budget: " + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

}
