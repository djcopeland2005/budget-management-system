
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Base64;
import java.time.YearMonth;
import java.util.Map;
import java.util.HashMap;

public class FileRepository {
    private final Path dataDirectory;
    private final Path expensesFile;
    private final Path budgetsFile;

    public FileRepository() {
        dataDirectory = Path.of(
            System.getProperty("user.home"),
            ".budget-management-system"
        );

        expensesFile = dataDirectory.resolve("expenses.csv");
        budgetsFile = dataDirectory.resolve("budgets.csv");
    }

    public void saveExpenses(List<Expense> expenses)
            throws IOException {

        Files.createDirectories(dataDirectory);

        List<String> lines = new ArrayList<>();

        for (Expense expense : expenses) {
            String line = expense.getId() + ","
                + expense.getAmount().toPlainString() + ","
                + expense.getDate() + ","
                + encode(expense.getCategory()) + ","
                + encode(expense.getDescription());

            lines.add(line);
        }

        Files.write(expensesFile, lines, StandardCharsets.UTF_8);
    }

    public List<Expense> loadExpenses() throws IOException {
        List<Expense> expenses = new ArrayList<>();

        if (!Files.exists(expensesFile)) {
            return expenses;
        }

        List<String> lines = Files.readAllLines(
            expensesFile, StandardCharsets.UTF_8
        );

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split(",", -1);

            if (parts.length != 5) {
                throw new IOException("Invalid expense record");
            }

            Expense expense = new Expense(
                parts[0],
                new BigDecimal(parts[1]),
                LocalDate.parse(parts[2]),
                decode(parts[3]),
                decode(parts[4])
            );

            expenses.add(expense);
        }

        return expenses;
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
            value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {
        return new String(
            Base64.getDecoder().decode(value),
            StandardCharsets.UTF_8
        );
    }

    public void saveBudgets(Map<YearMonth, BigDecimal> budgets)throws IOException {

        Files.createDirectories(dataDirectory);

        List<String> lines = new ArrayList<>();

        for (Map.Entry<YearMonth, BigDecimal> entry :
                budgets.entrySet()) {

            String line = entry.getKey() + ","
                + entry.getValue().toPlainString();

            lines.add(line);
        }

        Files.write(budgetsFile, lines, StandardCharsets.UTF_8);
    }

    public Map<YearMonth, BigDecimal> loadBudgets() throws IOException {

        Map<YearMonth, BigDecimal> budgets = new HashMap<>();

        if (!Files.exists(budgetsFile)) {
            return budgets;
        }

        List<String> lines = Files.readAllLines(
            budgetsFile, StandardCharsets.UTF_8
        );

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split(",", -1);

            if (parts.length != 2) {
                throw new IOException("Invalid budget record");
            }

            YearMonth month = YearMonth.parse(parts[0]);
            BigDecimal amount = new BigDecimal(parts[1]);

            budgets.put(month, amount);
        }

        return budgets;
    }

}
