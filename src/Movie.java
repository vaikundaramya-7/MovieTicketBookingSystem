
public class Movie {

    private int movieId;
    private String movieName;
    private String genre;
    private int duration;
    private double ticketPrice;
    private int totalSeats;
    private int availableSeats;

    public Movie(int movieId, String movieName,
                 String genre, int duration,
                 double ticketPrice, int totalSeats,
                 int availableSeats) {

        this.movieId = movieId;
        this.movieName = movieName;
        this.genre = genre;
        this.duration = duration;
        this.ticketPrice = ticketPrice;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getMovieName() {
        return movieName;
    }

    public String getGenre() {
        return genre;
    }

    public int getDuration() {
        return duration;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }
}
