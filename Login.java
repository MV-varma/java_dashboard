import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class Login extends JFrame {

    private final JTextField username;
    private final JPasswordField password;
    private final JButton loginButton;
    private final JButton clearButton;

    public Login() {
        setTitle("Login Form");
        setSize(650, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JPanel leftPanel = new JPanel();
        leftPanel.setBounds(15, 15, 240, 280);
        leftPanel.setBackground(new Color(230, 242, 255));
        leftPanel.setLayout(null);
        add(leftPanel);

        JLabel logo = new JLabel("HOTEL", JLabel.CENTER);
        logo.setFont(new Font("Arial", Font.BOLD, 35));
        logo.setForeground(new Color(30, 80, 200));
        logo.setBounds(20, 40, 200, 60);
        leftPanel.add(logo);

        JLabel title = new JLabel(
                "<html><center>Hotel Management<br>System</center></html>",
                JLabel.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(10, 110, 220, 60);
        leftPanel.add(title);

        JLabel subtitle = new JLabel("Book - Host - Delight", JLabel.CENTER);
        subtitle.setBounds(10, 180, 220, 30);
        leftPanel.add(subtitle);

        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(280, 20, 300, 25);
        add(userLabel);

        username = new JTextField();
        username.setBounds(280, 45, 320, 35);
        add(username);

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(280, 85, 300, 25);
        add(passLabel);

        password = new JPasswordField();
        password.setBounds(280, 110, 320, 35);
        add(password);

        loginButton = new JButton("Login");
        loginButton.setBounds(280, 165, 320, 40);
        loginButton.setBackground(new Color(30, 75, 210));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setOpaque(true);
        add(loginButton);

        clearButton = new JButton("Clear");
        clearButton.setBounds(280, 215, 320, 40);
        add(clearButton);

        getRootPane().setDefaultButton(loginButton);

        loginButton.addActionListener(e -> attemptLogin());

        clearButton.addActionListener(e -> {
            username.setText("");
            password.setText("");
            username.requestFocusInWindow();
        });

        setVisible(true);
    }

    private void attemptLogin() {
        String user = username.getText().trim();
        char[] passChars = password.getPassword();

        if (user.isEmpty() || passChars.length == 0) {
            Arrays.fill(passChars, '\0');
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        String pass = new String(passChars);
        Arrays.fill(passChars, '\0');
        password.setText("");

        loginButton.setEnabled(false);
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            private String errorMessage;

            @Override
            protected Boolean doInBackground() {
                String sql = "SELECT password_hash FROM users WHERE username = ?";
                try (Connection conn = DatabaseConfig.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, user);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return false;
                        }
                        String storedPass = rs.getString("password");
                        return pass.equals(storedPass);
                    }
                } catch (SQLException ex) {
                    errorMessage = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    Boolean ok = get();
                    if (ok == null) {
                        JOptionPane.showMessageDialog(
                                Login.this,
                                "Database connection failed: " + errorMessage,
                                "Login Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    } else if (ok) {
                        HotelNavigator.openDashboard();
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                Login.this,
                                "Invalid Username or Password",
                                "Login Failed",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            Login.this,
                            "Unexpected login error: " + ex.getMessage(),
                            "Login Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}