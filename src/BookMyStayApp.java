import java.io.*;
import java.util.*;

// Reservation (Serializable)
class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int bookingId;
    private String customerName;
    private String roomType;

    public Reservation(int id, String name, String roomType) {
        this.bookingId = id;
        this.customerName = name;
        this.roomType = roomType;
    }

    public String toString() {
        return "BookingID: " + bookingId +
                ", Name: " + customerName +
                ", Room: " + roomType;
    }
}

// Wrapper class for persistence
class SystemState implements Serializable {
    private static final long serialVersionUID = 1L;

    List<Reservation> reservations;
    Map<String, Integer> inventory;

    public SystemState(List<Reservation> reservations, Map<String, Integer> inventory) {
        this.reservations = reservations;
        this.inventory = inventory;
    }
}

// Persistence Service
class PersistenceService {

    private static final String FILE_NAME = "system_state.dat";

    // Save state
    public static void save(SystemState state) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            oos.writeObject(state);
            System.out.println("System state saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving system state: " + e.getMessage());
        }
    }

    // Load state
    public static SystemState load() {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            System.out.println("System state loaded successfully.");
            return (SystemState) ois.readObject();

        } catch (FileNotFoundException e) {
            System.out.println("No previous data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Corrupted data. Starting with safe defaults.");
        }

        return null;
    }
}

// Booking System
class BookingSystem {

    List<Reservation> history = new ArrayList<>();
    Map<String, Integer> inventory = new HashMap<>();

    public BookingSystem() {
        // Try loading previous state
        SystemState state = PersistenceService.load();

        if (state != null) {
            history = state.reservations;
            inventory = state.inventory;
        } else {
            // Default state
            inventory.put("Standard", 2);
            inventory.put("Deluxe", 1);
            inventory.put("Suite", 1);
        }
    }

    public void bookRoom(int id, String name, String roomType) {
        if (!inventory.containsKey(roomType)) {
            System.out.println("Invalid room type.");
            return;
        }

        if (inventory.get(roomType) <= 0) {
            System.out.println("No rooms available.");
            return;
        }

        inventory.put(roomType, inventory.get(roomType) - 1);

        Reservation r = new Reservation(id, name, roomType);
        history.add(r);

        System.out.println("Booking successful: " + r);
    }

    public void showData() {
        System.out.println("\n--- Booking History ---");
        for (Reservation r : history) {
            System.out.println(r);
        }

        System.out.println("\n--- Inventory ---");
        for (String key : inventory.keySet()) {
            System.out.println(key + " : " + inventory.get(key));
        }
    }

    public void shutdown() {
        // Save current state
        SystemState state = new SystemState(history, inventory);
        PersistenceService.save(state);
    }
}

// Main Class
public class BookMyStayApp {

    public static void main(String[] args) {

        BookingSystem system = new BookingSystem();

        // Simulate operations
        system.bookRoom(1, "Alice", "Deluxe");
        system.bookRoom(2, "Bob", "Suite");

        system.showData();

        // Simulate shutdown
        system.shutdown();
    }
}