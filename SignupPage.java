import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class SignupPage extends JFrame implements ActionListener {
    private JTextField nameField, emailField, usernameField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton signupButton, backButton;
    private JLabel titleLabel;
    private JCheckBox agreeTerms;

    public SignupPage() {
        setTitle("Library Billing System - Sign Up");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Create main panel with gradient
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(70, 130, 180),
                    0, getHeight(), new Color(25, 60, 120)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        // Top panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(25, 60, 120));
        topPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        titleLabel = new JLabel("📚 Create Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel);
        
        // Scroll pane for form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        // Full Name
        addFormField(formPanel, "Full Name:", nameField = createStyledTextField());
        formPanel.add(Box.createVerticalStrut(15));
        
        // Email
        addFormField(formPanel, "Email:", emailField = createStyledTextField());
        formPanel.add(Box.createVerticalStrut(15));
        
        // Username
        addFormField(formPanel, "Username:", usernameField = createStyledTextField());
        formPanel.add(Box.createVerticalStrut(15));
        
        // Password
        addFormField(formPanel, "Password:", passwordField = createStyledPasswordField());
        formPanel.add(Box.createVerticalStrut(15));
        
        // Confirm Password
        addFormField(formPanel, "Confirm Password:", confirmPasswordField = createStyledPasswordField());
        formPanel.add(Box.createVerticalStrut(15));
        
        // Terms checkbox
        agreeTerms = new JCheckBox("I agree to Terms & Conditions");
        agreeTerms.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        agreeTerms.setForeground(Color.WHITE);
        agreeTerms.setOpaque(false);
        agreeTerms.setFocusPainted(false);
        formPanel.add(agreeTerms);
        formPanel.add(Box.createVerticalStrut(25));
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));
        
        signupButton = createStyledButton("Sign Up", new Color(76, 175, 80));
        signupButton.addActionListener(this);
        buttonPanel.add(signupButton);
        
        backButton = createStyledButton("Back to Login", new Color(158, 158, 158));
        backButton.addActionListener(this);
        buttonPanel.add(backButton);
        
        formPanel.add(buttonPanel);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        setVisible(true);
    }
    
    private void addFormField(JPanel panel, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(Color.WHITE);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField(25);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new RoundedBorder(8, new Color(200, 200, 200)));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(300, 38));
        field.setMaximumSize(new Dimension(400, 38));
        return field;
    }
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(25);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new RoundedBorder(8, new Color(200, 200, 200)));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(300, 38));
        field.setMaximumSize(new Dimension(400, 38));
        return field;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(new RoundedBorder(8, bgColor));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == signupButton) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (name.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.showToast(this, "Please fill all fields!", 2800, Toast.Type.ERROR);
            } else if (!password.equals(confirmPassword)) {
                Toast.showToast(this, "Passwords do not match!", 3000, Toast.Type.ERROR);
            } else if (!agreeTerms.isSelected()) {
                Toast.showToast(this, "Please agree to terms and conditions!", 3000, Toast.Type.ERROR);
            } else {
                String validation = PasswordUtils.validatePassword(password);
                if (validation != null) {
                    Toast.showToast(this, validation, 3200, Toast.Type.ERROR);
                    return;
                }
                DatabaseManager db = new DatabaseManager();
                boolean ok = db.registerUser(name, email, username, password);
                if (ok) {
                    Toast.showToast(this, "Account created successfully — " + username, 3000, Toast.Type.SUCCESS);
                    dispose();
                    new LoginPage();
                } else {
                    Toast.showToast(this, "Username already exists. Choose another.", 3500, Toast.Type.ERROR);
                }
            }
        } else if (e.getSource() == backButton) {
            dispose();
            new LoginPage();
        }
    }
}
