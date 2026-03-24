import java.util.*;

// Main Application
public class StayViewerApp {

    public static void main(String[] args) {

        // Room domain objects
        StayUnit basic = new BasicUnit();
        StayUnit premium = new PremiumUnit();
        StayUnit luxury = new LuxuryUnit();

        // Catalog for searching
        List<StayUnit> catalog = Arrays.asList(basic, premium, luxury);

        // Central stock system
        StockRegistry stockRegistry = new StockRegistry();
        stockRegistry.add("Basic", 4);
        stockRegistry.add("Premium", 0); // unavailable
        stockRegistry.add("Luxury", 2);

        // Read-only explorer
        AvailabilityViewer viewer = new AvailabilityViewer(stockRegistry);

        // Guest views available rooms
        System.out.println("=== Available Stay Options ===");
        viewer.displayAvailable(catalog);

        System.out.println("\nApplication terminated.");
    }
}

// Read-only Search Service
class AvailabilityViewer {

    private StockRegistry stockRegistry;

    public AvailabilityViewer(StockRegistry stockRegistry) {
        this.stockRegistry = stockRegistry;
    }

    public void displayAvailable(List<StayUnit> units) {

        for (StayUnit unit : units) {

            String category = unit.category();

            // Read-only fetch
            int count = stockRegistry.fetch(category);

            // Filter unavailable
            if (count > 0) {
                System.out.println("\n--- " + category + " Option ---");
                unit.printDetails();
                System.out.println("Available: " + count);
            }
        }
    }
}

// Inventory Holder
class StockRegistry {

    private Map<String, Integer> data;

    public StockRegistry() {
        data = new HashMap<>();
    }

    public void add(String key, int value) {
        data.put(key, value);
    }

    public int fetch(String key) {
        return data.getOrDefault(key, 0);
    }
}

// Abstract Domain Model
abstract class StayUnit {

    private int beds;
    private double space;
    private double rate;

    public StayUnit(int beds, double space, double rate) {
        this.beds = beds;
        this.space = space;
        this.rate = rate;
    }

    public void printDetails() {
        System.out.println("Beds: " + beds);
        System.out.println("Size: " + space + " sq.ft");
        System.out.println("Price: ₹" + rate);
    }

    public abstract String category();
}

// Concrete Types
class BasicUnit extends StayUnit {
    public BasicUnit() {
        super(1, 180, 2500);
    }

    public String category() {
        return "Basic";
    }
}

class PremiumUnit extends StayUnit {
    public PremiumUnit() {
        super(2, 320, 4500);
    }

    public String category() {
        return "Premium";
    }
}

class LuxuryUnit extends StayUnit {
    public LuxuryUnit() {
        super(3, 550, 8500);
    }

    public String category() {
        return "Luxury";
    }
}