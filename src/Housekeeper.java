public class Housekeeper extends Staff {
    // Constructor
    public Housekeeper(String id, String name) {
        super(id, name, "", ' ', "", 0.0);
    }

    // toString
    @Override
    public String toString() {
        return "Housekeeper ID: " + getId() + ", Name: " + getName();
    }
}