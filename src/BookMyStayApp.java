import java.util.HashMap;
import java.util.Map;

/**
 * RoomInventory
 *
 * This class manages the centralized inventory of rooms
 * using a HashMap. It acts as the single source of truth
 * for room availability in the system.
 *
 * @author Student
 * @version 3.0
 */
class RoomInventory {

    // HashMap storing room type and available room count
    private Map<String, Integer> inventory;

    /**
     * Constructor initializes room availability.
     */
    public RoomInventory() {
        inventory = new HashMap<>();

        // Initial room availability
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 3);
        inventory.put("Suite Room", 2);
    }

    /**
     * Get availability of a specific room type.
     */
    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    /**
     * Update room availability.
     */
    public void updateAvailability(String roomType, int newCount) {
        inventory.put(roomType, newCount);
    }

    /**
     * Display full inventory state.
     */
    public void displayInventory() {
        System.out.println("\nCurrent Room Inventory:");

        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

/**
 * UseCase3InventorySetup
 *
 * Demonstrates centralized room inventory management
 * using HashMap as a single source of truth.
 *
 * @author Student
 * @version 3.1
 */
public class BookMyStayApp {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("      Book My Stay Application");
        System.out.println("      Version: 3.1");
        System.out.println("====================================");

        // Initialize centralized inventory
        RoomInventory inventory = new RoomInventory();

        // Display initial inventory
        inventory.displayInventory();

        // Retrieve availability example
        System.out.println("\nChecking availability for Single Room...");
        int singleRooms = inventory.getAvailability("Single Room");
        System.out.println("Available Single Rooms: " + singleRooms);

        // Update availability example
        System.out.println("\nUpdating availability after booking...");
        inventory.updateAvailability("Single Room", singleRooms - 1);

        // Display updated inventory
        inventory.displayInventory();

        System.out.println("\nApplication terminated successfully.");
    }
}