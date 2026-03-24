import java.io.*;
import java.util.*;

// Represents a reservation and is serializable
class Reservation3 implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String reservationId;
    private final String guestName;
    private final String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }

    @Override
    public String toString() {
        return String.format("Reservation[id=%s, guest=%s, room=%s]", reservationId, guestName, roomType);
    }
}

// Serializable room inventory
class RoomInventory implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String, Integer> availableRooms = new HashMap<>();

    public RoomInventory() {
        availableRooms.put("Standard", 2);
        availableRooms.put("Deluxe", 1);
        availableRooms.put("Suite", 1);
    }

    public boolean allocateRoom(String roomType) {
        int available = availableRooms.getOrDefault(roomType, 0);
        if (available <= 0) return false;
        availableRooms.put(roomType, available - 1);
        return true;
    }

    public void releaseRoom(String roomType) {
        availableRooms.put(roomType, availableRooms.getOrDefault(roomType, 0) + 1);
    }

    public void printInventory() {
        System.out.println("Current inventory:");
        availableRooms.forEach((room, count) -> System.out.println(room + ": " + count));
    }
}

// Stores booking history and is serializable
class BookingHistory implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Reservation> reservations = new ArrayList<>();

    public void addReservation(Reservation res) { reservations.add(res); }
    public void removeReservation(Reservation res) { reservations.remove(res); }
    public List<Reservation> getAllReservations() { return Collections.unmodifiableList(reservations); }

    public void printAllBookings() {
        System.out.println("Booking history:");
        reservations.forEach(System.out::println);
    }
}

// Handles saving and loading system state
class PersistenceService {
    private final String filename;

    public PersistenceService(String filename) { this.filename = filename; }

    // Save booking history and inventory to file
    public void saveState(BookingHistory history, RoomInventory inventory) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(history);
            out.writeObject(inventory);
            System.out.println("System state saved to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving system state: " + e.getMessage());
        }
    }

    // Load booking history and inventory from file
    public State loadState() {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("No saved state found. Starting fresh.");
            return new State(new BookingHistory(), new RoomInventory());
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            BookingHistory history = (BookingHistory) in.readObject();
            RoomInventory inventory = (RoomInventory) in.readObject();
            System.out.println("System state restored from " + filename);
            return new State(history, inventory);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading system state: " + e.getMessage());
            System.out.println("Starting with fresh state.");
            return new State(new BookingHistory(), new RoomInventory());
        }
    }

    // Helper class to hold both restored objects
    public static class State {
        public final BookingHistory history;
        public final RoomInventory inventory;

        public State(BookingHistory history, RoomInventory inventory) {
            this.history = history;
            this.inventory = inventory;
        }
    }
}

// Demonstration
public class BookingPersistenceDemo {
    public static void main(String[] args) {
        String persistenceFile = "system_state.dat";
        PersistenceService persistence = new PersistenceService(persistenceFile);

        // Load previous state
        PersistenceService.State state = persistence.loadState();
        BookingHistory history = state.history;
        RoomInventory inventory = state.inventory;

        // Simulate new bookings
        Reservation r1 = new Reservation("R001", "Alice", "Deluxe");
        Reservation r2 = new Reservation("R002", "Bob", "Standard");

        if (inventory.allocateRoom(r1.getRoomType())) history.addReservation(r1);
        if (inventory.allocateRoom(r2.getRoomType())) history.addReservation(r2);

        System.out.println("\nAfter new bookings:");
        history.printAllBookings();
        inventory.printInventory();

        // Save state before shutdown
        persistence.saveState(history, inventory);

        // Simulate restart by loading state again
        System.out.println("\nSimulating system restart...");
        state = persistence.loadState();
        history = state.history;
        inventory = state.inventory;

        System.out.println("\nRecovered system state:");
        history.printAllBookings();
        inventory.printInventory();
    }
}