import java.util.*;

// Main Application
public class AllocationRunner {

    public static void main(String[] args) {

        // Inventory setup
        StockManager stock = new StockManager();
        stock.addStock("Basic", 2);
        stock.addStock("Premium", 1);
        stock.addStock("Luxury", 1);

        // Booking queue
        RequestQueue requestQueue = new RequestQueue();
        requestQueue.addRequest(new BookingOrder("Arun", "Basic"));
        requestQueue.addRequest(new BookingOrder("Divya", "Luxury"));
        requestQueue.addRequest(new BookingOrder("Kiran", "Basic"));
        requestQueue.addRequest(new BookingOrder("Meena", "Premium"));
        requestQueue.addRequest(new BookingOrder("John", "Luxury")); // should fail

        // Booking processor
        AllocationService allocator = new AllocationService(stock);

        System.out.println("\n=== Processing Bookings ===");
        allocator.processRequests(requestQueue);

        System.out.println("\n=== Final Inventory ===");
        stock.display();

        System.out.println("\nApplication terminated.");
    }
}

// Booking Request
class BookingOrder {
    private String guest;
    private String type;

    public BookingOrder(String guest, String type) {
        this.guest = guest;
        this.type = type;
    }

    public String getGuest() {
        return guest;
    }

    public String getType() {
        return type;
    }
}

// FIFO Queue
class RequestQueue {
    private Queue<BookingOrder> queue = new LinkedList<>();

    public void addRequest(BookingOrder order) {
        queue.offer(order);
    }

    public BookingOrder next() {
        return queue.poll(); // removes in FIFO
    }

    public boolean hasRequests() {
        return !queue.isEmpty();
    }
}

// Inventory Service
class StockManager {
    private Map<String, Integer> stock = new HashMap<>();

    public void addStock(String type, int count) {
        stock.put(type, count);
    }

    public int getStock(String type) {
        return stock.getOrDefault(type, 0);
    }

    public void reduceStock(String type) {
        stock.put(type, stock.get(type) - 1);
    }

    public void display() {
        for (String key : stock.keySet()) {
            System.out.println(key + " Available: " + stock.get(key));
        }
    }
}

// Booking Service (Core Logic)
class AllocationService {

    private StockManager stockManager;

    // Track allocated room IDs (global uniqueness)
    private Set<String> assignedRoomIds = new HashSet<>();

    // Track rooms per type
    private Map<String, Set<String>> allocationMap = new HashMap<>();

    public AllocationService(StockManager stockManager) {
        this.stockManager = stockManager;
    }

    public void processRequests(RequestQueue queue) {

        while (queue.hasRequests()) {

            BookingOrder order = queue.next();
            String type = order.getType();

            System.out.println("\nProcessing: " + order.getGuest() + " -> " + type);

            // Check availability
            if (stockManager.getStock(type) > 0) {

                // Generate unique room ID
                String roomId = generateRoomId(type);

                // Ensure uniqueness (extra safety)
                if (!assignedRoomIds.contains(roomId)) {

                    // Record globally
                    assignedRoomIds.add(roomId);

                    // Record per type
                    allocationMap
                            .computeIfAbsent(type, k -> new HashSet<>())
                            .add(roomId);

                    // Update inventory immediately (atomic step)
                    stockManager.reduceStock(type);

                    // Confirm booking
                    System.out.println("Confirmed! Room ID: " + roomId);

                } else {
                    System.out.println("Error: Duplicate room ID detected!");
                }

            } else {
                System.out.println("Rejected: No rooms available");
            }
        }
    }

    // Simple unique ID generator
    private String generateRoomId(String type) {
        return type.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }
}