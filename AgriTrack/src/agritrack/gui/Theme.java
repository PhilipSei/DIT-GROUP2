package agritrack.gui;

import javax.swing.*;
import java.awt.*;

// Shared colours, fonts and styling for every screen
public final class Theme {

    public static final Color BG_DARK = new Color(10, 18, 28);
    public static final Color CARD = new Color(22, 34, 48);
    public static final Color INPUT = new Color(30, 44, 60);
    public static final Color GREEN = new Color(46, 170, 60);
    public static final Color TEXT = new Color(235, 240, 245);
    public static final Color TEXT_MUTED = new Color(140, 155, 170);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 18);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON = new Font("SansSerif", Font.BOLD, 15);

    private Theme() {
    }

    public static void styleField(JTextField field) {
        field.setBackground(INPUT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 70, 90)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    public static void styleButton(JButton button) {
        button.setBackground(GREEN);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}