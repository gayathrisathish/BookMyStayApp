public class InvalidBookingException {
}
import java.util.*;

// Custom exception for invalid bookings
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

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
        return String.format("Reservation[id=%s, guest=%s, room=%s]",
                reservationId, guestName, roomType);
    }
}

// Manages room inventory and validates bookings
class RoomInventory {
    private final Map<String, Integer> availableRooms = new HashMap<>();

    public RoomInventory() {
        // Initialize inventory for each room type
        availableRooms.put("Standard", 2);
        availableRooms.put("Deluxe", 1);
        availableRooms.put("Suite", 1);
    }

    // Validate reservation before confirming
    public void validateReservation(Reservation reservation) throws InvalidBookingException {
        String roomType = reservation.getRoomType();
        if (!availableRooms.containsKey(roomType)) {
            throw new InvalidBookingException("Invalid room type: " + roomType);
        }
        int available = availableRooms.get(roomType);
        if (available <= 0) {
            throw new InvalidBookingException("No available rooms for type: " + roomType);
        }
    }

    // Confirm booking and update inventory
    public void confirmReservation(Reservation reservation) throws InvalidBookingException {
        validateReservation(reservation);
        String roomType = reservation.getRoomType();
        availableRooms.put(roomType, availableRooms.get(roomType) - 1);
        System.out.println("Reservation confirmed: " + reservation);
    }

    // Display current inventory state
    public void printInventory() {
        System.out.println("Current room inventory:");
        availableRooms.forEach((room, count) -> System.out.println(room + ": " + count));
    }
}

// Guest provides booking input
class Guest {
    private final String name;

    public Guest(String name) {
        this.name = name;
    }

    public Reservation createReservation(String reservationId, String roomType) {
        return new Reservation(reservationId, name, roomType);
    }
}

// Demonstration with validation and error handling
public class BookingValidationDemo {
    public static void main(String[] args) {
        RoomInventory inventory = new RoomInventory();
        Guest alice = new Guest("Alice");
        Guest bob = new Guest("Bob");
        Guest charlie = new Guest("Charlie");

        List<Reservation> reservations = Arrays.asList(
                alice.createReservation("R001", "Deluxe"),
                bob.createReservation("R002", "Standard"),
                charlie.createReservation("R003", "Presidential") // Invalid room type
        );

        for (Reservation res : reservations) {
            try {
                inventory.confirmReservation(res);
            } catch (InvalidBookingException e) {
                System.err.println("Booking failed for " + res.getGuestName() + ": " + e.getMessage());
            }
        }

        // Attempt to overbook a room type
        try {
            Reservation overbook = bob.createReservation("R004", "Deluxe");
            inventory.confirmReservation(overbook); // Should fail, only 1 Deluxe room exists
        } catch (InvalidBookingException e) {
            System.err.println("Booking failed: " + e.getMessage());
        }

        inventory.printInventory(); // Verify inventory remains valid
    }
}