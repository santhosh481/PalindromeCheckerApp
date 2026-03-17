import java.io.*;
import java.util.*;

public class BookMyStayApp {

    private static final String INVENTORY_FILE = "inventory.ser";
    private static final String HISTORY_FILE = "booking_history.ser";

    public static void main(String[] args) {

        // Load persisted state if available
        RoomInventory inventory = PersistenceService.loadInventory(INVENTORY_FILE);
        BookingHistory bookingHistory = PersistenceService.loadBookingHistory(HISTORY_FILE);

        if (inventory == null) {
            inventory = new RoomInventory();
            inventory.registerRoomType("Single Room", 2);
            inventory.registerRoomType("Double Room", 1);
        }

        if (bookingHistory == null) {
            bookingHistory = new BookingHistory();
        }

        BookingService bookingService = new BookingService(inventory);

        // Example bookings
        Reservation res1 = new Reservation("Alice", "Single Room");
        Reservation res2 = new Reservation("Bob", "Double Room");

        bookingService.confirmBooking(res1);
        bookingService.confirmBooking(res2);

        bookingHistory.recordReservation(res1);
        bookingHistory.recordReservation(res2);

        System.out.println("\nCurrent Inventory State:");
        inventory.displayInventory();

        System.out.println("\nCurrent Booking History:");
        for (Reservation res : bookingHistory.getAllReservations()) {
            System.out.println(res.getGuestName() + " | " + res.getRoomType() +
                    " | Room ID: " + res.getRoomId());
        }

        // Persist state to files
        PersistenceService.saveInventory(inventory, INVENTORY_FILE);
        PersistenceService.saveBookingHistory(bookingHistory, HISTORY_FILE);

        System.out.println("\nState saved successfully. Application can be restarted safely.");
    }
}

/**
 * Service for persisting and restoring system state
 */
class PersistenceService {

    public static void saveInventory(RoomInventory inventory, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(inventory);
        } catch (IOException e) {
            System.err.println("Failed to save inventory: " + e.getMessage());
        }
    }

    public static RoomInventory loadInventory(String fileName) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return (RoomInventory) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No persisted inventory found, starting fresh.");
            return null;
        }
    }

    public static void saveBookingHistory(BookingHistory history, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(history);
        } catch (IOException e) {
            System.err.println("Failed to save booking history: " + e.getMessage());
        }
    }

    public static BookingHistory loadBookingHistory(String fileName) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return (BookingHistory) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No persisted booking history found, starting fresh.");
            return null;
        }
    }
}

/**
 * Inventory class (Serializable)
 */
class RoomInventory implements Serializable {

    private static final long serialVersionUID = 1L;
    private final Map<String, Integer> availabilityMap;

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
        if (current <= 0) throw new IllegalStateException("No rooms available to decrement.");
        availabilityMap.put(roomType, current - 1);
    }

    public void displayInventory() {
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " rooms available");
        }
    }
}

/**
 * Booking history (Serializable)
 */
class BookingHistory implements Serializable {

    private static final long serialVersionUID = 1L;
    private final List<Reservation> confirmedReservations;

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

/**
 * Booking service
 */
class BookingService {

    private final RoomInventory inventory;
    private final Map<String, Set<String>> allocatedRooms;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        allocatedRooms = new HashMap<>();
    }

    public void confirmBooking(Reservation reservation) {
        String roomType = reservation.getRoomType();
        int available = inventory.getAvailability(roomType);
        if (available <= 0) {
            System.out.println("Booking Failed: " + reservation.getGuestName() +
                    " | " + roomType + " - No rooms available");
            return;
        }

        inventory.decrementAvailability(roomType);
        String roomId = generateUniqueRoomId(roomType);
        allocatedRooms.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);
        reservation.setRoomId(roomId);

        System.out.println("Booking Confirmed: " + reservation.getGuestName() +
                " | " + roomType + " | Room ID: " + roomId);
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
 * Reservation class (Serializable)
 */
class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;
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