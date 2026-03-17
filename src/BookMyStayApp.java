import java.util.*;

// Booking Request
class BookingRequest {
    int bookingId;
    String customerName;
    String roomType;

    public BookingRequest(int id, String name, String roomType) {
        this.bookingId = id;
        this.customerName = name;
        this.roomType = roomType;
    }
}

// Shared Booking Queue
class BookingQueue {
    private Queue<BookingRequest> queue = new LinkedList<>();

    // synchronized add
    public synchronized void addRequest(BookingRequest request) {
        queue.add(request);
        notify(); // notify waiting threads
    }

    // synchronized remove
    public synchronized BookingRequest getRequest() {
        while (queue.isEmpty()) {
            try {
                wait(); // wait until request arrives
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return queue.poll();
    }
}

// Booking Service (Thread-safe)
class BookingService {
    private Map<String, Integer> inventory = new HashMap<>();

    public BookingService() {
        inventory.put("Standard", 2);
        inventory.put("Deluxe", 1);
        inventory.put("Suite", 1);
    }

    // Critical Section
    public synchronized void processBooking(BookingRequest request) {
        String roomType = request.roomType;

        System.out.println(Thread.currentThread().getName() +
                " processing BookingID: " + request.bookingId);

        if (!inventory.containsKey(roomType)) {
            System.out.println("Invalid room type for " + request.customerName);
            return;
        }

        int available = inventory.get(roomType);

        if (available > 0) {
            // allocate room
            inventory.put(roomType, available - 1);

            System.out.println("Booking SUCCESS for " + request.customerName +
                    " (" + roomType + ")");
        } else {
            System.out.println("Booking FAILED for " + request.customerName +
                    " (" + roomType + " not available)");
        }
    }

    public void showInventory() {
        System.out.println("\nFinal Inventory:");
        for (String key : inventory.keySet()) {
            System.out.println(key + " : " + inventory.get(key));
        }
    }
}

// Worker Thread
class BookingProcessor extends Thread {
    private BookingQueue queue;
    private BookingService service;

    public BookingProcessor(String name, BookingQueue queue, BookingService service) {
        super(name);
        this.queue = queue;
        this.service = service;
    }

    @Override
    public void run() {
        // each thread processes 2 requests
        for (int i = 0; i < 2; i++) {
            BookingRequest request = queue.getRequest();
            service.processBooking(request);
        }
    }
}

// Main Class
public class BookMyStayApp {

    public static void main(String[] args) {

        BookingQueue queue = new BookingQueue();
        BookingService service = new BookingService();

        // Add booking requests (simulating multiple users)
        queue.addRequest(new BookingRequest(1, "Alice", "Deluxe"));
        queue.addRequest(new BookingRequest(2, "Bob", "Suite"));
        queue.addRequest(new BookingRequest(3, "Charlie", "Suite"));
        queue.addRequest(new BookingRequest(4, "David", "Standard"));
        queue.addRequest(new BookingRequest(5, "Eve", "Standard"));

        // Create multiple threads (guests)
        BookingProcessor t1 = new BookingProcessor("Thread-1", queue, service);
        BookingProcessor t2 = new BookingProcessor("Thread-2", queue, service);
        BookingProcessor t3 = new BookingProcessor("Thread-3", queue, service);

        // Start threads
        t1.start();
        t2.start();
        t3.start();

        // Wait for threads to finish
        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Show final inventory
        service.showInventory();
    }
}