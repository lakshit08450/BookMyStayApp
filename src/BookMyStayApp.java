import java.util.*;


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

    public void displayReservation() {
        System.out.println("Guest: " + guestName + ", Room Type: " + roomType + ", Nights: " + nights);
    }
}


class BookingRequestQueue {
    private Queue<Reservation> requestQueue;

    public BookingRequestQueue() {
        requestQueue = new LinkedList<>();
    }


    public void addRequest(Reservation reservation) {
        requestQueue.offer(reservation);
        System.out.println("Booking request added for " + reservation.getGuestName());
    }


    public void displayQueue() {
        if (requestQueue.isEmpty()) {
            System.out.println("No booking requests in the queue.");
            return;
        }
        System.out.println("\nCurrent Booking Requests in Queue:");
        for (Reservation res : requestQueue) {
            res.displayReservation();
        }
    }


    public Reservation peekNextRequest() {
        return requestQueue.peek();
    }


    public Reservation processNextRequest() {
        return requestQueue.poll();
    }
}


public class BookMyStayApp{
    public static void main(String[] args) {
        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        // Simulate booking requests from guests
        bookingQueue.addRequest(new Reservation("Alice", "Deluxe", 3));
        bookingQueue.addRequest(new Reservation("Bob", "Standard", 2));
        bookingQueue.addRequest(new Reservation("Charlie", "Suite", 1));

        // Display queued requests
        bookingQueue.displayQueue();

        // Optionally, show next request to process
        System.out.println("\nNext request to process:");
        Reservation next = bookingQueue.peekNextRequest();
        if (next != null) next.displayReservation();
    }
}