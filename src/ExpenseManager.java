import java.util.ArrayList;
import java.util.List;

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
}