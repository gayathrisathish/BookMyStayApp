import java.util.*;

// Represents an individual optional offering
class AddOnService {
    private final String name;
    private final double cost;

    public AddOnService(String name, double cost) {
        this.name = name;
        this.cost = cost;
    }

    public String getName() { return name; }
    public double getCost() { return cost; }

    @Override
    public String toString() {
        return name + " ($" + cost + ")";
    }
}

// Manages services associated with reservations
class AddOnServiceManager {
    private final Map<String, List<AddOnService>> reservationServices = new HashMap<>();

    // Add services to a reservation
    public void addServices(String reservationId, List<AddOnService> services) {
        reservationServices.computeIfAbsent(reservationId, k -> new ArrayList<>())
                .addAll(services);
    }

    // Retrieve services for a reservation
    public List<AddOnService> getServices(String reservationId) {
        return reservationServices.getOrDefault(reservationId, Collections.emptyList());
    }

    // Calculate total additional cost for a reservation
    public double calculateAdditionalCost(String reservationId) {
        return getServices(reservationId).stream()
                .mapToDouble(AddOnService::getCost)
                .sum();
    }
}

// Represents a guest who selects services
class Guest {
    private final String name;

    public Guest(String name) { this.name = name; }

    public void selectServices(String reservationId, List<AddOnService> services, AddOnServiceManager manager) {
        manager.addServices(reservationId, services);
    }
}

// Demo of the system
public class BookingWithAddOns {
    public static void main(String[] args) {
        AddOnService breakfast = new AddOnService("Breakfast", 15.0);
        AddOnService airportPickup = new AddOnService("Airport Pickup", 50.0);
        AddOnService spa = new AddOnService("Spa Access", 30.0);

        AddOnServiceManager serviceManager = new AddOnServiceManager();
        Guest guest = new Guest("Alice");

        // Guest selects add-on services for reservation R001
        guest.selectServices("R001", List.of(breakfast, spa), serviceManager);

        System.out.println("Services for R001: " + serviceManager.getServices("R001"));
        System.out.println("Additional cost: $" + serviceManager.calculateAdditionalCost("R001"));

        // Adding more services later
        guest.selectServices("R001", List.of(airportPickup), serviceManager);
        System.out.println("Updated services for R001: " + serviceManager.getServices("R001"));
        System.out.println("Updated additional cost: $" + serviceManager.calculateAdditionalCost("R001"));
    }
}