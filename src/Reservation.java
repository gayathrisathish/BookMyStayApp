import java.util.*;

// Represents a reservation
class Reservation {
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

// Manages room inventory and tracks allocations
class RoomInventory {
    private final Map<String, Integer> availableRooms = new HashMap<>();
    private final Map<String, Stack<String>> allocatedRoomIds = new HashMap<>(); // rollback structure

    public RoomInventory() {
        availableRooms.put("Standard", 2);
        availableRooms.put("Deluxe", 1);
        availableRooms.put("Suite", 1);

        allocatedRoomIds.put("Standard", new Stack<>());
        allocatedRoomIds.put("Deluxe", new Stack<>());
        allocatedRoomIds.put("Suite", new Stack<>());
    }

    // Allocate room and track room ID for rollback
    public void allocateRoom(Reservation reservation) throws Exception {
        String roomType = reservation.getRoomType();
        int available = availableRooms.getOrDefault(roomType, 0);
        if (available <= 0) {
            throw new Exception("No available rooms for type: " + roomType);
        }
        availableRooms.put(roomType, available - 1);
        allocatedRoomIds.get(roomType).push(reservation.getReservationId()); // track allocation
        System.out.println("Allocated room for: " + reservation);
    }

    // Cancel booking and restore inventory
    public void cancelReservation(Reservation reservation) throws Exception {
        String roomType = reservation.getRoomType();
        Stack<String> stack = allocatedRoomIds.get(roomType);

        if (!stack.contains(reservation.getReservationId())) {
            throw new Exception("Cannot cancel: reservation not found or already cancelled - " + reservation.getReservationId());
        }

        // Remove from allocation stack (LIFO)
        Stack<String> tempStack = new Stack<>();
        while (!stack.isEmpty()) {
            String topId = stack.pop();
            if (topId.equals(reservation.getReservationId())) {
                break; // stop at the cancelled reservation
            } else {
                tempStack.push(topId); // hold others temporarily
            }
        }
        while (!tempStack.isEmpty()) {
            stack.push(tempStack.pop()); // restore order of remaining allocations
        }

        // Restore inventory
        availableRooms.put(roomType, availableRooms.get(roomType) + 1);
        System.out.println("Cancelled reservation: " + reservation);
    }

    public void printInventory() {
        System.out.println("Current room inventory:");
        availableRooms.forEach((room, count) -> System.out.println(room + ": " + count));
    }
}

// Maintains booking history
class BookingHistory {
    private final List<Reservation> confirmedBookings = new ArrayList<>();

    public void addReservation(Reservation res) { confirmedBookings.add(res); }
    public void removeReservation(Reservation res) { confirmedBookings.remove(res); }
    public List<Reservation> getAllReservations() { return Collections.unmodifiableList(confirmedBookings); }
}

// Guest creates reservations
class Guest {
    private final String name;

    public Guest(String name) { this.name = name; }
    public Reservation createReservation(String reservationId, String roomType) {
        return new Reservation(reservationId, name, roomType);
    }
}

// Demonstration
public class BookingCancellationDemo {
    public static void main(String[] args) {
        RoomInventory inventory = new RoomInventory();
        BookingHistory history = new BookingHistory();
        Guest alice = new Guest("Alice");
        Guest bob = new Guest("Bob");

        try {
            // Confirm bookings
            Reservation r1 = alice.createReservation("R001", "Deluxe");
            Reservation r2 = bob.createReservation("R002", "Standard");

            inventory.allocateRoom(r1);
            inventory.allocateRoom(r2);

            history.addReservation(r1);
            history.addReservation(r2);

            System.out.println("\nBooking history before cancellation:");
            history.getAllReservations().forEach(System.out::println);
            inventory.printInventory();

            // Cancel a booking
            System.out.println("\nCancelling R001...");
            inventory.cancelReservation(r1);
            history.removeReservation(r1);

            System.out.println("\nBooking history after cancellation:");
            history.getAllReservations().forEach(System.out::println);
            inventory.printInventory();

            // Attempt invalid cancellation
            System.out.println("\nAttempting to cancel R001 again...");
            inventory.cancelReservation(r1); // should throw exception
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}