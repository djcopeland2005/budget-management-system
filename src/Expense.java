import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;

public class Expense {
    private final String id;
    private BigDecimal amount;
    private LocalDate date;
    private String category;
    private String description;

    public Expense(BigDecimal amount, LocalDate date,
                   String category, String description) {
        this(UUID.randomUUID().toString(), amount, date,
             category, description);
    }

    public Expense(String id, BigDecimal amount, LocalDate date,
                   String category, String description) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return date + " | " + category + " | "
                + description + " | $" + amount;
    }
}