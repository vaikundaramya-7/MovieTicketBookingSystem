
import java.util.ArrayList;

public class BookingTest {

    public static void main(String[] args) {

        BookingDAO bookingDAO = new BookingDAO();

        ArrayList<Integer> selectedSeats = new ArrayList<>();

        selectedSeats.add(1);
        selectedSeats.add(2);
        selectedSeats.add(3);

        System.out.println("===== MOVIE TICKET BOOKING =====");

        // Book three seats for show ID 1
        int bookingId = bookingDAO.bookTickets(
                "Ramya",
                "ramya@gmail.com",
                "9876543210",
                1,
                selectedSeats,
                180.00
        );

        if (bookingId != -1) {

            System.out.println("Booking ID: " + bookingId);
            System.out.println("Selected Seats: " + selectedSeats);
            System.out.println("Total Amount: Rs. 540");

            System.out.println("\n===== CANCELLATION TEST =====");

            boolean cancelled =
                    bookingDAO.cancelTickets(bookingId);

            if (cancelled) {
                System.out.println("Cancellation test successful!");
            }

        } else {
            System.out.println("Booking test failed!");
        }
    }
}
