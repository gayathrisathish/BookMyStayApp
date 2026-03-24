import java.util.*;
import java.util.concurrent.*;

// Represents a booking request
class ReservationRequest {
    private final String reservationId;
    private final String guestName;
    private final String roomType;

    public ReservationRequest(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }

    @Override
    public String toString() {
        return String.format("ReservationRequest[id=%s, guest=%s, room=%s]",
                reservationId, guestName, roomType);
    }
}

// Thread-safe room inventory
class RoomInventory {
    private final Map<String, Integer> availableRooms = new HashMap<>();

    public RoomInventory() {
        availableRooms.put("Standard", 2);
        availableRooms.put("Deluxe", 1);
        availableRooms.put("Suite", 1);
    }

    // Synchronized allocation ensures thread safety
    public synchronized boolean allocateRoom(ReservationRequest request) {
        int available = availableRooms.getOrDefault(request.getRoomType(), 0);
        if (available <= 0) {
            System.out.println("No rooms available for: " + request);
            return false;
        }
        availableRooms.put(request.getRoomType(), available - 1);
        System.out.println("Room allocated: " + request);
        return true;
    }

    public synchronized void printInventory() {
        System.out.println("Current inventory:");
        availableRooms.forEach((room, count) -> System.out.println(room + ": " + count));
    }
}

// Booking processor running in multiple threads
class BookingProcessor implements Runnable {
    private final Queue<ReservationRequest> bookingQueue;
    private final RoomInventory inventory;

    public BookingProcessor(Queue<ReservationRequest> bookingQueue, RoomInventory inventory) {
        this.bookingQueue = bookingQueue;
        this.inventory = inventory;
    }

    @Override
    public void run() {
        while (true) {
            ReservationRequest request;
            synchronized (bookingQueue) { // ensure thread-safe dequeue
                request = bookingQueue.poll();
            }
            if (request == null) break; // no more requests

            inventory.allocateRoom(request);
        }
    }
}

// Demo of concurrent bookings
public class ConcurrentBookingDemo {
    public static void main(String[] args) throws InterruptedException {
        Queue<ReservationRequest> bookingQueue = new LinkedList<>();
        RoomInventory inventory = new RoomInventory();

        // Simulate multiple guests submitting requests concurrently
        bookingQueue.add(new ReservationRequest("R001", "Alice", "Deluxe"));
        bookingQueue.add(new ReservationRequest("R002", "Bob", "Standard"));
        bookingQueue.add(new ReservationRequest("R003", "Charlie", "Standard"));
        bookingQueue.add(new ReservationRequest("R004", "Diana", "Deluxe")); // overbooking attempt
        bookingQueue.add(new ReservationRequest("R005", "Eve", "Suite"));

        // Start multiple threads to process bookings
        int numThreads = 3;
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            Thread t = new Thread(new BookingProcessor(bookingQueue, inventory));
            threads.add(t);
            t.start();
        }

        // Wait for threads to finish
        for (Thread t : threads) {
            t.join();
        }

        System.out.println("\nFinal inventory state:");
        inventory.printInventory();
    }
}