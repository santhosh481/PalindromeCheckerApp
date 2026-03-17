import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 3);
        inventory.registerRoomType("Double Room", 2);
        inventory.registerRoomType("Suite Room", 1);

        // Initialize booking queue and simulate guest requests
        BookingQueue bookingQueue = new BookingQueue();
        bookingQueue.submitRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.submitRequest(new Reservation("Charlie", "Suite Room"));
        bookingQueue.submitRequest(new Reservation("Diana", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Eve", "Double Room"));

        // Initialize booking service
        BookingService bookingService = new BookingService(inventory);

        // Process all queued booking requests
        System.out.println("\nProcessing Booking Requests...\n");
        while (bookingQueue.pendingRequests() > 0) {
            Reservation request = bookingQueue.pollNextRequest();
            bookingService.confirmBooking(request);
        }

        System.out.println("\nFinal Inventory:");
        inventory.displayInventory();

        System.out.println("\nProgram finished.");
    }
}

/**
 * BookingService handles safe room allocation
 */
class BookingService {

    private RoomInventory inventory;
    // Tracks allocated room IDs for uniqueness
    private Map<String, Set<String>> allocatedRooms;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        this.allocatedRooms = new HashMap<>();
    }

    /**
     * Confirms a booking request by assigning a unique room ID
     */
    public void confirmBooking(Reservation reservation) {
        String roomType = reservation.getRoomType();
        int available = inventory.getAvailability(roomType);

        if (available <= 0) {
            System.out.println("Cannot confirm booking for " + reservation.getGuestName() +
                    " (" + roomType + ") - No rooms available.");
            return;
        }

        // Generate a unique room ID
        String roomId = generateUniqueRoomId(roomType);

        // Record the assignment
        allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);

        // Decrement inventory immediately
        inventory.decrementAvailability(roomType);

        // Confirm reservation
        System.out.println("Booking Confirmed: " + reservation.getGuestName() +
                " | Room Type: " + roomType + " | Room ID: " + roomId);
    }

    /**
     * Generates a unique room ID for a given room type
     */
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
 * RoomInventory class (centralized state holder)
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

    public void displayInventory() {
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " rooms available");
        }
    }
}

/**
 * BookingQueue class for request intake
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

    public Reservation pollNextRequest() {
        return requestQueue.poll();
    }

    public int pendingRequests() {
        return requestQueue.size();
    }
}

/**
 * Reservation class representing a guest request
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