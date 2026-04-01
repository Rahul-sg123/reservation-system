import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class MainDashboard extends JFrame {
    private JButton bookTicketButton;
    private JButton cancelTicketButton;
    private JButton viewBookingsButton;
    private int userId; // To store the logged-in user's ID

    public MainDashboard(int userId) {
        this.userId = userId; // Store the userId passed from LoginFrame

        // Frame settings
        setTitle("Main Dashboard");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 1, 10, 10));

        // Buttons
        bookTicketButton = new JButton("Book Ticket");
        cancelTicketButton = new JButton("Cancel Ticket");
        viewBookingsButton = new JButton("View My Bookings");

        // Add buttons to frame
        add(bookTicketButton);
        add(cancelTicketButton);
        add(viewBookingsButton);

        // Add action listeners to buttons
        bookTicketButton.addActionListener(e -> bookTicket());
        cancelTicketButton.addActionListener(e -> cancelTicket());
        viewBookingsButton.addActionListener(e -> viewMyBookings());
    }

    // Method to show the list of trains and book a ticket
    private void bookTicket() {
        String url = "jdbc:mysql://localhost:3306/reservation_system";
        String user = "root";
        String pass = "Rahulsg@2005";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            String query = "SELECT * FROM trains";
            try (PreparedStatement pst = conn.prepareStatement(query);
                    ResultSet rs = pst.executeQuery()) {

                // Create a list of train names
                DefaultListModel<String> trainListModel = new DefaultListModel<>();
                while (rs.next()) {
                    trainListModel.addElement(rs.getString("train_name"));
                }

                JList<String> trainList = new JList<>(trainListModel);
                JScrollPane trainScrollPane = new JScrollPane(trainList);

                // Let the user select a train
                int option = JOptionPane.showConfirmDialog(this, trainScrollPane,
                        "Select a Train", JOptionPane.OK_CANCEL_OPTION);

                if (option == JOptionPane.OK_OPTION) {
                    String selectedTrain = trainList.getSelectedValue();

                    // Fetch seats available for the selected train
                    query = "SELECT seat_number FROM seats WHERE train_id = ? AND is_booked = FALSE";
                    try (PreparedStatement pstSeats = conn.prepareStatement(query)) {
                        pstSeats.setInt(1, getTrainId(conn, selectedTrain));
                        ResultSet seatRs = pstSeats.executeQuery();

                        DefaultListModel<String> seatListModel = new DefaultListModel<>();
                        while (seatRs.next()) {
                            seatListModel.addElement("Seat " + seatRs.getInt("seat_number"));
                        }

                        JList<String> seatList = new JList<>(seatListModel);
                        JScrollPane seatScrollPane = new JScrollPane(seatList);

                        int seatOption = JOptionPane.showConfirmDialog(this, seatScrollPane,
                                "Select a Seat", JOptionPane.OK_CANCEL_OPTION);

                        if (seatOption == JOptionPane.OK_OPTION) {
                            String selectedSeat = seatList.getSelectedValue();
                            int seatNumber = Integer.parseInt(selectedSeat.split(" ")[1]);

                            // Reserve the seat
                            reserveSeat(conn, selectedTrain, seatNumber);
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    // Get train_id based on train name
    private int getTrainId(Connection conn, String trainName) throws SQLException {
        String query = "SELECT train_id FROM trains WHERE train_name = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, trainName);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("train_id");
                }
            }
        }
        return -1;
    }

    // Get seat_id based on train_id and seat_number
    private int getSeatId(Connection conn, int trainId, int seatNumber) throws SQLException {
        String query = "SELECT seat_id FROM seats WHERE train_id = ? AND seat_number = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, trainId);
            pst.setInt(2, seatNumber);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("seat_id");
                }
            }
        }
        return -1; // If no seat is found, return -1
    }

    // Reserve a seat in the database
    private void reserveSeat(Connection conn, String trainName, int seatNumber) throws SQLException {
        int trainId = getTrainId(conn, trainName);

        // Get the seat_id
        String query = "SELECT seat_id FROM seats WHERE train_id = ? AND seat_number = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, trainId);
            pst.setInt(2, seatNumber);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    int seatId = rs.getInt("seat_id");

                    // Insert into reservations table
                    String reserveQuery = "INSERT INTO reservations (user_id, train_id, seat_id, booking_date) VALUES (?, ?, ?, CURDATE())";
                    try (PreparedStatement pstReserve = conn.prepareStatement(reserveQuery)) {
                        pstReserve.setInt(1, userId);
                        pstReserve.setInt(2, trainId);
                        pstReserve.setInt(3, seatId);
                        pstReserve.executeUpdate();

                        // Mark seat as booked
                        String updateSeatQuery = "UPDATE seats SET is_booked = TRUE WHERE seat_id = ?";
                        try (PreparedStatement pstUpdateSeat = conn.prepareStatement(updateSeatQuery)) {
                            pstUpdateSeat.setInt(1, seatId);
                            pstUpdateSeat.executeUpdate();
                        }

                        JOptionPane.showMessageDialog(this, "Ticket booked successfully!");
                    }
                }
            }
        }
    }

    // Method to cancel a ticket
    private void cancelTicket() {
        String url = "jdbc:mysql://localhost:3306/reservation_system";
        String user = "root";
        String pass = "Rahulsg@2005";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            String query = "SELECT trains.train_name, seats.seat_number, reservations.reservation_id, seats.seat_id " +
                    "FROM reservations " +
                    "JOIN seats ON reservations.seat_id = seats.seat_id " +
                    "JOIN trains ON reservations.train_id = trains.train_id " +
                    "WHERE reservations.user_id = ?";
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setInt(1, userId);

                try (ResultSet rs = pst.executeQuery()) {
                    DefaultListModel<String> bookingListModel = new DefaultListModel<>();
                    while (rs.next()) {
                        String bookingDetails = rs.getString("train_name") + " | Seat: " +
                                rs.getInt("seat_number") + " | Reservation ID: " +
                                rs.getInt("reservation_id");
                        bookingListModel.addElement(bookingDetails);
                    }

                    JList<String> bookingList = new JList<>(bookingListModel);
                    JScrollPane bookingScrollPane = new JScrollPane(bookingList);

                    int option = JOptionPane.showConfirmDialog(this, bookingScrollPane,
                            "Select a Booking to Cancel", JOptionPane.OK_CANCEL_OPTION);

                    if (option == JOptionPane.OK_OPTION) {
                        String selectedBooking = bookingList.getSelectedValue();
                        if (selectedBooking != null) {
                            cancelBooking(conn, selectedBooking);
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    // Cancel the selected booking
    private void cancelBooking(Connection conn, String selectedBooking) throws SQLException {
        try {
            // Strip extra spaces and check if the format matches.
            selectedBooking = selectedBooking.trim();
            System.out.println("Selected Booking String: " + selectedBooking); // Debugging print

            // Split by the format ' | Seat: ' and ' | Reservation ID: '
            String[] parts = selectedBooking.split(" \\| Seat: | \\| Reservation ID: ");

            if (parts.length == 3) {
                // Extract train name, seat number, and reservation ID
                String trainName = parts[0].trim();
                int seatNumber = Integer.parseInt(parts[1].trim()); // Parse the seat number
                int reservationId = Integer.parseInt(parts[2].trim()); // Parse the reservation ID

                // Debugging prints
                System.out.println("Train Name: " + trainName);
                System.out.println("Seat Number: " + seatNumber);
                System.out.println("Reservation ID: " + reservationId);

                // Get train_id and seat_id using train_name and seat_number
                int trainId = getTrainId(conn, trainName);
                int seatId = getSeatId(conn, trainId, seatNumber);

                // Delete the reservation from the database
                String cancelQuery = "DELETE FROM reservations WHERE reservation_id = ?";
                try (PreparedStatement pst = conn.prepareStatement(cancelQuery)) {
                    pst.setInt(1, reservationId);
                    int affectedRows = pst.executeUpdate(); // Check if rows were affected

                    if (affectedRows > 0) {
                        // Mark the seat as available again (is_booked = FALSE)
                        String updateSeatQuery = "UPDATE seats SET is_booked = FALSE WHERE seat_id = ?";
                        try (PreparedStatement pstUpdateSeat = conn.prepareStatement(updateSeatQuery)) {
                            pstUpdateSeat.setInt(1, seatId);
                            int updatedRows = pstUpdateSeat.executeUpdate(); // Check if rows were updated

                            if (updatedRows > 0) {
                                JOptionPane.showMessageDialog(this, "Booking canceled and seat is now available.");
                                // Call viewMyBookings() to update the booking list after cancellation
                                viewMyBookings(); // Refresh the view
                            } else {
                                JOptionPane.showMessageDialog(this, "Failed to update seat status.");
                            }
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to cancel booking.");
                    }
                }
            } else {
                System.out.println("Incorrect format for booking: " + selectedBooking);
                JOptionPane.showMessageDialog(this, "Invalid booking format.");
            }
        } catch (NumberFormatException e) {
            // Catch parsing errors and display a friendly message
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error parsing booking information.");
        }
    }

    // Method to view user's bookings
    private void viewMyBookings() {
        String url = "jdbc:mysql://localhost:3306/reservation_system";
        String user = "root";
        String pass = "Rahulsg@2005";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            String query = "SELECT trains.train_name, seats.seat_number, reservations.booking_date " +
                    "FROM reservations " +
                    "JOIN seats ON reservations.seat_id = seats.seat_id " +
                    "JOIN trains ON reservations.train_id = trains.train_id " +
                    "WHERE reservations.user_id = ? " +
                    "ORDER BY reservations.booking_date DESC";

            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setInt(1, userId);

                try (ResultSet rs = pst.executeQuery()) {
                    DefaultListModel<String> bookingListModel = new DefaultListModel<>();
                    while (rs.next()) {
                        String bookingDetails = rs.getString("train_name") + " | Seat: " +
                                rs.getInt("seat_number") + " | Booking Date: " +
                                rs.getDate("booking_date");
                        bookingListModel.addElement(bookingDetails);
                    }

                    JList<String> bookingList = new JList<>(bookingListModel);
                    JScrollPane bookingScrollPane = new JScrollPane(bookingList);
                    JOptionPane.showMessageDialog(this, bookingScrollPane, "Your Bookings (Latest Last)",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}
