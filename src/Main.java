import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

public class Main {
    private static final String CONTRACTS_FILE = "sales_data.csv";
    private static final String CUSTOMERS_FILE = "customers.csv";

    public static void main(String[] args) {
        SalesService service = new SalesService();

        boolean customersLoaded = service.importCustomersFromCSV(CUSTOMERS_FILE);

        if (!customersLoaded) {
            System.out.println("База клієнтів порожня. Створення тестових...");
            initCustomers(service);
            service.saveCustomersToCSV(CUSTOMERS_FILE);
        }

        boolean loaded = service.importContractsFromCSV(CONTRACTS_FILE);
        if (!loaded || service.getAllContracts().isEmpty()) {
            System.out.println("Файл контрактів відсутній. Створення тестових...");
            initTestContracts(service);
        }

        SwingUtilities.invokeLater(() -> {
            String[] roles = {"Менеджер (Продавець)", "Замовник"};
            int choice = JOptionPane.showOptionDialog(null,
                    "Увійти в систему як:",
                    "Авторизація",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, roles, roles[0]);

            if (choice == 0) {
                // Вхід як Менеджер
                MainWindow managerWindow = new MainWindow(service);
                managerWindow.setVisible(true);
            } else if (choice == 1) {
                // Вхід як Замовник
                List<Customer> customers = service.getAllCustomers();
                if (customers.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "У базі немає замовників!");
                    return;
                }

                Object selected = JOptionPane.showInputDialog(null,
                        "Оберіть свій профіль:",
                        "Вхід для клієнта",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        customers.toArray(),
                        customers.get(0));

                if (selected != null) {
                    Customer currentCustomer = (Customer) selected;
                    CustomerWindow custWindow = new CustomerWindow(currentCustomer);
                    custWindow.setVisible(true);
                }
            }
        });
    }

    private static void initCustomers(SalesService service) {
        if (!service.getAllCustomers().isEmpty()) return;

        Customer c1 = new Customer("IT Solutions", "Петренко О.О.", "Київ", "0501112233");
        Customer c2 = new Customer("БудМайстер", "Іванов І.І.", "Львів", "0679998877");
        Customer c3 = new Customer("Одеса-Харч", "Сидоров С.С.", "Одеса", "0934445566");

        service.addCustomer(c1);
        service.addCustomer(c2);
        service.addCustomer(c3);
    }

    private static void initTestContracts(SalesService service) {
        List<Customer> customers = service.getAllCustomers();
        if (customers.size() < 2) return;

        Customer c1 = customers.get(0);
        Customer c2 = customers.get(1);

        service.addContract(new SupplyContract(c1, "Ноутбуки", 5, LocalDate.now().plusDays(10), 150000));
        service.addContract(new SupplyContract(c1, "Мишки", 20, LocalDate.now().plusDays(2), 5000));
        service.addContract(new SupplyContract(c2, "Цемент", 100, LocalDate.now().plusDays(15), 20000));

        service.saveContractsToCSV(CONTRACTS_FILE);
    }
}