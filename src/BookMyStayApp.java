import java.util.HashMap;
import java.util.Map;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Register room types with initial availability
        inventory.registerRoomType("Single Room", 5);
        inventory.registerRoomType("Double Room", 3);
        inventory.registerRoomType("Suite Room", 2);

        // Display current inventory
        System.out.println("Current Inventory:");
        inventory.displayInventory();

        // Update availability
        System.out.println("\nBooking 1 Double Room...");
        inventory.bookRoom("Double Room");

        System.out.println("Booking 1 Suite Room...");
        inventory.bookRoom("Suite Room");

        // Display updated inventory
        System.out.println("\nUpdated Inventory:");
        inventory.displayInventory();

        System.out.println("\nProgram finished.");
    }
}

/**
 * Class to manage centralized room availability
 */
class RoomInventory {

    private Map<String, Integer> availabilityMap;

    public RoomInventory() {
        availabilityMap = new HashMap<>();
    }

    /**
     * Registers a new room type with initial availability
     */
    public void registerRoomType(String roomType, int availableCount) {
        availabilityMap.put(roomType, availableCount);
    }

    /**
     * Retrieves current availability for a given room type
     */
    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    /**
     * Books a room if available; decreases availability by 1
     */
    public boolean bookRoom(String roomType) {
        int available = getAvailability(roomType);
        if (available > 0) {
            availabilityMap.put(roomType, available - 1);
            return true;
        } else {
            System.out.println("No " + roomType + " available to book!");
            return false;
        }
    }

    /**
     * Displays the current inventory of all room types
     */
    public void displayInventory() {
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " rooms available");
        }
    }
}