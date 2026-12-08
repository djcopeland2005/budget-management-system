
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseDialog {

    public static Expense showDialog(
            Component parent, Expense existingExpense) {

        JTextField amountField = new JTextField();
        JTextField dateField = new JTextField(
            LocalDate.now().toString()
        );

        String[] categories = {
            "Food",
            "Transportation",
            "Shopping",
            "Entertainment",
            "Housing",
            "Other"
        };

        JComboBox<String> categoryBox =
            new JComboBox<>(categories);

        JTextField descriptionField = new JTextField();

        if (existingExpense != null) {
            amountField.setText(
                existingExpense.getAmount().toPlainString()
            );

            dateField.setText(
                existingExpense.getDate().toString()
            );

            categoryBox.setSelectedItem(
                existingExpense.getCategory()
            );

            descriptionField.setText(
                existingExpense.getDescription()
            );
        }

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        panel.add(new JLabel("Amount ($):"));
        panel.add(amountField);

        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);

        panel.add(new JLabel("Description:"));
        panel.add(descriptionField);

        String title = existingExpense == null
            ? "Add Expense" : "Edit Expense";

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                parent,
                panel,
                title,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {
                BigDecimal amount = new BigDecimal(
                    amountField.getText().trim()
                );

                LocalDate date = LocalDate.parse(
                    dateField.getText().trim()
                );

                String category =
                    (String) categoryBox.getSelectedItem();

                String description =
                    descriptionField.getText().trim();

                if (amount.signum() <= 0) {
                    throw new IllegalArgumentException(
                        "Amount must be greater than zero."
                    );
                }

                if (amount.stripTrailingZeros().scale() > 2) {
                    throw new IllegalArgumentException(
                        "Amount cannot have more than two decimal places."
                    );
                }

                if (description.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Description cannot be empty."
                    );
                }

                amount = amount.setScale(2);

                if (existingExpense == null) {
                    return new Expense(
                        amount, date, category, description
                    );
                }

                return new Expense(
                    existingExpense.getId(),
                    amount, date, category, description
                );

            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(
                    parent,
                    "Invalid expense information.\n" + e.getMessage(),
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
