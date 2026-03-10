import java.util.*;

// Reservation class (from previous use case)
class Reservation {
    private String guestName;
    private String roomType;
    private int nights;

    public Reservation(String guestName, String roomType, int nights) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.nights = nights;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getNights() {
        return nights;
    }
}

// Inventory service to track room counts
class InventoryService {
    private Map<String, Integer> inventory;

    public InventoryService() {
        inventory = new HashMap<>();
    }

    public void addRoomType(String roomType, int count) {
        inventory.put(roomType, count);
    }

    public boolean isAvailable(String roomType) {
        return inventory.getOrDefault(roomType, 0) > 0;
    }

    public void allocateRoom(String roomType) {
        if (isAvailable(roomType)) {
            inventory.put(roomType, inventory.get(roomType) - 1);
        } else {
            throw new IllegalStateException("Room type not available: " + roomType);
        }
    }

    public void displayInventory() {
        System.out.println("Current Inventory:");
        for (String type : inventory.keySet()) {
            System.out.println(type + ": " + inventory.get(type) + " rooms available");
        }
    }
}

// Booking service handles allocation and confirms reservations
class BookingService {
    private Queue<Reservation> requestQueue;
    private InventoryService inventoryService;
    private Map<String, Set<String>> allocatedRooms; // roomType -> Set of roomIDs
    private int roomIdCounter; // For generating unique room IDs

    public BookingService(Queue<Reservation> requestQueue, InventoryService inventoryService) {
        this.requestQueue = requestQueue;
        this.inventoryService = inventoryService;
        this.allocatedRooms = new HashMap<>();
        this.roomIdCounter = 1;
    }

    public void processBookings() {
        while (!requestQueue.isEmpty()) {
            Reservation res = requestQueue.poll();
            String type = res.getRoomType();

            if (inventoryService.isAvailable(type)) {
                // Generate unique room ID
                String roomId = generateRoomId(type);
                // Update allocated rooms map
                allocatedRooms.computeIfAbsent(type, k -> new HashSet<>()).add(roomId);
                // Update inventory
                inventoryService.allocateRoom(type);
                // Confirm reservation
                System.out.println("Reservation confirmed for " + res.getGuestName() +
                        " - Room Type: " + type + ", Assigned Room ID: " + roomId);
            } else {
                System.out.println("Cannot allocate " + type + " for " + res.getGuestName() +
                        " - No rooms available.");
            }
        }
    }

    private String generateRoomId(String roomType) {
        // Example: Deluxe-1, Deluxe-2, etc.
        return roomType + "-" + (roomIdCounter++);
    }

    public void displayAllocatedRooms() {
        System.out.println("\nAllocated Rooms:");
        for (String type : allocatedRooms.keySet()) {
            System.out.println(type + ": " + allocatedRooms.get(type));
        }
    }
}

// Driver class for Use Case 6
public class BookMyStayApp{
    public static void main(String[] args) {
        // Initialize inventory
        InventoryService inventory = new InventoryService();
        inventory.addRoomType("Deluxe", 2);
        inventory.addRoomType("Standard", 1);
        inventory.addRoomType("Suite", 1);

        // Simulate booking requests
        Queue<Reservation> bookingQueue = new LinkedList<>();
        bookingQueue.offer(new Reservation("Alice", "Deluxe", 3));
        bookingQueue.offer(new Reservation("Bob", "Standard", 2));
        bookingQueue.offer(new Reservation("Charlie", "Deluxe", 1));
        bookingQueue.offer(new Reservation("David", "Suite", 2));
        bookingQueue.offer(new Reservation("Eve", "Deluxe", 1)); // Will exceed availability

        // Process bookings
        BookingService bookingService = new BookingService(bookingQueue, inventory);
        bookingService.processBookings();

        // Display final allocation and remaining inventory
        bookingService.displayAllocatedRooms();
        inventory.displayInventory();
    }
}