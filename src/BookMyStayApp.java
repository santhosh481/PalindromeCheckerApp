public class BookMyStayApp {
    public static void main(String[] args) {

    // Static availability variables
    int singleRoomAvailable = 5;
    int doubleRoomAvailable = 3;
    int suiteRoomAvailable = 2;

    // Create room objects
    Room single = new SingleRoom(1, 1, 50, 100);
    Room doubleRoom = new DoubleRoom(2, 2, 70, 180);
    Room suite = new SuiteRoom(3, 3, 120, 300);

    // Store rooms in an array for polymorphic handling
    Room[] rooms = {single, doubleRoom, suite};

    // Display room details and availability
    for (Room room : rooms) {
        room.displayDetails();

        int available = 0;
        if (room instanceof SingleRoom) {
            available = singleRoomAvailable;
        } else if (room instanceof DoubleRoom) {
            available = doubleRoomAvailable;
        } else if (room instanceof SuiteRoom) {
            available = suiteRoomAvailable;
        }

        System.out.println("Available: " + available + " rooms\n");
    }

    System.out.println("Program finished.");
}
}

/**
 * Abstract class representing a general Room
 */
abstract class Room {

    private int roomNumber;
    private int numberOfBeds;
    private int sizeInSqFt;
    private double pricePerNight;

    // Constructor
    public Room(int roomNumber, int numberOfBeds, int sizeInSqFt, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.numberOfBeds = numberOfBeds;
        this.sizeInSqFt = sizeInSqFt;
        this.pricePerNight = pricePerNight;
    }

    // Encapsulated getters
    public int getRoomNumber() { return roomNumber; }
    public int getNumberOfBeds() { return numberOfBeds; }
    public int getSizeInSqFt() { return sizeInSqFt; }
    public double getPricePerNight() { return pricePerNight; }

    // Abstract method to enforce room type description
    public abstract void displayDetails();
}

/**
 * Concrete class for Single Room
 */
class SingleRoom extends Room {

    public SingleRoom(int roomNumber, int numberOfBeds, int sizeInSqFt, double pricePerNight) {
        super(roomNumber, numberOfBeds, sizeInSqFt, pricePerNight);
    }

    @Override
    public void displayDetails() {
        System.out.println("Room Type: Single Room");
        System.out.println("Room Number: " + getRoomNumber());
        System.out.println("Beds: " + getNumberOfBeds());
        System.out.println("Size: " + getSizeInSqFt() + " sq ft");
        System.out.println("Price per Night: $" + getPricePerNight());
    }
}

/**
 * Concrete class for Double Room
 */
class DoubleRoom extends Room {

    public DoubleRoom(int roomNumber, int numberOfBeds, int sizeInSqFt, double pricePerNight) {
        super(roomNumber, numberOfBeds, sizeInSqFt, pricePerNight);
    }

    @Override
    public void displayDetails() {
        System.out.println("Room Type: Double Room");
        System.out.println("Room Number: " + getRoomNumber());
        System.out.println("Beds: " + getNumberOfBeds());
        System.out.println("Size: " + getSizeInSqFt() + " sq ft");
        System.out.println("Price per Night: $" + getPricePerNight());
    }
}

/**
 * Concrete class for Suite Room
 */
class SuiteRoom extends Room {

    public SuiteRoom(int roomNumber, int numberOfBeds, int sizeInSqFt, double pricePerNight) {
        super(roomNumber, numberOfBeds, sizeInSqFt, pricePerNight);
    }

    @Override
    public void displayDetails() {
        System.out.println("Room Type: Suite Room");
        System.out.println("Room Number: " + getRoomNumber());
        System.out.println("Beds: " + getNumberOfBeds());
        System.out.println("Size: " + getSizeInSqFt() + " sq ft");
        System.out.println("Price per Night: $" + getPricePerNight());
    }
}