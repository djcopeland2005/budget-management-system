import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BudgetGUI gui = new BudgetGUI();
            gui.setVisible(true);
        });
    }
}