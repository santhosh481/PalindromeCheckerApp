import java.util.*;
import java.util.concurrent.*;

public class BookMyStayApp {

    public static void main(String[] args) throws InterruptedException {

        // Shared resources
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 2);
        inventory.registerRoomType("Double Room", 1);

        BookingQueue bookingQueue = new BookingQueue();

        // Multiple guests submit requests concurrently
        bookingQueue.submitRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.submitRequest(new Reservation("Charlie", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Diana", "Single Room"));

        // Thread pool simulating concurrent processing
        ExecutorService executor = Executors.newFixedThreadPool(3);
        BookingService bookingService = new BookingService(inventory);

        System.out.println("\n=== Processing Booking Requests Concurrently ===");
        while (bookingQueue.pendingRequests() > 0) {
            Reservation reservation = bookingQueue.pollNextRequest();
            executor.submit(() -> {
                bookingService.confirmBookingThreadSafe(reservation);
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("\nFinal Inventory State:");
        inventory.displayInventory();
    }
}

/**
 * RoomInventory supporting synchronized access
 */
class RoomInventory {

    private final Map<String, Integer> availabilityMap;

    public RoomInventory() {
        availabilityMap = new HashMap<>();
    }

    public void registerRoomType(String roomType, int availableCount) {
        availabilityMap.put(roomType, availableCount);
    }

    public synchronized int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public synchronized boolean decrementAvailability(String roomType) {
        int current = getAvailability(roomType);
        if (current <= 0) return false;
        availabilityMap.put(roomType, current - 1);
        return true;
    }

    public void displayInventory() {
        synchronized (this) {
            for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue() + " rooms available");
            }
        }
    }
}

/**
 * Thread-safe booking service
 */
class BookingService {

    private final RoomInventory inventory;
    private final Map<String, Set<String>> allocatedRooms;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        allocatedRooms = new ConcurrentHashMap<>();
    }

    /**
     * Thread-safe booking method
     */
    public void confirmBookingThreadSafe(Reservation reservation) {
        synchronized (this) { // Critical section
            String roomType = reservation.getRoomType();
            if (inventory.decrementAvailability(roomType)) {
                String roomId = generateUniqueRoomId(roomType);
                allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);
                reservation.setRoomId(roomId);
                System.out.println("Booking Confirmed (Thread " + Thread.currentThread().getName() + "): "
                        + reservation.getGuestName() + " | Room Type: " + roomType
                        + " | Room ID: " + roomId);
            } else {
                System.out.println("Booking Failed (Thread " + Thread.currentThread().getName() + "): "
                        + reservation.getGuestName() + " | Room Type: " + roomType
                        + " - No rooms available");
            }
        }
    }

    private String generateUniqueRoomId(String roomType) {
        Set<String> assignedIds = allocatedRooms.getOrDefault(roomType, new HashSet<>());
        int id = 1;
        String roomId = roomType.substring(0,1).toUpperCase() + id;
        while (assignedIds.contains(roomId)) {
            id++;
            roomId = roomType.substring(0,1).toUpperCase() + id;
        }
        return roomId;
    }
}

/**
 * Simple booking queue
 */
class BookingQueue {

    private final Queue<Reservation> requestQueue;

    public BookingQueue() {
        requestQueue = new LinkedList<>();
    }

    public void submitRequest(Reservation reservation) {
        requestQueue.add(reservation);
        System.out.println("Booking request submitted: " + reservation.getGuestName() + " | " + reservation.getRoomType());
    }

    public Reservation pollNextRequest() {
        return requestQueue.poll();
    }

    public int pendingRequests() {
        return requestQueue.size();
    }
}

/**
 * Reservation class
 */
class Reservation {

    private final String guestName;
    private final String roomType;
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