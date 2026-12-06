import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.YearMonth;

public class ExpenseManager {
    private final List<Expense> expenses;

    public ExpenseManager() {
        expenses = new ArrayList<>();
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public Expense getExpenseById(String id) {
        for (Expense expense : expenses) {
            if (expense.getId().equals(id)) {
                return expense;
            }
        }

        return null;
    }

    public boolean deleteExpense(String id) {
        Expense expense = getExpenseById(id);

        if (expense != null) {
            expenses.remove(expense);
            return true;
        }

        return false;
    }

    public boolean editExpense(String id, BigDecimal amount, LocalDate date, String category, String description) {

        Expense expense = getExpenseById(id);

        if (expense == null) {
            return false;
        }

        expense.setAmount(amount);
        expense.setDate(date);
        expense.setCategory(category);
        expense.setDescription(description);

        return true;
    }

    public List<Expense> filterByCategory(String category) {
        List<Expense> filteredExpenses = new ArrayList<>();

        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(category)) {
                filteredExpenses.add(expense);
            }
        }

        return filteredExpenses;
    }

    public List<Expense> getExpensesByMonth(YearMonth month) {
        List<Expense> monthlyExpenses = new ArrayList<>();

        for (Expense expense : expenses) {
            if (YearMonth.from(expense.getDate()).equals(month)) {
                monthlyExpenses.add(expense);
            }
        }

        return monthlyExpenses;
    }
}