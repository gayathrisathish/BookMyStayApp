import java.util.HashMap;
import java.util.Map;

// Main Application
public class HotelManagementApp {

    public static void main(String[] args) {

        // Create Room objects
        RoomBase singleRoom = new SingleType();
        RoomBase doubleRoom = new DoubleType();
        RoomBase suiteRoom = new SuiteType();

        // Initialize Inventory
        AvailabilityManager availabilityManager = new AvailabilityManager();

        // Register availability
        availabilityManager.register("Single", 5);
        availabilityManager.register("Double", 3);
        availabilityManager.register("Suite", 2);

        // Display Room Details + Availability
        System.out.println("=== Single Room ===");
        singleRoom.showInfo();
        System.out.println("Available: " + availabilityManager.getCount("Single"));

        System.out.println("\n=== Double Room ===");
        doubleRoom.showInfo();
        System.out.println("Available: " + availabilityManager.getCount("Double"));

        System.out.println("\n=== Suite Room ===");
        suiteRoom.showInfo();
        System.out.println("Available: " + availabilityManager.getCount("Suite"));

        // Update availability
        System.out.println("\nBooking 1 Single Room...");
        availabilityManager.updateCount("Single", -1);

        // Show updated inventory
        System.out.println("\n=== Updated Inventory ===");
        availabilityManager.printAll();

        System.out.println("\nApplication terminated.");
    }
}

// Inventory Manager (Centralized)
class AvailabilityManager {

    private Map<String, Integer> storage;

    public AvailabilityManager() {
        storage = new HashMap<>();
    }

    public void register(String type, int count) {
        storage.put(type, count);
    }

    public int getCount(String type) {
        return storage.getOrDefault(type, 0);
    }

    public void updateCount(String type, int change) {
        int current = storage.getOrDefault(type, 0);
        int updated = current + change;

        if (updated < 0) {
            System.out.println("Not enough rooms for: " + type);
        } else {
            storage.put(type, updated);
        }
    }

    public void printAll() {
        for (String type : storage.keySet()) {
            System.out.println(type + " Rooms Available: " + storage.get(type));
        }
    }
}

// Abstract Base Class
abstract class RoomBase {
    private int beds;
    private double area;
    private double cost;

    public RoomBase(int beds, double area, double cost) {
        this.beds = beds;
        this.area = area;
        this.cost = cost;
    }

    public void showInfo() {
        System.out.println("Beds: " + beds);
        System.out.println("Size: " + area + " sq.ft");
        System.out.println("Price: ₹" + cost);
    }
}

// Concrete Classes
class SingleType extends RoomBase {
    public SingleType() {
        super(1, 200, 3000);
    }
}

class DoubleType extends RoomBase {
    public DoubleType() {
        super(2, 350, 5000);
    }
}

class SuiteType extends RoomBase {
    public SuiteType() {
        super(3, 600, 9000);
    }
}