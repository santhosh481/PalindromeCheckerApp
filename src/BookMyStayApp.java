import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize core booking system
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 2);
        inventory.registerRoomType("Double Room", 1);

        BookingQueue bookingQueue = new BookingQueue();
        bookingQueue.submitRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.submitRequest(new Reservation("Charlie", "Single Room"));

        BookingService bookingService = new BookingService(inventory);

        // Initialize booking history
        BookingHistory bookingHistory = new BookingHistory();

        // Process booking requests
        while (bookingQueue.pendingRequests() > 0) {
            Reservation reservation = bookingQueue.pollNextRequest();
            bookingService.confirmBooking(reservation);
            // Add to booking history only if confirmed
            if (reservation.getRoomId() != null) {
                bookingHistory.recordReservation(reservation);
            }
        }

        // Initialize reporting service
        BookingReportService reportService = new BookingReportService(bookingHistory);

        // Admin requests report
        System.out.println("\n=== Booking History Report ===");
        reportService.printAllReservations();
        reportService.printSummaryByRoomType();

        System.out.println("\nProgram finished.");
    }
}

/**
 * BookingHistory stores confirmed reservations in insertion order
 */
class BookingHistory {

    private List<Reservation> confirmedReservations;

    public BookingHistory() {
        confirmedReservations = new ArrayList<>();
    }

    /**
     * Record a confirmed reservation
     */
    public void recordReservation(Reservation reservation) {
        confirmedReservations.add(reservation);
    }

    /**
     * Retrieve all confirmed reservations
     */
    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(confirmedReservations);
    }
}

/**
 * BookingReportService generates summaries and reports from booking history
 */
class BookingReportService {

    private BookingHistory history;

    public BookingReportService(BookingHistory history) {
        this.history = history;
    }

    /**
     * Print all reservations in chronological order
     */
    public void printAllReservations() {
        List<Reservation> reservations = history.getAllReservations();
        for (Reservation res : reservations) {
            System.out.println("Guest: " + res.getGuestName() +
                    " | Room Type: " + res.getRoomType() +
                    " | Room ID: " + res.getRoomId());
        }
    }

    /**
     * Print summary of bookings grouped by room type
     */
    public void printSummaryByRoomType() {
        Map<String, Integer> summary = new HashMap<>();
        for (Reservation res : history.getAllReservations()) {
            summary.put(res.getRoomType(), summary.getOrDefault(res.getRoomType(), 0) + 1);
        }
        System.out.println("\nBooking Summary by Room Type:");
        for (Map.Entry<String, Integer> entry : summary.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " booking(s)");
        }
    }
}

/**
 * Core booking and inventory classes (simplified)
 */
class RoomInventory {

    private Map<String, Integer> availabilityMap;

    public RoomInventory() {
        availabilityMap = new HashMap<>();
    }

    public void registerRoomType(String roomType, int availableCount) {
        availabilityMap.put(roomType, availableCount);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public void decrementAvailability(String roomType) {
        int current = getAvailability(roomType);
        if (current > 0) {
            availabilityMap.put(roomType, current - 1);
        }
    }
}

class BookingQueue {

    private Queue<Reservation> requestQueue;

    public BookingQueue() {
        requestQueue = new LinkedList<>();
    }

    public void submitRequest(Reservation reservation) {
        requestQueue.add(reservation);
        System.out.println("Booking request received from " + reservation.getGuestName() +
                " for " + reservation.getRoomType());
    }

    public Reservation pollNextRequest() { return requestQueue.poll(); }
    public int pendingRequests() { return requestQueue.size(); }
}

class BookingService {

    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        allocatedRooms = new HashMap<>();
    }

    public void confirmBooking(Reservation reservation) {
        String roomType = reservation.getRoomType();
        int available = inventory.getAvailability(roomType);
        if (available <= 0) {
            System.out.println("Cannot confirm booking for " + reservation.getGuestName() +
                    " (" + roomType + ") - No rooms available.");
            return;
        }
        String roomId = generateUniqueRoomId(roomType);
        allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);
        inventory.decrementAvailability(roomType);
        reservation.setRoomId(roomId);
        System.out.println("Booking Confirmed: " + reservation.getGuestName() +
                " | Room Type: " + roomType + " | Room ID: " + roomId);
    }

    private String generateUniqueRoomId(String roomType) {
        Set<String> assignedIds = allocatedRooms.getOrDefault(roomType, new HashSet<>());
        int id = 1;
        String roomId = roomType.substring(0, 1).toUpperCase() + id;
        while (assignedIds.contains(roomId)) {
            id++;
            roomId = roomType.substring(0, 1).toUpperCase() + id;
        }
        return roomId;
    }
}

/**
 * Reservation class includes roomId for allocation tracking
 */
class Reservation {

    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
}