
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
        refreshTable();
    }

    private void initializeGUI() {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
            "Expense Manager", SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(
            BorderFactory.createEmptyBorder(15, 0, 15, 0)
        );

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel();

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

        topPanel.add(filterPanel, BorderLayout.SOUTH);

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
        String selectedCategory =
            (String) categoryFilter.getSelectedItem();

        if ("All".equals(selectedCategory)) {
            displayedExpenses = expenseManager.getAllExpenses();
        } else {
            displayedExpenses = expenseManager.filterByCategory(
                selectedCategory
            );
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
    }

    private void addExpense() {
        Expense expense = ExpenseDialog.showDialog(this, null);

        if (expense != null) {
            expenseManager.addExpense(expense);

            if (saveExpenses()) {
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
}
