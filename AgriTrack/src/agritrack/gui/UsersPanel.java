package agritrack.gui;

import agritrack.dao.UserDAO;
import agritrack.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

// Admin screen: add, activate/deactivate and delete user accounts
public class UsersPanel extends JPanel {

    // Label shown on screen -> code stored in the database
    private static final Map<String, String> ROLES = new LinkedHashMap<>();
    static {
        ROLES.put("Farm Manager", "FARM_MANAGER");
        ROLES.put("Field Officer", "FIELD_OFFICER");
        ROLES.put("Logistics Officer", "LOGISTICS");
        ROLES.put("Viewer", "VIEWER");
        ROLES.put("Admin", "ADMIN");
    }

    private final User currentUser;
    private final UserDAO dao = new UserDAO();
    private final DefaultTableModel model = Ui.model("ID", "Username", "Full Name", "Role", "Active");
    private final JTable table = new JTable(model);
    private final JTextField username = Ui.field();
    private final JTextField fullName = Ui.field();
    private final JPasswordField password = Ui.passwordField();
    private final JComboBox<String> role = Ui.combo();

    public UsersPanel(User currentUser) {
        this.currentUser = currentUser;
        for (String label : ROLES.keySet()) {
            role.addItem(label);
        }

        setLayout(new BorderLayout(15, 0));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel form = Ui.card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(260, 0));
        form.add(Ui.heading("Add User"));
        form.add(Box.createVerticalStrut(12));
        form.add(Ui.muted("Username"));
        form.add(username);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Full name"));
        form.add(fullName);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Password"));
        form.add(password);
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.muted("Role"));
        form.add(role);
        form.add(Box.createVerticalStrut(14));
        form.add(Ui.button("Add User", true, this::addUser));
        form.add(Box.createVerticalGlue());

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(Ui.styledTable(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(Ui.button("Activate / Deactivate", true, this::toggleSelected));
        actions.add(Ui.button("Delete User", true, this::deleteSelected));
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

    private void addUser() {
        String u = username.getText().trim();
        String f = fullName.getText().trim();
        String p = new String(password.getPassword());
        if (u.isEmpty() || f.isEmpty() || p.isEmpty()) {
            Ui.info(this, "Fill in username, full name and password first.");
            return;
        }
        try {
            dao.add(u, p, f, ROLES.get((String) role.getSelectedItem()));
            username.setText("");
            fullName.setText("");
            password.setText("");
            refresh();
            Ui.info(this, "User added.");
        } catch (SQLException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("duplicate")) {
                Ui.info(this, "That username is already taken. Choose another.");
            } else {
                Ui.error(this, ex);
            }
        }
    }

    private void toggleSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Select a user in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        boolean isActive = "Yes".equals(model.getValueAt(row, 4));
        if (id == currentUser.getId()) {
            Ui.info(this, "You cannot deactivate your own account.");
            return;
        }
        try {
            dao.setActive(id, !isActive);
            refresh();
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Select a user in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        if (id == currentUser.getId()) {
            Ui.info(this, "You cannot delete your own account.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete user '" + name + "'? This cannot be undone.",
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