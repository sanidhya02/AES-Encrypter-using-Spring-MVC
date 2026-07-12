package assignment.lld.trainbooking;

public class Passenger {
    private final String passengerId;
    private final String name;
    private final int age;
    private final Gender gender;
    private final BerthPreference berthPreference;

    public Passenger(String passengerId, String name, int age, Gender gender, BerthPreference berthPreference) {
        this.passengerId = passengerId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.berthPreference = berthPreference;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Gender getGender() {
        return gender;
    }

    public BerthPreference getBerthPreference() {
        return berthPreference;
    }
}
