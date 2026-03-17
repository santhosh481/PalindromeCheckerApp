import java.util.Queue;
import java.util.LinkedList;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize booking request queue
        BookingQueue bookingQueue = new BookingQueue();

        // Simulate guests submitting booking requests
        bookingQueue.submitRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.submitRequest(new Reservation("Charlie", "Suite Room"));
        bookingQueue.submitRequest(new Reservation("Diana", "Single Room"));

        // Display queued requests
        System.out.println("Current Booking Queue (arrival order):");
        bookingQueue.displayQueue();

        System.out.println("\nRequests are safely queued for later processing.\nProgram finished.");
    }
}

/**
 * Class representing a guest's booking request
 */
class Reservation {

    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
}

/**
 * Class managing booking request intake using a FIFO queue
 */
class BookingQueue {

    private Queue<Reservation> requestQueue;

    public BookingQueue() {
        requestQueue = new LinkedList<>();
    }

    /**
     * Submit a new booking request (added to the end of the queue)
     */
    public void submitRequest(Reservation reservation) {
        requestQueue.add(reservation);
        System.out.println("Booking request received from " + reservation.getGuestName() + " for " + reservation.getRoomType());
    }

    /**
     * Display all queued requests in arrival order
     */
    public void displayQueue() {
        int position = 1;
        for (Reservation reservation : requestQueue) {
            System.out.println(position + ". Guest: " + reservation.getGuestName() +
                    " | Room Type: " + reservation.getRoomType());
            position++;
        }
    }

    /**
     * Peek at the next request without removing it (ready for allocation)
     */
    public Reservation peekNextRequest() {
        return requestQueue.peek();
    }

    /**
     * Retrieve and remove the next request from the queue
     * (used during actual booking allocation)
     */
    public Reservation pollNextRequest() {
        return requestQueue.poll();
    }

    /**
     * Check the number of requests waiting
     */
    public int pendingRequests() {
        return requestQueue.size();
    }
}