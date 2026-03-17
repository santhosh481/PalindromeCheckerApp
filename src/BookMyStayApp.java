import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 5);
        inventory.registerRoomType("Double Room", 0); // No availability
        inventory.registerRoomType("Suite Room", 2);

        // Initialize room objects
        Room singleRoom = new SingleRoom(1, 1, 50, 100);
        Room doubleRoom = new DoubleRoom(2, 2, 70, 180);
        Room suiteRoom = new SuiteRoom(3, 3, 120, 300);

        // Map room type name to room object
        Map<String, Room> roomMap = new HashMap<>();
        roomMap.put("Single Room", singleRoom);
        roomMap.put("Double Room", doubleRoom);
        roomMap.put("Suite Room", suiteRoom);

        // Perform guest search
        SearchService searchService = new SearchService(inventory, roomMap);
        searchService.displayAvailableRooms();

        System.out.println("\nProgram finished.");
    }
}

/**
 * SearchService handles read-only room searches for guests
 */
class SearchService {

    private RoomInventory inventory;
    private Map<String, Room> roomMap;

    public SearchService(RoomInventory inventory, Map<String, Room> roomMap) {
        this.inventory = inventory;
        this.roomMap = roomMap;
    }

    /**
     * Displays rooms with availability > 0 along with details
     */
    public void displayAvailableRooms() {
        System.out.println("Available Rooms:");

        for (Map.Entry<String, Room> entry : roomMap.entrySet()) {
            String roomType = entry.getKey();
            int available = inventory.getAvailability(roomType);

            if (available > 0) {
                Room room = entry.getValue();
                room.displayDetails();
                System.out.println("Available: " + available + " rooms\n");
            }
        }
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

    // Booking methods omitted to maintain read-only search focus
}

/**
 * Abstract Room class
 */
abstract class Room {

    private int roomNumber;
    private int numberOfBeds;
    private int sizeInSqFt;
    private double pricePerNight;

    public Room(int roomNumber, int numberOfBeds, int sizeInSqFt, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.numberOfBeds = numberOfBeds;
        this.sizeInSqFt = sizeInSqFt;
        this.pricePerNight = pricePerNight;
    }

    public int getRoomNumber() { return roomNumber; }
    public int getNumberOfBeds() { return numberOfBeds; }
    public int getSizeInSqFt() { return sizeInSqFt; }
    public double getPricePerNight() { return pricePerNight; }

    public abstract void displayDetails();
}

/**
 * Concrete Room Types
 */
class SingleRoom extends Room {
    public SingleRoom(int roomNumber, int beds, int size, double price) { super(roomNumber, beds, size, price); }
    @Override
    public void displayDetails() {
        System.out.println("Room Type: Single Room");
        System.out.println("Room Number: " + getRoomNumber());
        System.out.println("Beds: " + getNumberOfBeds());
        System.out.println("Size: " + getSizeInSqFt() + " sq ft");
        System.out.println("Price per Night: $" + getPricePerNight());
    }
}

class DoubleRoom extends Room {
    public DoubleRoom(int roomNumber, int beds, int size, double price) { super(roomNumber, beds, size, price); }
    @Override
    public void displayDetails() {
        System.out.println("Room Type: Double Room");
        System.out.println("Room Number: " + getRoomNumber());
        System.out.println("Beds: " + getNumberOfBeds());
        System.out.println("Size: " + getSizeInSqFt() + " sq ft");
        System.out.println("Price per Night: $" + getPricePerNight());
    }
}

class SuiteRoom extends Room {
    public SuiteRoom(int roomNumber, int beds, int size, double price) { super(roomNumber, beds, size, price); }
    @Override
    public void displayDetails() {
        System.out.println("Room Type: Suite Room");
        System.out.println("Room Number: " + getRoomNumber());
        System.out.println("Beds: " + getNumberOfBeds());
        System.out.println("Size: " + getSizeInSqFt() + " sq ft");
        System.out.println("Price per Night: $" + getPricePerNight());
    }
}