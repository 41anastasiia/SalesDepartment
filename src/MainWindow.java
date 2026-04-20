import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MainWindow extends JFrame {
    private SalesService service;
    private JTable contractTable;
    private DefaultTableModel contractModel;
    private JTable customerTable;
    private DefaultTableModel customerModel;

    public MainWindow(SalesService service) {
        this.service = service;

        setTitle("Система відділу збуту");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar menuBar = createMenuBar();
        setJMenuBar(menuBar);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Контракти", createContractsPanel());
        tabbedPane.addTab("Замовники", createCustomersPanel());

        add(tabbedPane, BorderLayout.CENTER);

        refreshAllTables();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu reportMenu = new JMenu("Звіти та Аналітика");

        JMenuItem itemAvg = new JMenuItem("Середня кількість продуктів");
        itemAvg.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Середня кількість: " + String.format("%.2f", service.getAverageProductQuantity())));

        JMenuItem itemMaxCost = new JMenuItem("Найдорожчий контракт");
        itemMaxCost.addActionListener(e -> {
            SupplyContract c = service.getMostExpensiveContract();
            JOptionPane.showMessageDialog(this, c != null ? c.toString() : "Дані відсутні");
        });

        JMenuItem itemMaxTerm = new JMenuItem("Найбільший термін поставки");
        itemMaxTerm.addActionListener(e -> {
            SupplyContract c = service.getContractWithLongestDeliveryTerm();
            JOptionPane.showMessageDialog(this, c != null ? "Контракт до: " + c.getDeliveryDate() + "\n" + c : "Дані відсутні");
        });

        JMenuItem itemPopular = new JMenuItem("Продукт з найбільшим попитом");
        itemPopular.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Найпопулярніший продукт: " + service.getMostPopularProduct()));

        reportMenu.add(itemAvg);
        reportMenu.add(itemMaxCost);
        reportMenu.add(itemMaxTerm);
        reportMenu.add(itemPopular);
        menuBar.add(reportMenu);

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem saveItem = new JMenuItem("Зберегти дані");
        saveItem.addActionListener(e -> {
            service.saveContractsToCSV("sales_data.csv");
            service.saveCustomersToCSV("customers.csv");
            JOptionPane.showMessageDialog(this, "Дані збережено!");
        });
        fileMenu.add(saveItem);
        menuBar.add(fileMenu);

        return menuBar;
    }

    private JPanel createContractsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Замовник", "Товар", "Кількість", "Дата", "Вартість"};
        contractModel = new DefaultTableModel(columns, 0);
        contractTable = new JTable(contractModel);
        panel.add(new JScrollPane(contractTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Додати контракт");
        JButton btnDel = new JButton("Видалити обраний");

        btnAdd.addActionListener(e -> showAddContractDialog());
        btnDel.addActionListener(e -> deleteSelectedContract());

        btnPanel.add(btnAdd);
        btnPanel.add(btnDel);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Компанія", "ПІБ", "Телефон", "К-сть контрактів"};
        customerModel = new DefaultTableModel(columns, 0);
        customerTable = new JTable(customerModel);
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Новий замовник");
        JButton btnDel = new JButton("Видалити замовника");

        btnAdd.addActionListener(e -> showAddCustomerDialog());
        btnDel.addActionListener(e -> deleteSelectedCustomer());

        btnPanel.add(btnAdd);
        btnPanel.add(btnDel);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showAddCustomerDialog() {
        JTextField nameField = new JTextField();
        JTextField companyField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addrField = new JTextField();

        Object[] message = {
                "Назва компанії:", companyField,
                "ПІБ представника:", nameField,
                "Адреса:", addrField,
                "Телефон:", phoneField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Новий замовник", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Customer c = new Customer(companyField.getText(), nameField.getText(), addrField.getText(), phoneField.getText());
                service.addCustomer(c);
                refreshAllTables();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Помилка даних: " + ex.getMessage());
            }
        }
    }

    private void showAddContractDialog() {
        List<Customer> customers = service.getAllCustomers();
        if (customers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Спочатку додайте замовників!");
            return;
        }

        JComboBox<Customer> customerBox = new JComboBox<>(customers.toArray(new Customer[0]));
        JTextField productField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField dateField = new JTextField("YYYY-MM-DD");
        JTextField costField = new JTextField();

        Object[] message = {
                "Замовник:", customerBox,
                "Товар:", productField,
                "Кількість:", quantityField,
                "Дата поставки:", dateField,
                "Вартість:", costField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Новий контракт", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Customer selectedCust = (Customer) customerBox.getSelectedItem();
                int q = Integer.parseInt(quantityField.getText());
                double cost = Double.parseDouble(costField.getText());
                LocalDate date = LocalDate.parse(dateField.getText());

                SupplyContract contract = new SupplyContract(selectedCust, productField.getText(), q, date, cost);
                service.addContract(contract);
                refreshAllTables();
            } catch (NumberFormatException | DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Помилка формату даних!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // Видалення
    private void deleteSelectedContract() {
        int row = contractTable.getSelectedRow();
        if (row >= 0) {
            SupplyContract c = service.getAllContracts().get(row);
            service.removeContract(c);
            refreshAllTables();
        } else {
            JOptionPane.showMessageDialog(this, "Оберіть рядок!");
        }
    }

    private void deleteSelectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row >= 0) {
            Customer c = service.getAllCustomers().get(row);
            service.removeCustomer(c);
            refreshAllTables();
        } else {
            JOptionPane.showMessageDialog(this, "Оберіть замовника!");
        }
    }

    private void refreshAllTables() {
        contractModel.setRowCount(0);
        for (SupplyContract c : service.getAllContracts()) {
            contractModel.addRow(new Object[]{
                    c.getId().substring(0, 8),
                    c.getCustomer().getFullName(),
                    c.getProductType(),
                    c.getQuantity(),
                    c.getDeliveryDate(),
                    String.format("%.2f грн", c.getCost())
            });
        }

        customerModel.setRowCount(0);
        for (Customer c : service.getAllCustomers()) {
            customerModel.addRow(new Object[]{
                    c.getCompanyName(),
                    c.getFullName(),
                    c.getPhoneNumber(),
                    c.getContracts().size()
            });
        }
    }
}