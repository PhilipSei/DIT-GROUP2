package agritrack.gui;

import agritrack.dao.YieldDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

// Harvest summary, visible to every role
public class ReportsPanel extends JPanel {

    private final YieldDAO dao = new YieldDAO();
    private final DefaultTableModel model = Ui.model("Farm", "Number of Yields", "Total Harvest (kg)");
    private final JTable table = new JTable(model);

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        add(Ui.heading("Harvest Summary by Farm"), BorderLayout.NORTH);
        add(Ui.styledTable(table), BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            model.setRowCount(0);
            for (Object[] row : dao.totalsPerFarm()) {
                model.addRow(row);
            }
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }
}