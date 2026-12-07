
import java.util.ArrayList;

public class Booking {

    private int bookingId;
    private String customerName;
    private String email;
    private String phoneNumber;
    private Movie movie;
    private Show show;
    private ArrayList<Integer> seats;
    private double totalAmount;
    private String status;

    public Booking(int bookingId, String customerName,
                   String email, String phoneNumber,
                   Movie movie, Show show,
                   ArrayList<Integer> seats,
                   double totalAmount) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.movie = movie;
        this.show = show;
        this.seats = new ArrayList<>(seats);
        this.totalAmount = totalAmount;
        this.status = "CONFIRMED";
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Movie getMovie() {
        return movie;
    }

    public Show getShow() {
        return show;
    }

    public ArrayList<Integer> getSeats() {
        return new ArrayList<>(seats);
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
