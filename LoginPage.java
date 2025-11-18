import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginPage extends JFrame implements ActionListener {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, signupButton;
    private JLabel titleLabel, userLabel, passLabel;
    private JCheckBox rememberMe;

    public LoginPage() {
        setTitle("Library Billing System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Create main panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(70, 130, 180),
                    0, getHeight(), new Color(25, 60, 120)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(25, 60, 120));
        topPanel.setBorder(new EmptyBorder(30, 20, 30, 20));
        
        titleLabel = new JLabel("📚 Library Billing System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel);
        
        // Center panel with login form
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        // Username label and field
        userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        centerPanel.add(userLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        
        usernameField = UIUtils.makeTextField(20, new Font("Segoe UI", Font.PLAIN, 14), 10);
        centerPanel.add(usernameField);
        centerPanel.add(Box.createVerticalStrut(20));
        
        // Password label and field
        passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(Color.WHITE);
        centerPanel.add(passLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        
        passwordField = UIUtils.makePasswordField(20, new Font("Segoe UI", Font.PLAIN, 14), 10);
        centerPanel.add(passwordField);
        centerPanel.add(Box.createVerticalStrut(15));
        
        // Remember me checkbox
        rememberMe = new JCheckBox("Remember me");
        rememberMe.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rememberMe.setForeground(Color.WHITE);
        rememberMe.setOpaque(false);
        rememberMe.setFocusPainted(false);
        centerPanel.add(rememberMe);
        centerPanel.add(Box.createVerticalStrut(30));
        
        // Login button
        loginButton = UIUtils.makeButton("Login", new Color(76, 175, 80), new Font("Segoe UI", Font.BOLD, 16), 150, 45);
        loginButton.addActionListener(this);
        centerPanel.add(loginButton);
        centerPanel.add(Box.createVerticalStrut(15));
        
        // Signup button
        signupButton = UIUtils.makeButton("Sign Up", new Color(33, 150, 243), new Font("Segoe UI", Font.BOLD, 16), 150, 45);
        signupButton.addActionListener(this);
        centerPanel.add(signupButton);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        setVisible(true);
    }
    
    // Using UIUtils for button/text styling
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                Toast.showToast(this, "Please enter both username and password!", 2800);
            } else {
                // default admin fallback
                if (username.equals("admin") && password.equals("admin")) {
                    dispose();
                    new Library();
                    return;
                }

                DatabaseManager db = new DatabaseManager();
                DatabaseManager.AuthResult ar = db.authenticateUserWithStatus(username, password);
                if (ar.authenticated) {
                    if (ar.needsPasswordReset) {
                        // force password reset dialog
                        JPanel panel = new JPanel(new GridLayout(0, 1));
                        panel.add(new JLabel("Your account requires a password reset. Enter new password:"));
                        JPasswordField np1 = new JPasswordField();
                        JPasswordField np2 = new JPasswordField();
                        panel.add(np1);
                        panel.add(new JLabel("Confirm password:"));
                        panel.add(np2);

                        int res = JOptionPane.showConfirmDialog(this, panel, "Reset Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                        if (res == JOptionPane.OK_OPTION) {
                            String newp1 = new String(np1.getPassword());
                            String newp2 = new String(np2.getPassword());
                            String validation = PasswordUtils.validatePassword(newp1);
                            if (validation != null) {
                                Toast.showToast(this, validation, 3200, Toast.Type.ERROR);
                                return;
                            }
                            if (!newp1.equals(newp2)) {
                                Toast.showToast(this, "Passwords do not match", 2800, Toast.Type.ERROR);
                                return;
                            }
                            boolean updated = db.updateUserPassword(username, newp1);
                            if (updated) {
                                Toast.showToast(this, "Password updated — logging in", 2200, Toast.Type.SUCCESS);
                                dispose();
                                new Library();
                            } else {
                                Toast.showToast(this, "Could not update password. Try again.", 3000, Toast.Type.ERROR);
                            }
                        } else {
                            Toast.showToast(this, "Password reset required to continue", 2800, Toast.Type.ERROR);
                        }
                    } else {
                        dispose();
                        new Library();
                    }
                } else {
                    Toast.showToast(this, "Invalid credentials — try again", 3000, Toast.Type.ERROR);
                }
            }
        } else if (e.getSource() == signupButton) {
            dispose();
            new SignupPage();
        }
    }
    
    public static void main(String[] args) {
        // Try to enable FlatLaf if available; otherwise fall back to system L&F
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf");
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}

// Using shared `RoundedBorder` from RoundedBorder.java
