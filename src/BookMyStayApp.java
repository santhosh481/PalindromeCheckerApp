import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 2);
        inventory.registerRoomType("Double Room", 1);

        // Initialize booking queue
        BookingQueue bookingQueue = new BookingQueue();
        bookingQueue.submitRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.submitRequest(new Reservation("Charlie", "Penthouse")); // Invalid room type
        bookingQueue.submitRequest(new Reservation("Diana", "Double Room"));  // Exceeds inventory

        // Initialize booking service with validator
        BookingService bookingService = new BookingService(inventory);

        // Process booking requests with fail-fast validation
        while (bookingQueue.pendingRequests() > 0) {
            Reservation reservation = bookingQueue.pollNextRequest();
            try {
                BookingValidator.validateReservation(reservation, inventory);
                bookingService.confirmBooking(reservation);
            } catch (InvalidBookingException ex) {
                System.out.println("Booking Failed for " + reservation.getGuestName() +
                        " (" + reservation.getRoomType() + "): " + ex.getMessage());
            }
        }

        System.out.println("\nFinal Inventory State:");
        inventory.displayInventory();

        System.out.println("\nProgram finished safely.");
    }
}

/**
 * Validator class for booking requests
 */
class BookingValidator {

    /**
     * Validates reservation input and system state
     * @throws InvalidBookingException if input is invalid or inventory insufficient
     */
    public static void validateReservation(Reservation reservation, RoomInventory inventory)
            throws InvalidBookingException {

        if (reservation.getGuestName() == null || reservation.getGuestName().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty.");
        }

        if (reservation.getRoomType() == null || reservation.getRoomType().isEmpty()) {
            throw new InvalidBookingException("Room type cannot be empty.");
        }

        if (!inventory.isRoomTypeRegistered(reservation.getRoomType())) {
            throw new InvalidBookingException("Room type '" + reservation.getRoomType() + "' does not exist.");
        }

        if (inventory.getAvailability(reservation.getRoomType()) <= 0) {
            throw new InvalidBookingException("No available rooms of type '" + reservation.getRoomType() + "'.");
        }
    }
}

/**
 * Custom exception for invalid bookings
 */
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

/**
 * Simplified inventory class with validation support
 */
class RoomInventory {

    private Map<String, Integer> availabilityMap;

    public RoomInventory() {
        availabilityMap = new HashMap<>();
    }

    public void registerRoomType(String roomType, int availableCount) {
        availabilityMap.put(roomType, availableCount);
    }

    public boolean isRoomTypeRegistered(String roomType) {
        return availabilityMap.containsKey(roomType);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public void decrementAvailability(String roomType) {
        int current = getAvailability(roomType);
        if (current <= 0) {
            throw new IllegalStateException("Cannot decrement inventory below zero for room type: " + roomType);
        }
        availabilityMap.put(roomType, current - 1);
    }

    public void displayInventory() {
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " rooms available");
        }
    }
}

/**
 * Queue for booking requests
 */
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

/**
 * Booking service performing safe allocation
 */
class BookingService {

    private RoomInventory inventory;
    private Map<String, Set<String>> allocatedRooms;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        this.allocatedRooms = new HashMap<>();
    }

    public void confirmBooking(Reservation reservation) {
        String roomType = reservation.getRoomType();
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