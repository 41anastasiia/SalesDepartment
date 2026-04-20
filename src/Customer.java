import java.util.ArrayList;
import java.util.List;

public class Customer extends Person {

    private List<SupplyContract> contracts = new ArrayList<>();

    public Customer(String companyName, String fullName, String address, String phoneNumber) {
        super(companyName, fullName, address, phoneNumber);
    }

    public void addContract(SupplyContract contract) {
        if (contract != null && !contracts.contains(contract)) {
            contracts.add(contract);
        }
    }

    public List<SupplyContract> getContracts() {
        return new ArrayList<>(contracts);
    }

    // Видалення
    public void removeContract(SupplyContract contract) {
        contracts.remove(contract);
    }
    @Override
    public String toString() {
        return "Замовник: " + super.toString() + ", активних контрактів: " + contracts.size();
    }
}