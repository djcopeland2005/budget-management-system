
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public class BudgetManager {
    private final Map<YearMonth, BigDecimal> budgets;
    private final ExpenseManager expenseManager;

    public BudgetManager(ExpenseManager expenseManager) {
        this.expenseManager = expenseManager;
        budgets = new HashMap<>();
    }

    public void setBudget(YearMonth month, BigDecimal amount) {
        budgets.put(month, amount);
    }

    public BigDecimal getBudget(YearMonth month) {
        return budgets.getOrDefault(month, BigDecimal.ZERO);
    }

    public BigDecimal getTotalSpending(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;

        for (Expense expense :
                expenseManager.getExpensesByMonth(month)) {
            total = total.add(expense.getAmount());
        }

        return total;
    }

    public BigDecimal getRemainingBudget(YearMonth month) {
        return getBudget(month).subtract(getTotalSpending(month));
    }

    public Map<YearMonth, BigDecimal> getAllBudgets() {
        return new HashMap<>(budgets);
    }
}
