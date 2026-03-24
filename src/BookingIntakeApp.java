import java.util.*;

// Main Application
public class BookingIntakeApp {

    public static void main(String[] args) {

        // Create booking queue system
        RequestLine requestLine = new RequestLine();

        // Guests submit booking requests
        requestLine.submit(new BookingTicket("Arun", "Basic"));
        requestLine.submit(new BookingTicket("Divya", "Luxury"));
        requestLine.submit(new BookingTicket("Kiran", "Basic"));
        requestLine.submit(new BookingTicket("Meena", "Premium"));

        // Display queued requests (FIFO order)
        System.out.println("=== Booking Requests Queue ===");
        requestLine.showQueue();

        System.out.println("\nApplication terminated.");
    }
}

// Reservation (Represents guest intent)
class BookingTicket {

    private String guestName;
    private String requestedType;

    public BookingTicket(String guestName, String requestedType) {
        this.guestName = guestName;
        this.requestedType = requestedType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRequestedType() {
        return requestedType;
    }
}

// Queue Manager (FIFO Structure)
class RequestLine {

    private Queue<BookingTicket> queue;

    public RequestLine() {
        queue = new LinkedList<>();
    }

    // Accept booking request
    public void submit(BookingTicket ticket) {
        queue.offer(ticket); // FIFO insertion
        System.out.println("Request added: "
                + ticket.getGuestName() + " -> " + ticket.getRequestedType());
    }

    // Display queue (without processing)
    public void showQueue() {
        for (BookingTicket ticket : queue) {
            System.out.println(
                    ticket.getGuestName() + " requested " + ticket.getRequestedType()
            );
        }
    }

    // Peek next request (no removal)
    public BookingTicket nextRequest() {
        return queue.peek();
    }

    // Get total requests
    public int totalRequests() {
        return queue.size();
    }
}