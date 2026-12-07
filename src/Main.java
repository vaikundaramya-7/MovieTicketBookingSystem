
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {

    static ArrayList<Movie> movies = new ArrayList<>();
    static ArrayList<Show> shows = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();

    static HashMap<Integer, ArrayList<Integer>> selectedSeats =
            new HashMap<>();

    static JFrame frame;
    static JPanel mainPanel;
    static CardLayout cardLayout;

    static Movie selectedMovie;
    static Show selectedShow;

    static int nextBookingId = 1001;

    static Color background = new Color(20, 22, 35);
    static Color cardColor = new Color(38, 41, 58);
    static Color accent = new Color(230, 55, 80);



    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Load movies from MySQL
            MovieDAO movieDAO = new MovieDAO();
            movies.clear();
            movies.addAll(movieDAO.getAllMovies());

            // Load show timings from MySQL
            ShowDAO showDAO = new ShowDAO();
            SeatDAO seatDAO = new SeatDAO();

            shows.clear();

            for (Movie movie : movies) {

                ArrayList<Show> movieShows =
                        showDAO.getShowsByMovie(movie.getMovieId());

                shows.addAll(movieShows);

                // Create seat records if they do not exist
                for (Show show : movieShows) {
                    seatDAO.createSeats(
                            show.getShowId(),
                            show.getTotalSeats()
                    );
                }
            }

            if (movies.isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "No movies found in the database!"
                );
            }

            createDashboard();
        });
    }



    public static void createDashboard() {

        frame = new JFrame("CINEBOOK - Movie Ticket Booking");
        frame.setSize(1100, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(background);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("CINEBOOK");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(accent);

        JLabel welcome = new JLabel("Movie Ticket Booking System");
        welcome.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        frame.add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel(new GridLayout(7, 1, 5, 15));
        sidebar.setBackground(cardColor);
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

        String[] menuItems = {
                "Home", "View Movies", "Availability",
                "Book Tickets", "My Bookings", "Cancel Tickets", "Exit"
        };

        for (String item : menuItems) {

            JButton button = new JButton(item);
            button.setBackground(cardColor);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);

            button.addActionListener(e -> {

                switch (item) {

                    case "Home":
                        cardLayout.show(mainPanel, "Home");
                        break;

                    case "View Movies":
                    case "Book Tickets":
                        showMovies();
                        cardLayout.show(mainPanel, "Movies");
                        break;

                    case "My Bookings":
                        showBookings();
                        break;

                    case "Availability":
                        showAvailability();
                        break;

                    case "Cancel Tickets":
                        cancelBooking();
                        break;

                    case "Exit":
                        System.exit(0);
                        break;
                }
            });

            sidebar.add(button);
        }

        frame.add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createHomeScreen(), "Home");
        mainPanel.add(createMoviesScreen(), "Movies");

        frame.add(mainPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    public static JPanel createHomeScreen() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(background);

        JLabel heading = new JLabel("Welcome to CINEBOOK!");
        heading.setFont(new Font("Arial", Font.BOLD, 32));
        heading.setForeground(Color.WHITE);

        panel.add(heading);
        return panel;
    }

    public static JPanel createMoviesScreen() {

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Select Your Movie");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);

        panel.add(heading, BorderLayout.NORTH);

        JPanel moviePanel = new JPanel(new GridLayout(0, 3, 20, 20));
        moviePanel.setBackground(background);

        for (Movie movie : movies) {

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(cardColor);
            card.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

            JLabel name = new JLabel(movie.getMovieName());
            name.setFont(new Font("Arial", Font.BOLD, 22));
            name.setForeground(Color.WHITE);
            name.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel genre = new JLabel(movie.getGenre());
            genre.setForeground(Color.LIGHT_GRAY);
            genre.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel price = new JLabel("Ticket Price: Rs. "
                    + movie.getTicketPrice());
            price.setForeground(Color.WHITE);
            price.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton selectButton = new JButton("Select Movie");
            selectButton.setAlignmentX(Component.CENTER_ALIGNMENT);

            selectButton.addActionListener(e -> {
                selectedMovie = movie;
                showShowTimings();
            });

            card.add(name);
            card.add(Box.createVerticalStrut(15));
            card.add(genre);
            card.add(Box.createVerticalStrut(15));
            card.add(price);
            card.add(Box.createVerticalStrut(25));
            card.add(selectButton);

            moviePanel.add(card);
        }

        panel.add(moviePanel, BorderLayout.CENTER);
        return panel;
    }

    public static void showMovies() {

        mainPanel.removeAll();
        mainPanel.add(createHomeScreen(), "Home");
        mainPanel.add(createMoviesScreen(), "Movies");

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public static void showShowTimings() {

        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel heading = new JLabel(
                "Select Show Timing - " + selectedMovie.getMovieName());

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);

        panel.add(heading, BorderLayout.NORTH);

        JPanel timingPanel = new JPanel(new GridLayout(0, 1, 15, 15));
        timingPanel.setBackground(background);


        SeatDAO seatDAO = new SeatDAO();

        boolean foundShows = false;

        for (Show show : shows) {

            if (show.getMovieId() == selectedMovie.getMovieId()) {

                foundShows = true;

                int availableCount =
                        seatDAO.getAvailableSeats(show.getShowId()).size();

                JButton timeButton = new JButton(
                        show.getShowTime()
                                + " | Available Seats: "
                                + availableCount
                );

                timeButton.addActionListener(e -> {
                    selectedShow = show;
                    showSeatSelection();
                });

                timingPanel.add(timeButton);
            }
        }

        if (!foundShows) {
            JLabel noShows = new JLabel("No shows available for this movie.");
            noShows.setForeground(Color.WHITE);
            timingPanel.add(noShows);
        }


        JButton backButton = new JButton("Back to Movies");
        backButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Movies"));

        panel.add(timingPanel, BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);

        mainPanel.add(panel, "Timings");
        cardLayout.show(mainPanel, "Timings");

        mainPanel.revalidate();
        mainPanel.repaint();
    }


    private static void showSeatSelection() {

        JPanel seatPanel = new JPanel(new BorderLayout(10, 10));
        seatPanel.setBackground(background);

        JLabel title = new JLabel(
                "Select Your Seats - " + selectedMovie.getMovieName(),
                SwingConstants.CENTER
        );

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel selectedLabel = new JLabel(
                "Selected Seats: None",
                SwingConstants.CENTER
        );

        selectedLabel.setForeground(Color.WHITE);
        selectedLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel seatsGrid = new JPanel(new GridLayout(0, 5, 12, 12));
        seatsGrid.setBackground(background);
        seatsGrid.setBorder(
                BorderFactory.createEmptyBorder(20, 40, 20, 40)
        );

        SeatDAO seatDAO = new SeatDAO();

        ArrayList<Integer> availableSeats =
                seatDAO.getAvailableSeats(selectedShow.getShowId());

        ArrayList<Integer> currentSelection =
                selectedSeats.computeIfAbsent(
                        selectedShow.getShowId(),
                        key -> new ArrayList<>()
                );

        for (int seatNumber = 1;
             seatNumber <= selectedShow.getTotalSeats();
             seatNumber++) {

            final int currentSeat = seatNumber;

            JButton seatButton = new JButton("Seat " + currentSeat);

            if (!availableSeats.contains(currentSeat)) {

                seatButton.setBackground(Color.RED);
                seatButton.setForeground(Color.WHITE);
                seatButton.setEnabled(false);

            } else {

                seatButton.setBackground(
                        currentSelection.contains(currentSeat)
                                ? Color.BLUE : Color.GREEN
                );

                seatButton.setForeground(Color.BLACK);

                seatButton.addActionListener(e -> {

                    if (currentSelection.contains(currentSeat)) {

                        currentSelection.remove(Integer.valueOf(currentSeat));
                        seatButton.setBackground(Color.GREEN);

                    } else {

                        currentSelection.add(currentSeat);
                        seatButton.setBackground(Color.BLUE);
                    }

                    selectedLabel.setText(
                            "Selected Seats: " + currentSelection
                    );
                });
            }

            seatsGrid.add(seatButton);
        }

        JButton continueButton =
                new JButton("Continue to Customer Details");

        continueButton.addActionListener(e -> {

            if (currentSelection.isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Please select at least one seat!"
                );

                return;
            }

            showCustomerForm();
        });

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(background);

        bottomPanel.add(selectedLabel, BorderLayout.CENTER);
        bottomPanel.add(continueButton, BorderLayout.SOUTH);

        seatPanel.add(title, BorderLayout.NORTH);
        seatPanel.add(seatsGrid, BorderLayout.CENTER);
        seatPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(seatPanel, "SEATS");

        cardLayout.show(mainPanel, "SEATS");

        frame.revalidate();
        frame.repaint();
    }


    // Customer details form
    public static void showCustomerForm() {

        ArrayList<Integer> seats =
                selectedSeats.get(selectedShow.getShowId());

        if (seats == null || seats.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Please select at least one seat!");
            return;
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 15, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        panel.setBackground(background);

        JLabel heading = new JLabel("Customer Booking Details");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        JLabel movieLabel = new JLabel(selectedMovie.getMovieName());
        JLabel showLabel = new JLabel(selectedShow.getShowTime());
        JLabel seatLabel = new JLabel(seats.toString());

        double total = seats.size() * selectedMovie.getTicketPrice();

        JLabel amountLabel = new JLabel("Rs. " + total);

        JLabel[] labels = {
                new JLabel("Customer Name:"),
                new JLabel("Email Address:"),
                new JLabel("Phone Number:"),
                new JLabel("Selected Movie:"),
                new JLabel("Show Timing:"),
                new JLabel("Selected Seats:"),
                new JLabel("Total Amount:")
        };

        for (JLabel label : labels) {
            label.setForeground(Color.WHITE);
        }

        panel.add(heading);
        panel.add(new JLabel(""));

        panel.add(labels[0]);
        panel.add(nameField);

        panel.add(labels[1]);
        panel.add(emailField);

        panel.add(labels[2]);
        panel.add(phoneField);

        panel.add(labels[3]);
        panel.add(movieLabel);

        panel.add(labels[4]);
        panel.add(showLabel);

        panel.add(labels[5]);
        panel.add(seatLabel);

        panel.add(labels[6]);
        panel.add(amountLabel);

        JButton confirmButton = new JButton("Confirm Booking");
        JButton backButton = new JButton("Back to Seats");

        JPanel bottom = new JPanel();
        bottom.add(backButton);
        bottom.add(confirmButton);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(background);
        container.add(panel, BorderLayout.CENTER);
        container.add(bottom, BorderLayout.SOUTH);

        backButton.addActionListener(e -> showSeatSelection());


        confirmButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            // Validate customer details
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Please fill all customer details!"
                );
                return;
            }

            // Validate email
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Enter a valid email address!"
                );
                return;
            }

            // Validate phone number
            if (!phone.matches("[0-9]{10}")) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Enter a valid 10-digit phone number!"
                );
                return;
            }

            // Save booking in MySQL
            BookingDAO bookingDAO = new BookingDAO();

            int bookingId = bookingDAO.bookTickets(
                    name,
                    email,
                    phone,
                    selectedShow.getShowId(),
                    seats,
                    selectedMovie.getTicketPrice()
            );

            // Check whether booking was successful
            if (bookingId == -1) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Booking failed! Please check seat availability and try again."
                );
                return;
            }

            // Create booking object for confirmation screen
            Booking booking = new Booking(
                    bookingId,
                    name,
                    email,
                    phone,
                    selectedMovie,
                    selectedShow,
                    seats,
                    total
            );

            bookings.add(booking);

            // Clear temporary seat selection
            selectedSeats.remove(selectedShow.getShowId());

            JOptionPane.showMessageDialog(
                    frame,
                    "Your booking has been saved successfully!"
            );

            showBookingConfirmation(booking);
        });


        mainPanel.add(container, "CustomerForm");
        cardLayout.show(mainPanel, "CustomerForm");

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // Booking confirmation
    public static void showBookingConfirmation(Booking booking) {

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JLabel heading = new JLabel("BOOKING CONFIRMED!");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(80, 210, 130));

        panel.add(heading);

        String[] details = {
                "Booking ID: " + booking.getBookingId(),
                "Customer: " + booking.getCustomerName(),
                "Movie: " + booking.getMovie().getMovieName(),
                "Show: " + booking.getShow().getShowTime(),
                "Seats: " + booking.getSeats(),
                "Amount: Rs. " + booking.getTotalAmount(),
                "Status: " + booking.getStatus()
        };

        for (String detail : details) {
            JLabel label = new JLabel(detail);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Arial", Font.PLAIN, 16));
            panel.add(label);
        }

        JButton homeButton = new JButton("Back to Home");

        homeButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Home"));

        panel.add(homeButton);

        mainPanel.add(panel, "Confirmation");
        cardLayout.show(mainPanel, "Confirmation");

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // Booking history

    public static void showBookings() {

        BookingDAO bookingDAO = new BookingDAO();

        ArrayList<String> bookingList =
                bookingDAO.getAllBookings();

        if (bookingList.isEmpty()) {

            JOptionPane.showMessageDialog(
                    frame,
                    "No bookings available!"
            );

            return;
        }

        StringBuilder details = new StringBuilder();

        for (String booking : bookingList) {
            details.append(booking).append("\n\n");
        }

        JTextArea area = new JTextArea(details.toString());
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(
                frame,
                scrollPane,
                "My Bookings",
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    // Availability
    public static void showAvailability() {

        StringBuilder details = new StringBuilder();

        for (Show show : shows) {

            for (Movie movie : movies) {

                if (show.getMovieId() == movie.getMovieId()) {

                    details.append(movie.getMovieName())
                            .append(" | ")
                            .append(show.getShowTime())
                            .append(" | Available Seats: ")
                            .append(show.getAvailableSeats())
                            .append("\n");
                }
            }
        }

        JTextArea area = new JTextArea(details.toString());
        area.setEditable(false);

        JOptionPane.showMessageDialog(frame,
                new JScrollPane(area), "Movie Availability",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Cancellation - implemented in the next stage

    public static void cancelBooking() {

        // Ask customer for Booking ID
        String input = JOptionPane.showInputDialog(
                frame,
                "Enter your Booking ID:"
        );

        if (input == null || input.trim().isEmpty()) {
            return;
        }

        int bookingId;

        try {
            bookingId = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid Booking ID!"
            );

            return;
        }

        // Search for booking
        Booking selectedBooking = null;

        for (Booking booking : bookings) {

            if (booking.getBookingId() == bookingId) {
                selectedBooking = booking;
                break;
            }
        }

        // Check whether booking exists
        if (selectedBooking == null) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Booking not found!"
            );

            return;
        }

        // Check booking status
        if (selectedBooking.getStatus().equals("CANCELLED")) {

            JOptionPane.showMessageDialog(
                    frame,
                    "This ticket is already cancelled!"
            );

            return;
        }

        // Display booking details
        String details =
                "Booking ID: " + selectedBooking.getBookingId()
                        + "\nCustomer: " + selectedBooking.getCustomerName()
                        + "\nMovie: " + selectedBooking.getMovie().getMovieName()
                        + "\nShow: " + selectedBooking.getShow().getShowTime()
                        + "\nSeats: " + selectedBooking.getSeats()
                        + "\nAmount: Rs. " + selectedBooking.getTotalAmount()
                        + "\nStatus: " + selectedBooking.getStatus()
                        + "\n\nDo you want to cancel this booking?";

        int choice = JOptionPane.showConfirmDialog(
                frame,
                details,
                "Cancel Movie Tickets",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // Restore previously booked seats
        for (int seat : selectedBooking.getSeats()) {

            selectedBooking.getShow().cancelSeat(seat);
        }

        // Update booking status
        selectedBooking.setStatus("CANCELLED");

        JOptionPane.showMessageDialog(
                frame,
                "Ticket Cancelled Successfully!"
                        + "\nBooking ID: " + bookingId
                        + "\nSeats are now available again."
        );
    }

}
