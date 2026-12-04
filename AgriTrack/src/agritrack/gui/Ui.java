package agritrack.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

// Shared helpers so every screen uses the same dark styling
public final class Ui {

    private Ui() {
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        return panel;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.HEADING);
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.BODY);
        label.setForeground(Theme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JTextField field() {
        JTextField field = new JTextField();
        Theme.styleField(field);
        fitWidth(field);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        Theme.styleField(field);
        fitWidth(field);
        return field;
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> box = new JComboBox<>();
        box.setBackground(Theme.INPUT);
        box.setForeground(Theme.TEXT);
        box.setFont(Theme.BODY);
        fitWidth(box);
        return box;
    }

    private static void fitWidth(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    // A disabled button turns grey so the user can see it is not available
    public static JButton button(String text, boolean enabled, Runnable action) {
        JButton button = new JButton(text);
        Theme.styleButton(button);
        button.setOpaque(true);
        button.setEnabled(enabled);
        if (!enabled) {
            button.setBackground(Theme.INPUT);
            button.setForeground(Theme.TEXT_MUTED);
        }
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.getAccessibleContext().setAccessibleName(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JScrollPane styledTable(JTable table) {
        table.setBackground(Theme.INPUT);
        table.setForeground(Theme.TEXT);
        table.setGridColor(new Color(50, 70, 90));
        table.setRowHeight(26);
        table.setFont(Theme.BODY);
        table.setSelectionBackground(Theme.GREEN);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.CARD);
        header.setForeground(Theme.TEXT);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.INPUT);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(50, 70, 90)));
        return scroll;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message);
    }

    public static void error(Component parent, Exception ex) {
        JOptionPane.showMessageDialog(parent,
                "Something went wrong:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}