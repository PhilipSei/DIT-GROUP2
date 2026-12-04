package agritrack.gui;

import agritrack.dao.FarmDAO;
import agritrack.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

// Add and manage farms
public class FarmsPanel extends JPanel {

    private final User currentUser;
    private final FarmDAO dao = new FarmDAO();
    private final DefaultTableModel model = Ui.model("ID", "Farm Name", "Location", "Crop", "Acres");
    private final JTable table = new JTable(model);
    private final JTextField name = Ui.field();
    private final JTextField location = Ui.field();
    private final JTextField crop = Ui.field();
    private final JTextField acres = Ui.field();

    public FarmsPanel(User currentUser) {
        this.currentUser = currentUser;

        setLayout(new BorderLayout(15, 0));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel form = Ui.card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(260, 0));
        form.add(Ui.heading("Add Farm"));
        form.add(Box.createVerticalStrut(12));
        form.add(Ui.muted("Farm name"));
        form.add(name);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Location"));
        form.add(location);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Main crop"));
        form.add(crop);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Acres"));
        form.add(acres);
        form.add(Box.createVerticalStrut(14));
        form.add(Ui.button("Add Farm", true, this::addFarm));
        form.add(Box.createVerticalGlue());

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(Ui.styledTable(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(Ui.button("Delete Farm", currentUser.canDeleteRecords(), this::deleteSelected));
        actions.add(Ui.muted("Deleting a farm also deletes its yield records."));
        right.add(actions, BorderLayout.SOUTH);

        add(form, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            model.setRowCount(0);
            for (Object[] row : dao.findAll()) {
                model.addRow(row);
            }
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }

    private void addFarm() {
        String n = name.getText().trim();
        String loc = location.getText().trim();
        String c = crop.getText().trim();
        String a = acres.getText().trim();
        if (n.isEmpty()) {
            Ui.info(this, "Enter a farm name.");
            return;
        }
        double size;
        try {
            size = a.isEmpty() ? 0 : Double.parseDouble(a);
        } catch (NumberFormatException ex) {
            Ui.info(this, "Acres must be a number, for example 5.5.");
            return;
        }
        try {
            dao.add(n, loc, c, size);
            name.setText("");
            location.setText("");
            crop.setText("");
            acres.setText("");
            refresh();
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Select a farm in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        String farmName = (String) model.getValueAt(row, 1);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete farm '" + farmName + "' and all its yield records?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(id);
            refresh();
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }
}