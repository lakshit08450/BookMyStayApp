import java.util.*;

// Custom Exception
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// Reservation class
class Reservation {
    private int bookingId;
    private String customerName;
    private String roomType;
    private int nights;

    public Reservation(int bookingId, String customerName, String roomType, int nights) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomType = roomType;
        this.nights = nights;
    }

    public int getNights() {
        return nights;
    }

    public String getRoomType() {
        return roomType;
    }

    @Override
    public String toString() {
        return "BookingID: " + bookingId +
                ", Name: " + customerName +
                ", Room: " + roomType +
                ", Nights: " + nights;
    }
}

// Booking History
class BookingHistory {
    private List<Reservation> history = new ArrayList<>();

    public void addReservation(Reservation r) {
        history.add(r);
    }

    public List<Reservation> getAllReservations() {
        return history;
    }
}

// Validator class
class BookingValidator {

    private static final Set<String> VALID_ROOMS =
            new HashSet<>(Arrays.asList("Standard", "Deluxe", "Suite"));

    public static void validate(String roomType, int nights, int availableRooms)
            throws InvalidBookingException {

        // Validate room type
        if (!VALID_ROOMS.contains(roomType)) {
            throw new InvalidBookingException("Invalid room type: " + roomType);
        }

        // Validate nights
        if (nights <= 0) {
            throw new InvalidBookingException("Nights must be greater than 0.");
        }

        // Validate availability
        if (availableRooms <= 0) {
            throw new InvalidBookingException("No rooms available for type: " + roomType);
        }
    }
}

// Booking Service
class BookingService {
    private Map<String, Integer> inventory = new HashMap<>();
    private BookingHistory history;

    public BookingService(BookingHistory history) {
        this.history = history;

        // Initial inventory
        inventory.put("Standard", 2);
        inventory.put("Deluxe", 1);
        inventory.put("Suite", 1);
    }

    public void bookRoom(int id, String name, String roomType, int nights) {
        try {
            int available = inventory.getOrDefault(roomType, 0);

            // Validate first (Fail-Fast)
            BookingValidator.validate(roomType, nights, available);

            // Update inventory
            inventory.put(roomType, available - 1);

            // Create reservation
            Reservation r = new Reservation(id, name, roomType, nights);
            history.addReservation(r);

            System.out.println("Booking Successful: " + r);

        } catch (InvalidBookingException e) {
            // Graceful failure
            System.out.println("Booking Failed: " + e.getMessage());
        }
    }
}

// Main class
public class BookMyStayApp {

    public static void main(String[] args) {

        BookingHistory history = new BookingHistory();
        BookingService service = new BookingService(history);

        // Valid booking
        service.bookRoom(1, "lakshit", "Deluxe", 2);

        // Invalid room type
        service.bookRoom(2, "yash", "Premium", 3);

        // Invalid nights
        service.bookRoom(3, "krish", "Standard", 0);

        // Exhaust inventory
        service.bookRoom(4, "ansh", "Suite", 1);
        service.bookRoom(5, "shikhar", "Suite", 1); // should fail

        // Show history
        System.out.println("\n--- Booking History ---");
        for (Reservation r : history.getAllReservations()) {
            System.out.println(r);
        }
    }
}