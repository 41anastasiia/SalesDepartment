public class SalesEngineer extends Person {
    private int workExperience;

    public SalesEngineer(String companyName, String fullName, String address, String phoneNumber, int workExperience) {
        super(companyName, fullName, address, phoneNumber);
        setWorkExperience(workExperience);
    }

    public int getWorkExperience() {
        return workExperience;
    }

    public void setWorkExperience(int workExperience) {
        if (workExperience < 0) {
            throw new IllegalArgumentException("Стаж роботи не може бути від'ємним");
        }
        this.workExperience = workExperience;
    }

    @Override
    public String toString() {
        return "Інженер: " + super.toString() + ", стаж: " + workExperience + " років";
    }
}