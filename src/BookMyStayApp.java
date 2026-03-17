import java.util.*;

public class BookMyStayApp {

    public static void main(String[] args) {

        // Initialize core booking system
        RoomInventory inventory = new RoomInventory();
        inventory.registerRoomType("Single Room", 3);
        inventory.registerRoomType("Double Room", 2);

        BookingQueue bookingQueue = new BookingQueue();
        bookingQueue.submitRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.submitRequest(new Reservation("Bob", "Double Room"));

        BookingService bookingService = new BookingService(inventory);

        // Process reservations
        List<Reservation> confirmedReservations = new ArrayList<>();
        while (bookingQueue.pendingRequests() > 0) {
            Reservation reservation = bookingQueue.pollNextRequest();
            bookingService.confirmBooking(reservation);
            confirmedReservations.add(reservation);
        }

        // Initialize add-on service manager
        AddOnServiceManager serviceManager = new AddOnServiceManager();

        // Guest selects optional services
        serviceManager.addService(confirmedReservations.get(0).getRoomId(), new Service("Breakfast", 20));
        serviceManager.addService(confirmedReservations.get(0).getRoomId(), new Service("Spa", 50));
        serviceManager.addService(confirmedReservations.get(1).getRoomId(), new Service("Airport Pickup", 30));

        // Display reservations with add-on services
        System.out.println("\nReservations with Add-On Services:");
        for (Reservation reservation : confirmedReservations) {
            System.out.println("Reservation: " + reservation.getGuestName() + " | Room: " +
                    reservation.getRoomType() + " | Room ID: " + reservation.getRoomId());

            List<Service> services = serviceManager.getServicesForReservation(reservation.getRoomId());
            if (services != null && !services.isEmpty()) {
                System.out.println("  Selected Services:");
                double totalAddOnCost = 0;
                for (Service service : services) {
                    System.out.println("    - " + service.getName() + " ($" + service.getCost() + ")");
                    totalAddOnCost += service.getCost();
                }
                System.out.println("  Total Add-On Cost: $" + totalAddOnCost);
            } else {
                System.out.println("  No add-on services selected.");
            }
            System.out.println();
        }

        System.out.println("Program finished.");
    }
}

/**
 * Add-On Service class
 */
class Service {

    private String name;
    private double cost;

    public Service(String name, double cost) {
        this.name = name;
        this.cost = cost;
    }

    public String getName() { return name; }
    public double getCost() { return cost; }
}

/**
 * Manages add-on services per reservation
 */
class AddOnServiceManager {

    private Map<String, List<Service>> reservationServicesMap;

    public AddOnServiceManager() {
        reservationServicesMap = new HashMap<>();
    }

    /**
     * Adds a service to a reservation
     */
    public void addService(String reservationId, Service service) {
        reservationServicesMap
                .computeIfAbsent(reservationId, k -> new ArrayList<>())
                .add(service);
        System.out.println("Added service '" + service.getName() + "' to reservation ID " + reservationId);
    }

    /**
     * Retrieves services for a reservation
     */
    public List<Service> getServicesForReservation(String reservationId) {
        return reservationServicesMap.getOrDefault(reservationId, Collections.emptyList());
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
        this.allocatedRooms = new HashMap<>();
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
 * Reservation class now includes roomId for allocation tracking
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