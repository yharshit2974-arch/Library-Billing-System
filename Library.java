import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.swing.*;
import com.toedter.calendar.JDateChooser;
public class Library extends JFrame implements ActionListener
{
    public JLabel l1,l2,l3,l4,l5,l6,l7,l8;
    public JTextField t1,t4,t5,t6;
    public JSpinner spIssue, spReturn;
    public JDateChooser issueChooser, returnChooser;
    JButton b1,b2,b3,b4;
    private JLabel generateHintLabel;
    Font f1,f2,f3,f4;
    public double fine=5.00,totalfine;
    public long totaldays,daysoverdue;
    private DatabaseManager dbManager;
    public Library()
    {
        // Initialize database
        dbManager = new DatabaseManager();
        
        f1=new Font("Arial Black",Font.BOLD,50);
        f2=new Font("Serif",Font.BOLD,30);
        f3=new Font("Serif",Font.BOLD,24);
        f4=new Font("Serif",Font.BOLD,18);
    getContentPane().setBackground(Color.gray);
    setSize(1000,700);
    setTitle("Library Billing System");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    l1=new JLabel("WELCOME TO LIBRARY MANAGEMENT SYSTEM");
    l1.setFont(f1);
    b1=new JButton("Calculate Fine");
    b3=new JButton("Clear");
    b4=new JButton("Exit");
    b2=new JButton("Generate Bill");
    l2=new JLabel("Book Name");
    l6=new JLabel("* Note: Fine Rate Per day = 5.00 (After one week of book issue date)");
    l3=new JLabel("Issue date (select below)");
    l4=new JLabel("Return date (select below)");
    l5=new JLabel("Total days");
    l7=new JLabel("Days Overdue");
    l8=new JLabel("Total fine");
    t1=new JTextField(20);
    // Date choosers (JCalendar / JDateChooser)
    issueChooser = new JDateChooser(new Date());
    issueChooser.setDateFormatString("dd/MM/yyyy");

    returnChooser = new JDateChooser(new Date());
    returnChooser.setDateFormatString("dd/MM/yyyy");

    t4=new JTextField(20);
    t5=new JTextField(20);
    t6=new JTextField(20);
    l2.setFont(f3);
    l3.setFont(f3);
    l4.setFont(f3);
    l5.setFont(f3);
    l6.setFont(f4);
    l7.setFont(f3);
    l8.setFont(f3);
    b1.setFont(f2);
    b2.setFont(f2);
    b3.setFont(f2);
    b4.setFont(f2);
    t1.setFont(f3);
    // JDateChooser editors - set font on the editor component
    issueChooser.getDateEditor().getUiComponent().setFont(f3);
    returnChooser.getDateEditor().getUiComponent().setFont(f3);
    t4.setFont(f3);
    t5.setFont(f3);
    t6.setFont(f3);

    // Use GridBagLayout for a scalable layout
    GridBagLayout gbl = new GridBagLayout();
    GridBagConstraints gbc = new GridBagConstraints();
    getContentPane().setLayout(gbl);
    gbc.insets = new Insets(8,12,8,12);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Title - span two columns
    gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
    getContentPane().add(l1, gbc);

    gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
    // Row 1 - Book Name
    gbc.gridy = 1; gbc.gridx = 0; getContentPane().add(l2, gbc);
    gbc.gridx = 1; getContentPane().add(t1, gbc);

    // Row 2 - Issue Date
    gbc.gridy = 2; gbc.gridx = 0; getContentPane().add(l3, gbc);
    gbc.gridx = 1; getContentPane().add(issueChooser, gbc);

    // Row 3 - Return Date
    gbc.gridy = 3; gbc.gridx = 0; getContentPane().add(l4, gbc);
    gbc.gridx = 1; getContentPane().add(returnChooser, gbc);

    // Row 4 - Total Days
    gbc.gridy = 4; gbc.gridx = 0; getContentPane().add(l5, gbc);
    gbc.gridx = 1; getContentPane().add(t4, gbc);

    // Row 5 - Days Overdue
    gbc.gridy = 5; gbc.gridx = 0; getContentPane().add(l7, gbc);
    gbc.gridx = 1; getContentPane().add(t5, gbc);

    // Row 6 - Total Fine
    gbc.gridy = 6; gbc.gridx = 0; getContentPane().add(l8, gbc);
    gbc.gridx = 1; getContentPane().add(t6, gbc);

    // Row 7 - Note
    gbc.gridy = 7; gbc.gridx = 0; gbc.gridwidth = 2; getContentPane().add(l6, gbc);
    gbc.gridwidth = 1;

    // Row 8 - Buttons in a centered panel
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,20,0));
    btnPanel.setBackground(getContentPane().getBackground());
    btnPanel.add(b2);
    btnPanel.add(b1);
    btnPanel.add(b3);
    btnPanel.add(b4);
    // History button
    JButton hbtn = UIUtils.makeButton("History", new Color(52,73,94), new Font("Segoe UI", Font.BOLD, 14), 140, 40);
    hbtn.addActionListener(e -> {
        FineHistoryDialog dlg = new FineHistoryDialog(this);
        dlg.setVisible(true);
    });
    btnPanel.add(hbtn);
        // helper label for generate (prominent)
        generateHintLabel = UIUtils.makeHintLabel("\u2139 Calculate fine first", new Font("Segoe UI", Font.BOLD, 14), new Color(211,84,0));
        generateHintLabel.setVisible(!b2.isEnabled());
        btnPanel.add(generateHintLabel);
    gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2; getContentPane().add(btnPanel, gbc);
    gbc.gridwidth = 1;
        b1.addActionListener(this);
            // Disable Generate Bill until Calculate is pressed
            b2.setEnabled(false);
            b2.setToolTipText("Calculate fine first");
            b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(this);
        b1.setBackground(Color.CYAN);
    b2.setBackground(Color.yellow);
    b3.setBackground(Color.red);
    b4.setBackground(Color.green);

    // show after layout
    setVisible(true);

    }
        public void actionPerformed(ActionEvent e)
    {
        if(e.getSource()==b1)
        {
        try {
            Date d1 = issueChooser.getDate();
            Date d2 = returnChooser.getDate();
            LocalDate date1 = d1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate date2 = d2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            totaldays = ChronoUnit.DAYS.between(date1, date2);
            // invalid if return before issue
            if (totaldays < 0) {
                t4.setText("Invalid Date");
                t5.setText("0");
                t6.setText("0.00");
                if (b2 != null) {
                    b2.setEnabled(false);
                    b2.setToolTipText("Calculate fine first");
                }
                return;
            }

            long rawOverdue = totaldays - 7;
            daysoverdue = Math.max(0, rawOverdue); // never negative
            totalfine = fine * daysoverdue; // computed from clamped overdue

            t4.setText(Long.toString(totaldays));
            t5.setText(Long.toString(daysoverdue));
            t6.setText(String.format("%.2f", totalfine));
            // enable Generate Bill after successful calculation
            if (b2 != null) {
                b2.setEnabled(true);
                b2.setToolTipText("Click to generate bill");
            }
                    if (generateHintLabel != null) generateHintLabel.setVisible(false);
        }
         catch (Exception ex) 
        {
            t4.setText("Invalid Date");    
        }
    }
             if(e.getSource()==b2)
             {
                 String bookName = t1.getText().trim();
                 if (bookName.isEmpty()) {
                     Toast.showToast(this, "please fill the book name", 2800, Toast.Type.ERROR);
                     return;
                 }

                 JFrame f=new JFrame("Bill Receipt");
                 f.setLayout(new GridLayout(8,1));
                 f.setSize(900,800);
                 f.setVisible(true);
                 f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                 JLabel a1,a2,a3,a4,a5,a6,a7;
                 Font f5,f6;
                 String s,s1,s2,s3,s4;
                 f5=new Font("Arial Black",Font.BOLD,40);
                f6=new Font("Serif",Font.BOLD,30);
                 a1=new JLabel(" Fine Receipt");
                 a1.setFont(f5);
                 a2=new JLabel();
                 s = bookName;
                 a2.setText("Book Name : "+s);
                a3=new JLabel();
                 // format dates from choosers
                 Date d1 = issueChooser.getDate();
                 Date d2 = returnChooser.getDate();
                 DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                 s1 = d1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(formatter);
                 a3.setText("Book Issue Date : "+s1);
                 a4=new JLabel();
                 s2 = d2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(formatter);
                 a4.setText("Book Return Date : "+s2);
                 a5=new JLabel();
                 s3=t4.getText();
                 a5.setText("Total Days : "+s3);
                 a6=new JLabel();
                 s4=t5.getText();
                 a6.setText("Overdue Days : "+s4);
                 a7=new JLabel();
                 a7.setText("Total Fine : "+String.format("%.2f", totalfine));
                f.getContentPane().setBackground(Color.yellow);
                a2.setFont(f6);
                a3.setFont(f6);
                a4.setFont(f6);
                a5.setFont(f6);
                a6.setFont(f6);
                a7.setFont(f6);
                f.add(a1);
                f.add(a2);
                f.add(a3);
                f.add(a4);
                f.add(a5);
                f.add(a6);
                f.add(a7);
                
                     // Save transaction to database (ensure non-negative overdue and fine)
                     long saveOverdue = Math.max(0, daysoverdue);
                     double saveFine = Math.max(0.0, totalfine);
                     dbManager.saveTransaction(s, s1, s2, totaldays, saveOverdue, saveFine);
                                // require recalculation for next bill
                                if (b2 != null) {
                                        b2.setEnabled(false);
                                        b2.setToolTipText("Calculate fine first");
                                }
             }
    if(e.getSource()==b4)  
    {
        dbManager.closeConnection();
        System.exit(0);
    }
        if(e.getSource()==b3)
    {
        t1.setText("");
    // reset date choosers to today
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

    

class librarybilling
{
    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}