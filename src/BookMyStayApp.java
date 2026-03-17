import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize inventory and booking service
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 2);
        inventory.registerRoomType("Double Room", 1);

        BookingService bookingService = new BookingService(inventory);
        BookingHistory bookingHistory = new BookingHistory();

        // Confirm initial bookings
        Reservation res1 = new Reservation("Alice", "Single Room");
        Reservation res2 = new Reservation("Bob", "Double Room");
        bookingService.confirmBooking(res1);
        bookingService.confirmBooking(res2);

        // Add confirmed bookings to history
        bookingHistory.recordReservation(res1);
        bookingHistory.recordReservation(res2);

        // Initialize cancellation service
        CancellationService cancellationService = new CancellationService(bookingService, inventory, bookingHistory);

        // Guest requests cancellations
        System.out.println("\nAttempting Cancellations:");
        cancellationService.cancelReservation(res1); // Valid cancellation
        cancellationService.cancelReservation(res2); // Valid cancellation
        cancellationService.cancelReservation(res2); // Already cancelled

        // Display final state
        System.out.println("\nFinal Inventory State:");
        inventory.displayInventory();

        System.out.println("\nFinal Booking History:");
        for (Reservation res : bookingHistory.getAllReservations()) {
            System.out.println(res.getGuestName() + " | " + res.getRoomType() +
                    " | Room ID: " + res.getRoomId() + " | Cancelled: " + res.isCancelled());
        }
    }
}

/**
 * Cancellation Service
 */
class CancellationService {

    private BookingService bookingService;
    private RoomInventory inventory;
    private BookingHistory history;
    private Stack<String> releasedRoomIds; // Tracks recently released rooms

    public CancellationService(BookingService bookingService, RoomInventory inventory, BookingHistory history) {
        this.bookingService = bookingService;
        this.inventory = inventory;
        this.history = history;
        releasedRoomIds = new Stack<>();
    }

    /**
     * Cancels a confirmed reservation safely
     */
    public void cancelReservation(Reservation reservation) {

        if (reservation.getRoomId() == null || reservation.isCancelled()) {
            System.out.println("Cannot cancel reservation for " + reservation.getGuestName() +
                    " (" + reservation.getRoomType() + ") - Reservation not found or already cancelled.");
            return;
        }

        String roomId = reservation.getRoomId();
        releasedRoomIds.push(roomId); // Track rollback

        // Restore inventory
        inventory.incrementAvailability(reservation.getRoomType());

        // Remove allocation from booking service
        bookingService.releaseRoom(reservation.getRoomType(), roomId);

        // Mark reservation as cancelled
        reservation.setCancelled(true);

        System.out.println("Booking Cancelled: " + reservation.getGuestName() +
                " | Room Type: " + reservation.getRoomType() +
                " | Room ID: " + roomId);
    }
}

/**
 * Reservation class with cancellation flag
 */
class Reservation {

    private String guestName;
    private String roomType;
    private String roomId;
    private boolean cancelled;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.cancelled = false;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
    public boolean isCancelled() { return cancelled; }

    public void setRoomId(String roomId) { this.roomId = roomId; }
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
}

/**
 * Inventory class supporting increment on cancellation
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
        if (current <= 0) throw new IllegalStateException("Cannot decrement below zero");
        availabilityMap.put(roomType, current - 1);
    }

    public void incrementAvailability(String roomType) {
        int current = getAvailability(roomType);
        availabilityMap.put(roomType, current + 1);
    }

    public void displayInventory() {
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " rooms available");
        }
    }
}

/**
 * Booking Service with room allocation tracking
 */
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

    public void releaseRoom(String roomType, String roomId) {
        Set<String> allocated = allocatedRooms.get(roomType);
        if (allocated != null) {
            allocated.remove(roomId);
        }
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
 * BookingHistory tracks confirmed reservations
 */
class BookingHistory {

    private List<Reservation> confirmedReservations;

    public BookingHistory() {
        confirmedReservations = new ArrayList<>();
    }

    public void recordReservation(Reservation reservation) {
        confirmedReservations.add(reservation);
    }

    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(confirmedReservations);
    }
}