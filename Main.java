import java.sql.*;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Create and show login screen
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Method to get a list of available trains from the database
    public static String getAvailableTrains() {
        StringBuilder trains = new StringBuilder();
        String url = "jdbc:mysql://localhost:3306/reservation_system";
        String user = "root"; // MySQL username
        String password = "Rahulsg@2005"; // MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM trains");
            while (rs.next()) {
                trains.append("Train ID: ").append(rs.getInt("train_id"))
                        .append(", Name: ").append(rs.getString("train_name"))
                        .append("\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trains.toString();
    }

    // Method to get available seats for a specific train from the database
    public static String getAvailableSeats(int trainId) {
        StringBuilder seats = new StringBuilder();
        String url = "jdbc:mysql://localhost:3306/reservation_system";
        String user = "root"; // MySQL username
        String password = "Rahulsg@2005"; // MySQL password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String query = "SELECT * FROM seats WHERE train_id = ? AND is_booked = FALSE";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, trainId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                seats.append("Seat No: ").append(rs.getInt("seat_number")).append("\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seats.toString();
    }
}
