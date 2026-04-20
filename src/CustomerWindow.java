import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerWindow extends JFrame {
    public CustomerWindow(Customer customer) {
        setTitle("Особистий кабінет: " + customer.getFullName());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Вітаємо, " + customer.getFullName() + "! Ваша компанія: " + customer.getCompanyName()));
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Товар", "Кількість", "Дата поставки", "Вартість"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        // Заповнення даними поточного клієнта
        List<SupplyContract> myContracts = customer.getContracts();
        for (SupplyContract c : myContracts) {
            model.addRow(new Object[]{
                    c.getProductType(),
                    c.getQuantity(),
                    c.getDeliveryDate(),
                    String.format("%.2f грн", c.getCost())
            });
        }

        add(new JScrollPane(table), BorderLayout.CENTER);

        double totalSum = myContracts.stream().mapToDouble(SupplyContract::getCost).sum();
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(new JLabel("Загальна сума угод: " + String.format("%.2f грн", totalSum)));
        add(bottomPanel, BorderLayout.SOUTH);
    }
}