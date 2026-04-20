import java.time.LocalDate;
import java.util.UUID;

public class SupplyContract {
    public static final String CURRENCY = "грн";
    private String id;
    private Customer customer;
    private String productType;
    private int quantity;
    private LocalDate deliveryDate;
    private double cost;

    public SupplyContract(Customer customer, String productType, int quantity, LocalDate deliveryDate, double cost) {
        if (customer == null) {
            throw new IllegalArgumentException("Контракт не може існувати без замовника");
        }
        this.id = UUID.randomUUID().toString();
        this.customer = customer;
        this.productType = productType;
        setQuantity(quantity);
        this.deliveryDate = deliveryDate;
        setCost(cost);
    }

    // Геттери
    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public String getProductType() { return productType; }
    public int getQuantity() { return quantity; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public double getCost() { return cost; }

    // Сетери
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Кількість має бути більше 0");
        this.quantity = quantity;
    }

    public void setCost(double cost) {
        if (cost < 0) throw new IllegalArgumentException("Вартість не може бути від'ємною");
        this.cost = cost;
    }

    @Override
    public String toString() {
        return "Контракт [" + getProductType() + "] x" + getQuantity() +
                ", Клієнт: " + getCustomer().getFullName() +
                ", Сума: " + getCost() + " " + CURRENCY;
    }
}