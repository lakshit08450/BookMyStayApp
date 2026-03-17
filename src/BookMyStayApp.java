import java.util.*;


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

    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getNights() {
        return nights;
    }

    @Override
    public String toString() {
        return "BookingID: " + bookingId +
                ", Name: " + customerName +
                ", Room: " + roomType +
                ", Nights: " + nights;
    }
}


class BookingHistory {
    private List<Reservation> history = new ArrayList<>();


    public void addReservation(Reservation reservation) {
        history.add(reservation);
    }


    public List<Reservation> getAllReservations() {
        return history;
    }
}


class BookingReportService {

    public void generateReport(List<Reservation> reservations) {
        System.out.println("\n--- Booking Report ---");

        if (reservations.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        int totalBookings = reservations.size();
        int totalNights = 0;

        for (Reservation r : reservations) {
            totalNights += r.getNights();
            System.out.println(r);
        }

        System.out.println("\nSummary:");
        System.out.println("Total Bookings: " + totalBookings);
        System.out.println("Total Nights Booked: " + totalNights);
    }
}


public class BookMyStayApp {

    public static void main(String[] args) {

        BookingHistory bookingHistory = new BookingHistory();
        BookingReportService reportService = new BookingReportService();


        bookingHistory.addReservation(new Reservation(1, "Alice", "Deluxe", 3));
        bookingHistory.addReservation(new Reservation(2, "Bob", "Suite", 2));
        bookingHistory.addReservation(new Reservation(3, "Charlie", "Standard", 1));

        List<Reservation> reservations = bookingHistory.getAllReservations();
        reportService.generateReport(reservations);
    }
}