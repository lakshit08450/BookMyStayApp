import java.util.*;

// Custom Exception
class BookingException extends Exception {
    public BookingException(String message) {
        super(message);
    }
}

// Reservation class
class Reservation {
    private int bookingId;
    private String customerName;
    private String roomType;
    private int nights;
    private boolean isCancelled;

    public Reservation(int bookingId, String customerName, String roomType, int nights) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomType = roomType;
        this.nights = nights;
        this.isCancelled = false;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getRoomType() {
        return roomType;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    public void cancel() {
        isCancelled = true;
    }

    @Override
    public String toString() {
        return "BookingID: " + bookingId +
                ", Name: " + customerName +
                ", Room: " + roomType +
                ", Nights: " + nights +
                ", Status: " + (isCancelled ? "Cancelled" : "Confirmed");
    }
}

// Booking History
class BookingHistory {
    private List<Reservation> history = new ArrayList<>();

    public void addReservation(Reservation r) {
        history.add(r);
    }

    public Reservation findById(int id) {
        for (Reservation r : history) {
            if (r.getBookingId() == id) {
                return r;
            }
        }
        return null;
    }

    public List<Reservation> getAllReservations() {
        return history;
    }
}

// Booking Service
class BookingService {
    private Map<String, Integer> inventory = new HashMap<>();
    private BookingHistory history;
    private Stack<String> rollbackStack = new Stack<>();

    public BookingService(BookingHistory history) {
        this.history = history;

        // Initial inventory
        inventory.put("Standard", 2);
        inventory.put("Deluxe", 1);
        inventory.put("Suite", 1);
    }

    // Booking logic
    public void bookRoom(int id, String name, String roomType, int nights) {
        try {
            if (!inventory.containsKey(roomType)) {
                throw new BookingException("Invalid room type.");
            }

            if (inventory.get(roomType) <= 0) {
                throw new BookingException("No rooms available.");
            }

            // Allocate room
            inventory.put(roomType, inventory.get(roomType) - 1);

            // Push to rollback stack
            rollbackStack.push(roomType);

            Reservation r = new Reservation(id, name, roomType, nights);
            history.addReservation(r);

            System.out.println("Booking Successful: " + r);

        } catch (BookingException e) {
            System.out.println("Booking Failed: " + e.getMessage());
        }
    }

    // Cancellation logic (Rollback)
    public void cancelBooking(int bookingId) {
        try {
            Reservation r = history.findById(bookingId);

            // Validate existence
            if (r == null) {
                throw new BookingException("Booking does not exist.");
            }

            // Prevent duplicate cancellation
            if (r.isCancelled()) {
                throw new BookingException("Booking already cancelled.");
            }

            String roomType = r.getRoomType();

            // Rollback using stack (LIFO)
            if (!rollbackStack.isEmpty()) {
                rollbackStack.pop();
            }

            // Restore inventory
            inventory.put(roomType, inventory.get(roomType) + 1);

            // Mark cancelled
            r.cancel();

            System.out.println("Cancellation Successful for BookingID: " + bookingId);

        } catch (BookingException e) {
            System.out.println("Cancellation Failed: " + e.getMessage());
        }
    }

    public void showInventory() {
        System.out.println("\n--- Current Inventory ---");
        for (String key : inventory.keySet()) {
            System.out.println(key + " : " + inventory.get(key));
        }
    }
}

// Main Class
public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        BookingHistory history = new BookingHistory();
        BookingService service = new BookingService(history);

        // Bookings
        service.bookRoom(1, "lakshit", "Deluxe", 2);
        service.bookRoom(2, "ansh", "Suite", 1);

        service.showInventory();

        // Cancellation
        service.cancelBooking(1);

        // Invalid cancellation
        service.cancelBooking(1); // already cancelled
        service.cancelBooking(10); // does not exist

        service.showInventory();

        // Show history
        System.out.println("\n--- Booking History ---");
        for (Reservation r : history.getAllReservations()) {
            System.out.println(r);
        }
    }
}