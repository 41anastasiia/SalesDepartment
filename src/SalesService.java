import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class SalesService {
    private List<SalesEngineer> engineers = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<SupplyContract> contracts = new ArrayList<>();


    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public void addContract(SupplyContract contract) {
        contracts.add(contract);
        contract.getCustomer().addContract(contract);
    }

    // Видалення
    public void removeContract(SupplyContract contract) {
        if (contract != null) {
            contracts.remove(contract);
            contract.getCustomer().removeContract(contract);
        }
    }

    public void removeCustomer(Customer customer) {
        if (customer != null) {
            contracts.removeIf(c -> c.getCustomer().equals(customer));
            customers.remove(customer);
        }
    }

    // Гетери
    public List<SalesEngineer> getAllEngineers() {
        return new ArrayList<>(engineers);
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    public List<SupplyContract> getAllContracts() {
        return new ArrayList<>(contracts);
    }

    public double getAverageProductQuantity() {
        return contracts.stream().mapToInt(SupplyContract::getQuantity).average().orElse(0.0);
    }

    public SupplyContract getMostExpensiveContract() {
        return contracts.stream().max(Comparator.comparingDouble(SupplyContract::getCost)).orElse(null);
    }

    public SupplyContract getContractWithLongestDeliveryTerm() {
        LocalDate today = LocalDate.now();
        return contracts.stream()
                .max(Comparator.comparingLong(c -> ChronoUnit.DAYS.between(today, c.getDeliveryDate())))
                .orElse(null);
    }

    public String getMostPopularProduct() {
        return contracts.stream()
                .collect(Collectors.groupingBy(SupplyContract::getProductType, Collectors.summingInt(SupplyContract::getQuantity)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Немає даних");
    }

    // Робота з файлами

    public void saveContractsToCSV(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (SupplyContract c : contracts) {
                String line = String.format("%s;%s;%d;%s;%.2f",
                        c.getCustomer().getCompanyName(),
                        c.getProductType(),
                        c.getQuantity(),
                        c.getDeliveryDate(),
                        c.getCost());
                line = line.replace(",", ".");
                line = c.getCustomer().getCompanyName() + ";" +
                        c.getProductType() + ";" +
                        c.getQuantity() + ";" +
                        c.getDeliveryDate() + ";" +
                        String.valueOf(c.getCost()).replace(",", ".");

                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Помилка запису: " + e.getMessage());
        }
    }

    public boolean importContractsFromCSV(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return false;
        }

        System.out.println("Імпорт контрактів з: " + filename);
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean hasLoadedAny = false;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(";");
                if (data.length < 5) continue;

                try {
                    String customerName = data[0].trim();
                    String productType = data[1].trim();
                    int quantity = Integer.parseInt(data[2].trim());
                    LocalDate deliveryDate = LocalDate.parse(data[3].trim());
                    double cost = Double.parseDouble(data[4].trim().replace(",", ".")); // Страховка від коми

                    Customer customer = findCustomerByName(customerName);

                    if (customer != null) {
                        SupplyContract contract = new SupplyContract(customer, productType, quantity, deliveryDate, cost);
                        addContract(contract);
                        hasLoadedAny = true;
                    } else {
                        System.err.println("Увага: Клієнта '" + customerName + "' не знайдено. Спочатку створіть базу клієнтів.");
                    }
                } catch (Exception e) {
                    System.err.println("Помилка обробки рядка: " + line + " -> " + e.getMessage());
                }
            }
            return hasLoadedAny;
        } catch (IOException e) {
            System.err.println("Помилка доступу до файлу: " + e.getMessage());
            return false;
        }
    }

    private Customer findCustomerByName(String name) {
        return customers.stream()
                .filter(c -> c.getFullName().trim().equalsIgnoreCase(name) ||
                        c.getCompanyName().trim().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
    // Метод для збереження клієнтів у файл
    public void saveCustomersToCSV(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (Customer c : customers) {
                String line = String.format("%s;%s;%s;%s",
                        c.getCompanyName(),
                        c.getFullName(),
                        c.getAddress(),
                        c.getPhoneNumber());
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Помилка збереження клієнтів: " + e.getMessage());
        }
    }

    // Метод для завантаження клієнтів із файлу
    public boolean importCustomersFromCSV(String filename) {
        File file = new File(filename);
        if (!file.exists()) return false;

        System.out.println("Завантаження клієнтів з: " + filename);
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean hasLoadedAny = false;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(";");
                if (data.length < 4) continue; // Пропускаємо биті рядки

                String company = data[0].trim();
                String name = data[1].trim();
                String address = data[2].trim();
                String phone = data[3].trim();

                if (findCustomerByName(name) == null) {
                    addCustomer(new Customer(company, name, address, phone));
                    hasLoadedAny = true;
                }
            }
            return hasLoadedAny;
        } catch (IOException e) {
            System.err.println("Помилка читання клієнтів: " + e.getMessage());
            return false;
        }
    }
}