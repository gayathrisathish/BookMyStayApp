// Main Application
public class HotelApp {

    public static void main(String[] args) {

        // Create Room objects using polymorphism
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        // Availability (simple variables)
        int singleAvailability = 5;
        int doubleAvailability = 3;
        int suiteAvailability = 2;

        // Display details
        System.out.println("=== Single Room ===");
        single.displayDetails();
        System.out.println("Available: " + singleAvailability);

        System.out.println("\n=== Double Room ===");
        doubleRoom.displayDetails();
        System.out.println("Available: " + doubleAvailability);

        System.out.println("\n=== Suite Room ===");
        suite.displayDetails();
        System.out.println("Available: " + suiteAvailability);

        System.out.println("\nApplication terminated.");
    }
}

// Abstract Class
abstract class Room {
    private int numberOfBeds;
    private double size;
    private double price;

    public Room(int numberOfBeds, double size, double price) {
        this.numberOfBeds = numberOfBeds;
        this.size = size;
        this.price = price;
    }

    public int getNumberOfBeds() {
        return numberOfBeds;
    }

    public double getSize() {
        return size;
    }

    public double getPrice() {
        return price;
    }

    public void displayDetails() {
        System.out.println("Beds: " + numberOfBeds);
        System.out.println("Size: " + size + " sq.ft");
        System.out.println("Price: ₹" + price);
    }
}

// Single Room Class
class SingleRoom extends Room {
    public SingleRoom() {
        super(1, 200, 3000);
    }
}

// Double Room Class
class DoubleRoom extends Room {
    public DoubleRoom() {
        super(2, 350, 5000);
    }
}

// Suite Room Class
class SuiteRoom extends Room {
    public SuiteRoom() {
        super(3, 600, 9000);
    }
}
