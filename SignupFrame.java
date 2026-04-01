import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class SignupFrame extends JFrame {
    private JTextField nameField, usernameField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton signupButton;

    public SignupFrame() {
        setTitle("Signup");
        setSize(350, 300);
        setLayout(new GridLayout(6, 2, 10, 10));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(new JLabel("Full Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Email:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        add(new JLabel("Confirm Password:"));
        confirmPasswordField = new JPasswordField();
        add(confirmPasswordField);

        signupButton = new JButton("Sign Up");
        add(signupButton);

        signupButton.addActionListener(e -> signupUser());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void signupUser() {
        String name = nameField.getText();
        String email = usernameField.getText(); // since you have `email`, not `username`
        String password = String.valueOf(passwordField.getPassword());
        String confirmPassword = String.valueOf(confirmPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/reservation_system", "root", "Rahulsg@2005")) {
            String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password); // Hash this in real apps

            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Signup successful!");
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Signup failed!");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Email already exists!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SignupFrame::new);
    }
}
