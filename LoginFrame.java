import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, signupButton;

    public LoginFrame() {
        // Frame Settings
        setTitle("Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Background color
        getContentPane().setBackground(Color.WHITE);

        // Main content panel with padding and center layout
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20); // Padding around components
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // Email Label
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        contentPanel.add(emailLabel, gbc);

        // Email Field
        gbc.gridy++;
        emailField = new JTextField(20);
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        emailField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        contentPanel.add(emailField, gbc);

        // Password Label
        gbc.gridy++;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        contentPanel.add(passwordLabel, gbc);

        // Password Field
        gbc.gridy++;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        contentPanel.add(passwordField, gbc);

        // Button Panel
        gbc.gridy++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(Color.WHITE);
        loginButton = new JButton("Login");
        signupButton = new JButton("Signup");
        customizeButton(loginButton);
        customizeButton(signupButton);
        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);
        contentPanel.add(buttonPanel, gbc);

        // Add content to frame
        add(contentPanel, BorderLayout.CENTER);

        // Button actions
        loginButton.addActionListener(e -> handleLogin());
        signupButton.addActionListener(e -> {
            new SignupFrame().setVisible(true);
        });
    }

    // Customize buttons with styles
    private void customizeButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(0, 123, 255));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(120, 40));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        button.setBorder(new javax.swing.border.LineBorder(new Color(0, 123, 255), 2, true));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 101, 204));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 123, 255));
            }
        });
    }

    // Handle login logic
    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        int userId = authenticateUser(email, password);
        if (userId != -1) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            new MainDashboard(userId).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password.");
        }
    }

    // Authenticate and return user ID or -1 if invalid
    private int authenticateUser(String email, String password) {
        String url = "jdbc:mysql://localhost:3306/reservation_system";
        String user = "root";
        String pass = "Rahulsg@2005";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(url, user, pass)) {
                String query = "SELECT user_id FROM users WHERE email = ? AND password = ?";
                try (PreparedStatement pst = conn.prepareStatement(query)) {
                    pst.setString(1, email);
                    pst.setString(2, password);

                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            return rs.getInt("user_id");
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }

        return -1;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
