package agritrack.gui;

import agritrack.dao.FarmDAO;
import agritrack.dao.YieldDAO;
import agritrack.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Record harvests and view the yield history
public class YieldsPanel extends JPanel {

    private final User currentUser;
    private final YieldDAO dao = new YieldDAO();
    private final FarmDAO farmDao = new FarmDAO();
    private final DefaultTableModel model =
            Ui.model("ID", "Farm", "Crop", "Quantity (kg)", "Harvest Date", "Recorded By");
    private final JTable table = new JTable(model);
    private final JComboBox<FarmDAO.Option> farm = Ui.combo();
    private final JTextField crop = Ui.field();
    private final JTextField quantity = Ui.field();
    private final JTextField date = Ui.field();

    public YieldsPanel(User currentUser) {
        this.currentUser = currentUser;
        date.setText(LocalDate.now().toString());

        setLayout(new BorderLayout(15, 0));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel form = Ui.card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(260, 0));
        form.add(Ui.heading("Record Yield"));
        form.add(Box.createVerticalStrut(12));
        form.add(Ui.muted("Farm"));
        form.add(farm);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Crop"));
        form.add(crop);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Quantity (kg)"));
        form.add(quantity);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Harvest date (YYYY-MM-DD)"));
        form.add(date);
        form.add(Box.createVerticalStrut(14));
        form.add(Ui.button("Record Yield", currentUser.canRecordYield(), this::addYield));
        form.add(Box.createVerticalGlue());

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(Ui.styledTable(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(Ui.button("Delete Yield", currentUser.canDeleteRecords(), this::deleteSelected));
        right.add(actions, BorderLayout.SOUTH);

        add(form, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            farm.removeAllItems();
            for (FarmDAO.Option option : farmDao.options()) {
                farm.addItem(option);
            }
            model.setRowCount(0);
            for (Object[] row : dao.findAll()) {
                model.addRow(row);
            }
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }

    private void addYield() {
        FarmDAO.Option selected = (FarmDAO.Option) farm.getSelectedItem();
        if (selected == null) {
            Ui.info(this, "Add a farm first on the Farms screen.");
            return;
        }
        double kg;
        LocalDate when;
        try {
            kg = Double.parseDouble(quantity.getText().trim());
            when = LocalDate.parse(date.getText().trim());
        } catch (NumberFormatException | DateTimeParseException ex) {
            Ui.info(this, "Enter a number for quantity and a date like 2026-11-13.");
            return;
        }
        if (kg <= 0) {
            Ui.info(this, "Quantity must be more than zero.");
            return;
        }
        try {
            dao.add(selected.getId(), crop.getText().trim(), kg, when,
                    currentUser.getUsername());
            crop.setText("");
            quantity.setText("");
            date.setText(LocalDate.now().toString());
            refresh();
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Select a yield record in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this yield record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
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