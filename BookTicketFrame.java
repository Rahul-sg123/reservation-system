import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;

public class BookTicketFrame extends JFrame {
    private JComboBox<String> trainList;
    private JComboBox<Integer> seatList;
    private JButton bookButton;

    public BookTicketFrame(int userId) {
        setTitle("Book Ticket");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new FlowLayout());

        trainList = new JComboBox<>();
        seatList = new JComboBox<>();
        bookButton = new JButton("Book Seat");

        add(new JLabel("Select Train:"));
        add(trainList);
        add(new JLabel("Available Seats:"));
        add(seatList);
        add(bookButton);

        loadTrains();

        trainList.addActionListener(e -> loadSeats());

        bookButton.addActionListener(e -> bookSeat(userId));

        setVisible(true);
    }

    private void loadTrains() {
        trainList.removeAllItems();
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/reservation_system", "root",
                "Rahulsg@2005")) {
            String sql = "SELECT train_id, train_name FROM trains";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("train_id");
                String name = rs.getString("train_name");
                trainList.addItem(id + " - " + name);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadSeats() {
        seatList.removeAllItems();
        if (trainList.getSelectedItem() == null)
            return;

        int trainId = Integer.parseInt(trainList.getSelectedItem().toString().split(" - ")[0]);

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/reservation_system", "root",
                "Rahulsg@2005")) {
            String sql = "SELECT seat_number FROM seats WHERE train_id = ? AND is_booked = FALSE";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, trainId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                seatList.addItem(rs.getInt("seat_number"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void bookSeat(int userId) {
        if (trainList.getSelectedItem() == null || seatList.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select both train and seat.");
            return;
        }

        int trainId = Integer.parseInt(trainList.getSelectedItem().toString().split(" - ")[0]);
        int seatNumber = (Integer) seatList.getSelectedItem();

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/reservation_system", "root",
                "Rahulsg@2005")) {
            conn.setAutoCommit(false);

            // Get seat_id
            String seatQuery = "SELECT seat_id FROM seats WHERE train_id = ? AND seat_number = ? AND is_booked = FALSE";
            PreparedStatement pst = conn.prepareStatement(seatQuery);
            pst.setInt(1, trainId);
            pst.setInt(2, seatNumber);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int seatId = rs.getInt("seat_id");

                // Insert reservation
                String reserveSql = "INSERT INTO reservations (user_id, train_id, seat_id, booking_date) VALUES (?, ?, ?, ?)";
                PreparedStatement insert = conn.prepareStatement(reserveSql);
                insert.setInt(1, userId);
                insert.setInt(2, trainId);
                insert.setInt(3, seatId);
                insert.setDate(4, Date.valueOf(LocalDate.now()));
                insert.executeUpdate();

                // Update seat to booked
                String updateSql = "UPDATE seats SET is_booked = TRUE WHERE seat_id = ?";
                PreparedStatement update = conn.prepareStatement(updateSql);
                update.setInt(1, seatId);
                update.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Seat booked successfully!");
                loadSeats(); // Refresh available seats
            } else {
                JOptionPane.showMessageDialog(this, "Seat already booked or not available.");
                conn.rollback();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
