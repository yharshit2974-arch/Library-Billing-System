import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIUtils {
    public static JButton makeButton(String text, Color bgColor, Font font, int width, int height) {
        JButton button = new JButton(text);
        if (font != null) button.setFont(font); else button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(bgColor != null ? bgColor : UIConstants.PRIMARY);
        button.setForeground(Color.WHITE);
        button.setBorder(new RoundedBorder(8, bgColor != null ? bgColor : UIConstants.PRIMARY));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (width > 0 && height > 0) button.setPreferredSize(new Dimension(width, height));

        // Hover effect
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

    public static JTextField makeTextField(int columns, Font font, int radius) {
        JTextField field = new JTextField(columns);
        if (font != null) field.setFont(font); else field.setFont(UIConstants.DEFAULT_FONT);
        field.setBorder(new RoundedBorder(radius > 0 ? radius : 8, new Color(200,200,200)));
        field.setBackground(Color.WHITE);
        return field;
    }

    public static JPasswordField makePasswordField(int columns, Font font, int radius) {
        JPasswordField field = new JPasswordField(columns);
        if (font != null) field.setFont(font); else field.setFont(UIConstants.DEFAULT_FONT);
        field.setBorder(new RoundedBorder(radius > 0 ? radius : 8, new Color(200,200,200)));
        field.setBackground(Color.WHITE);
        return field;
    }

    public static JLabel makeHintLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        if (font != null) label.setFont(font); else label.setFont(UIConstants.DEFAULT_FONT);
        if (color != null) label.setForeground(color); else label.setForeground(UIConstants.MUTED);
        return label;
    }
}
