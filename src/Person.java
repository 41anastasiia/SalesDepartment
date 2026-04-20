import java.util.UUID;

public abstract class Person {
    private String id;
    private String companyName;
    private String fullName;
    private String address;
    private String phoneNumber;

    public Person(String companyName, String fullName, String address, String phoneNumber) {
        this.id = UUID.randomUUID().toString();
        setCompanyName(companyName);
        setFullName(fullName);
        setAddress(address);
        setPhoneNumber(phoneNumber);
    }

    // Геттери
    public String getId() { return id; }
    public String getCompanyName() { return companyName; }
    public String getFullName() { return fullName; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }

    // Сетери
    public void setCompanyName(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва компанії не може бути порожньою");
        }
        this.companyName = companyName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ПІБ не може бути порожнім");
        }
        this.fullName = fullName;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return fullName + " (" + companyName + ")";
    }
}