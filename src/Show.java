
public class Show {

    private int showId;
    private int movieId;
    private String showTime;
    private int totalSeats;
    private boolean[] bookedSeats;

    public Show(int showId, int movieId,
                String showTime, int totalSeats) {

        this.showId = showId;
        this.movieId = movieId;
        this.showTime = showTime;
        this.totalSeats = totalSeats;

        bookedSeats = new boolean[totalSeats];
    }

    public int getShowId() {
        return showId;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getShowTime() {
        return showTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {

        int count = 0;

        for (boolean seat : bookedSeats) {
            if (!seat) {
                count++;
            }
        }

        return count;
    }

    public boolean isSeatBooked(int seatNumber) {
        return bookedSeats[seatNumber - 1];
    }

    public boolean bookSeat(int seatNumber) {

        if (seatNumber < 1 || seatNumber > totalSeats) {
            return false;
        }

        if (bookedSeats[seatNumber - 1]) {
            return false;
        }

        bookedSeats[seatNumber - 1] = true;
        return true;
    }

    public void cancelSeat(int seatNumber) {

        if (seatNumber >= 1 && seatNumber <= totalSeats) {
            bookedSeats[seatNumber - 1] = false;
        }
    }
}
