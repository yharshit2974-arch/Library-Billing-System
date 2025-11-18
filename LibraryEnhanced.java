import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import com.toedter.calendar.JDateChooser;

public class LibraryEnhanced extends JFrame implements ActionListener {
    public JLabel l1, l2, l3, l4, l5, l6, l7, l8, userLabel;
    public JTextField t1, t4, t5, t6;
    private JLabel generateHintLabel;
    public JSpinner spIssue, spReturn;
    public JDateChooser issueChooser, returnChooser;
    JButton b1, b2, b3, b4;
    Font f1, f2, f3, f4;
    public double fine = 5.00, totalfine;
    public long totaldays, daysoverdue;
    private DatabaseManager dbManager;
    private String currentUser = "admin";

    public LibraryEnhanced() {
        // Initialize database
        dbManager = new DatabaseManager();

        f1 = new Font("Segoe UI", Font.BOLD, 32);
        f2 = new Font("Segoe UI", Font.BOLD, 18);
        f3 = new Font("Segoe UI", Font.BOLD, 14);
        f4 = new Font("Segoe UI", Font.PLAIN, 12);

        setSize(1100, 800);
        setTitle("Library Billing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main container
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(new Color(240, 240, 245));

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        
        // Content Panel
        JPanel contentPanel = createContentPanel();

        mainContainer.add(headerPanel, BorderLayout.NORTH);
        mainContainer.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainContainer);
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(41, 128, 185),
                    getWidth(), 0, new Color(52, 152, 219)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        headerPanel.setPreferredSize(new Dimension(0, 80));

        JLabel logoLabel = new JLabel("📚 Library Billing System");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logoLabel.setForeground(Color.WHITE);

        userLabel = new JLabel("Welcome, " + currentUser);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(192, 57, 43));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.add(logoLabel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(userLabel);
        rightPanel.add(logoutButton);

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(240, 240, 245));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Title
        l1 = new JLabel("Book Issue & Fine Calculation");
        l1.setFont(f1);
        l1.setForeground(new Color(41, 128, 185));
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.add(l1);

        // Form Panel
        JPanel formPanel = createFormPanel();

        // Button Panel
        JPanel buttonPanel = createButtonPanel();

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(titlePanel, BorderLayout.NORTH);
        centerPanel.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(centerPanel, BorderLayout.CENTER);
        return contentPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Book Name
        l2 = createStyledLabel("📖 Book Name:");
        t1 = createStyledTextField();
        addFormRow(formPanel, gbc, 0, l2, t1);

        // Issue Date
        l3 = createStyledLabel("📅 Issue Date:");
        issueChooser = new JDateChooser(new Date());
        issueChooser.setDateFormatString("dd/MM/yyyy");
        addFormRow(formPanel, gbc, 1, l3, issueChooser);

        // Return Date
        l4 = createStyledLabel("📅 Return Date:");
        returnChooser = new JDateChooser(new Date());
        returnChooser.setDateFormatString("dd/MM/yyyy");
        addFormRow(formPanel, gbc, 2, l4, returnChooser);

        // Total Days
        l5 = createStyledLabel("📊 Total Days:");
        t4 = createReadOnlyTextField();
        addFormRow(formPanel, gbc, 3, l5, t4);

        // Days Overdue
        l7 = createStyledLabel("⚠️ Days Overdue:");
        t5 = createReadOnlyTextField();
        addFormRow(formPanel, gbc, 4, l7, t5);

        // Total Fine
        l8 = createStyledLabel("💰 Total Fine:");
        t6 = createReadOnlyTextField();
        addFormRow(formPanel, gbc, 5, l8, t6);

        // Note
        l6 = createStyledLabel("📌 Note: Fine Rate = Rs. 5.00 per day (After 7 days grace period)");
        l6.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        l6.setForeground(new Color(192, 57, 43));
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        formPanel.add(l6, gbc);

        return formPanel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(f3);
        label.setForeground(new Color(52, 73, 94));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(f4);
        field.setBorder(new RoundedBorder(8, new Color(200, 200, 200)));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(300, 35));
        return field;
    }

    private JTextField createReadOnlyTextField() {
        JTextField field = new JTextField(20);
        field.setFont(f4);
        field.setBorder(new RoundedBorder(8, new Color(220, 220, 220)));
        field.setBackground(new Color(245, 245, 245));
        field.setEditable(false);
        field.setForeground(new Color(52, 73, 94));
        field.setPreferredSize(new Dimension(300, 35));
        return field;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);

        b1 = UIUtils.makeButton("Calculate Fine", new Color(52, 152, 219), new Font("Segoe UI", Font.BOLD, 13), 140, 40);
        b1.addActionListener(this);
        buttonPanel.add(b1);

        b2 = UIUtils.makeButton("Generate Bill", new Color(46, 204, 113), new Font("Segoe UI", Font.BOLD, 13), 140, 40);
        // Disabled until user presses Calculate Fine
        b2.setEnabled(false);
        b2.setToolTipText("Calculate fine first");
        b2.addActionListener(this);
        buttonPanel.add(b2);

        b3 = UIUtils.makeButton("Clear", new Color(155, 89, 182), new Font("Segoe UI", Font.BOLD, 13), 140, 40);
        b3.addActionListener(this);
        buttonPanel.add(b3);
        // History button
        JButton bHistory = UIUtils.makeButton("History", new Color(52, 73, 94), new Font("Segoe UI", Font.BOLD, 13), 140, 40);
        bHistory.addActionListener(e -> {
            FineHistoryDialog dlg = new FineHistoryDialog(this);
            dlg.setVisible(true);
        });
        buttonPanel.add(bHistory);

        b4 = UIUtils.makeButton("Exit", new Color(231, 76, 60), new Font("Segoe UI", Font.BOLD, 13), 140, 40);
        b4.addActionListener(this);
        buttonPanel.add(b4);

        // Small helper label to indicate Generate requires calculation (more prominent)
        generateHintLabel = UIUtils.makeHintLabel("\u2139 Calculate fine first", new Font("Segoe UI", Font.BOLD, 12), new Color(211, 84, 0));
        generateHintLabel.setVisible(!b2.isEnabled());
        buttonPanel.add(generateHintLabel);

        return buttonPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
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
        if (e.getSource() == b1) {
            try {
                Date d1 = issueChooser.getDate();
                Date d2 = returnChooser.getDate();
                LocalDate date1 = d1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate date2 = d2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                totaldays = ChronoUnit.DAYS.between(date1, date2);
                // If return date is before issue date, treat as invalid
                if (totaldays < 0) {
                    t4.setText("Invalid Date");
                    t5.setText("0");
                    t6.setText("0.00");
                    return;
                }

                long rawOverdue = totaldays - 7; // may be negative
                daysoverdue = Math.max(0, rawOverdue); // never negative
                totalfine = fine * daysoverdue; // now non-negative

                t4.setText(Long.toString(totaldays));
                t5.setText(Long.toString(daysoverdue));
                t6.setText(String.format("%.2f", totalfine));
                // Enable Generate Bill after a successful calculation (even if fine is 0)
                if (b2 != null) {
                    b2.setEnabled(true);
                    b2.setToolTipText("Click to generate bill");
                }
                if (generateHintLabel != null) generateHintLabel.setVisible(false);
            } catch (Exception ex) {
                t4.setText("Invalid Date");
                if (b2 != null) {
                    b2.setEnabled(false);
                    b2.setToolTipText("Calculate fine first");
                }
                if (generateHintLabel != null) generateHintLabel.setVisible(true);
            }
        }

        if (e.getSource() == b2) {
            String bookName = t1.getText().trim();
            if (bookName.isEmpty()) {
                Toast.showToast(this, "please fill the book name", 2800, Toast.Type.ERROR);
                return;
            }

            Date d1 = issueChooser.getDate();
            Date d2 = returnChooser.getDate();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String issueDate = d1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(formatter);
            String returnDate = d2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(formatter);

            // Create bill window
            JFrame billFrame = new JFrame("Fine Receipt");
            billFrame.setSize(600, 500);
            billFrame.setLocationRelativeTo(this);
            billFrame.setResizable(false);

            JPanel billPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setColor(new Color(255, 250, 205));
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            billPanel.setLayout(new BoxLayout(billPanel, BoxLayout.Y_AXIS));
            billPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

            JLabel billTitle = new JLabel("📄 Fine Receipt");
            billTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
            billTitle.setAlignmentX(JLabel.CENTER_ALIGNMENT);

            String[] billInfo = {
                "Book Name: " + bookName,
                "Issue Date: " + issueDate,
                "Return Date: " + returnDate,
                "Total Days: " + t4.getText(),
                "Overdue Days: " + t5.getText(),
                "Fine Rate: Rs. 5.00 per day",
                "",
                "Total Fine: Rs. " + t6.getText()
            };

            billPanel.add(billTitle);
            billPanel.add(Box.createVerticalStrut(30));

            for (String info : billInfo) {
                JLabel label = new JLabel(info);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                label.setAlignmentX(JLabel.CENTER_ALIGNMENT);
                billPanel.add(label);
                billPanel.add(Box.createVerticalStrut(10));
            }

            billPanel.add(Box.createVerticalStrut(20));
            JButton closeBtn = new JButton("Close");
            closeBtn.setAlignmentX(JButton.CENTER_ALIGNMENT);
            closeBtn.addActionListener(e1 -> billFrame.dispose());
            billPanel.add(closeBtn);

            billFrame.setContentPane(billPanel);
            billFrame.setVisible(true);

            // Save to database (ensure values saved are non-negative for overdue and fine)
            long saveOverdue = Math.max(0, daysoverdue);
            double saveFine = Math.max(0.0, totalfine);
            dbManager.saveTransaction(bookName, issueDate, returnDate, totaldays, saveOverdue, saveFine);
            // After generating a bill, require recalculation for next bill
            if (b2 != null) {
                b2.setEnabled(false);
                b2.setToolTipText("Calculate fine first");
            }
            if (generateHintLabel != null) generateHintLabel.setVisible(true);
        }

        if (e.getSource() == b4) {
            dbManager.closeConnection();
            dispose();
            new LoginPage();
        }

        if (e.getSource() == b3) {
            t1.setText("");
            issueChooser.setDate(new Date());
            returnChooser.setDate(new Date());
            t4.setText("");
            t5.setText("");
            t6.setText("");
            if (b2 != null) {
                b2.setEnabled(false);
                b2.setToolTipText("Calculate fine first");
            }
        }
    }
}

// Note: Using shared `RoundedBorder` class from RoundedBorder.java
