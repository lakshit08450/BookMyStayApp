import java.util.*;

// Room domain object
class Room {
    private String type;
    private double price;
    private List<String> amenities;

    public Room(String type, double price, List<String> amenities) {
        this.type = type;
        this.price = price;
        this.amenities = new ArrayList<>(amenities);
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public List<String> getAmenities() {
        return Collections.unmodifiableList(amenities);
    }

    public void displayRoomDetails() {
        System.out.println("Room Type: " + type);
        System.out.println("Price: $" + price);
        System.out.println("Amenities: " + String.join(", ", amenities));
        System.out.println("---------------------------");
    }
}

// Centralized inventory
class Inventory {
    private Map<Room, Integer> roomInventory;

    public Inventory() {
        roomInventory = new HashMap<>();
    }

    public void addRoom(Room room, int count) {
        roomInventory.put(room, count);
    }

    // Read-only method for Use Case 4
    public Map<Room, Integer> getAvailableRooms() {
        Map<Room, Integer> availableRooms = new HashMap<>();
        for (Map.Entry<Room, Integer> entry : roomInventory.entrySet()) {
            if (entry.getValue() > 0) { // Only include rooms with availability > 0
                availableRooms.put(entry.getKey(), entry.getValue());
            }
        }
        return availableRooms;
    }
}

// Search service (read-only)
class SearchService {
    private Inventory inventory;

    public SearchService(Inventory inventory) {
        this.inventory = inventory;
    }

    public void searchAvailableRooms() {
        Map<Room, Integer> availableRooms = inventory.getAvailableRooms();
        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available at the moment.");
            return;
        }

        System.out.println("Available Rooms:");
        for (Room room : availableRooms.keySet()) {
            room.displayRoomDetails();
        }
    }
}

// Driver class for Use Case 4
public class BookMyStayApp{
    public static void main(String[] args) {
        // Initialize inventory
        Inventory inventory = new Inventory();

        Room deluxe = new Room("Deluxe", 150.0, Arrays.asList("WiFi", "TV", "Mini Fridge"));
        Room suite = new Room("Suite", 250.0, Arrays.asList("WiFi", "TV", "Mini Fridge", "Balcony"));
        Room standard = new Room("Standard", 100.0, Arrays.asList("WiFi", "TV"));

        inventory.addRoom(deluxe, 5);
        inventory.addRoom(suite, 0); // Unavailable room
        inventory.addRoom(standard, 3);

        // Search for available rooms
        SearchService searchService = new SearchService(inventory);
        searchService.searchAvailableRooms();
    }
}