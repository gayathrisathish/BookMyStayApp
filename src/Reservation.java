import java.time.LocalDateTime;
import java.util.*;

// Represents a reservation
class Reservation {
    private final String reservationId;
    private final String guestName;
    private final String roomType;
    private final LocalDateTime confirmedAt;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.confirmedAt = LocalDateTime.now(); // timestamp of confirmation
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }

    @Override
    public String toString() {
        return String.format("Reservation[id=%s, guest=%s, room=%s, confirmed=%s]",
                reservationId, guestName, roomType, confirmedAt);
    }
}

// Stores confirmed reservations in order
class BookingHistory {
    private final List<Reservation> confirmedBookings = new ArrayList<>();

    // Add a confirmed reservation
    public void addReservation(Reservation reservation) {
        confirmedBookings.add(reservation);
    }

    // Retrieve all reservations in insertion order
    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(confirmedBookings); // read-only access
    }
}

// Generates reports from booking history
class BookingReportService {
    private final BookingHistory bookingHistory;

    public BookingReportService(BookingHistory bookingHistory) {
        this.bookingHistory = bookingHistory;
    }

    // Simple report: count per room type
    public void generateRoomTypeReport() {
        Map<String, Long> report = new HashMap<>();
        for (Reservation res : bookingHistory.getAllReservations()) {
            report.put(res.getRoomType(), report.getOrDefault(res.getRoomType(), 0L) + 1);
        }
        System.out.println("Room Type Summary Report:");
        report.forEach((roomType, count) -> System.out.println(roomType + ": " + count + " bookings"));
    }

    // Print all confirmed bookings
    public void printAllBookings() {
        System.out.println("All Confirmed Reservations:");
        for (Reservation res : bookingHistory.getAllReservations()) {
            System.out.println(res);
        }
    }
}

// Demonstration
public class BookingHistoryDemo {
    public static void main(String[] args) throws InterruptedException {
        BookingHistory history = new BookingHistory();
        BookingReportService reportService = new BookingReportService(history);

        // Simulate confirmed reservations
        Reservation r1 = new Reservation("R001", "Alice", "Deluxe");
        Thread.sleep(100); // simulate time gap
        Reservation r2 = new Reservation("R002", "Bob", "Standard");
        Thread.sleep(100);
        Reservation r3 = new Reservation("R003", "Charlie", "Deluxe");

        // Add confirmed reservations to history
        history.addReservation(r1);
        history.addReservation(r2);
        history.addReservation(r3);

        // Admin retrieves and prints booking history
        reportService.printAllBookings();

        // Generate summary report
        reportService.generateRoomTypeReport();
    }
}