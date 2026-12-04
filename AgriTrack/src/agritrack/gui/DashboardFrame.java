package agritrack.gui;

import agritrack.dao.FarmDAO;
import agritrack.dao.UserDAO;
import agritrack.dao.YieldDAO;
import agritrack.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardFrame extends JFrame {

    private static final String HOME = "home";
    private static final String USERS = "users";
    private static final String FARMS = "farms";
    private static final String YIELDS = "yields";
    private static final String REPORTS = "reports";

    private final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final UsersPanel usersPanel;
    private final FarmsPanel farmsPanel;
    private final YieldsPanel yieldsPanel;
    private final ReportsPanel reportsPanel;

    private final JLabel statUsers = bigNumber();
    private final JLabel statFarms = bigNumber();
    private final JLabel statYields = bigNumber();
    private final JLabel statKg = bigNumber();

    public DashboardFrame(User user) {
        this.user = user;
        usersPanel = new UsersPanel(user);
        farmsPanel = new FarmsPanel(user);
        yieldsPanel = new YieldsPanel(user);
        reportsPanel = new ReportsPanel();

        setTitle("AgriSmart - " + user.getDashboardTitle());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_DARK);

        content.setBackground(Theme.BG_DARK);
        content.add(buildHome(), HOME);
        content.add(usersPanel, USERS);
        content.add(farmsPanel, FARMS);
        content.add(yieldsPanel, YIELDS);
        content.add(reportsPanel, REPORTS);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildTopBar(), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 600));
        setLocationRelativeTo(null);
        showScreen(HOME);
    }

    // Left menu. A button is greyed out if this role cannot use that screen.
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.CARD);
        side.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        side.setPreferredSize(new Dimension(210, 0));

        JLabel logo = new JLabel("<html><span style='color:#FFFFFF'>Agri</span>"
                + "<span style='color:#2ECC40'>Smart</span></html>");
        logo.setFont(new Font("SansSerif", Font.BOLD, 24));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);
        side.add(Box.createVerticalStrut(30));

        addNav(side, "Dashboard", HOME, true);
        addNav(side, "Users", USERS, user.canManageUsers());
        addNav(side, "Farms", FARMS, user.canRecordYield());
        addNav(side, "Yields", YIELDS, user.canRecordYield());
        addNav(side, "Reports", REPORTS, true);

        side.add(Box.createVerticalGlue());
        side.add(navItem("Logout", true, this::logout));
        return side;
    }

    private void addNav(JPanel side, String text, String screen, boolean enabled) {
        JButton button = navItem(text, enabled, () -> showScreen(screen));
        navButtons.put(screen, button);
        side.add(button);
        side.add(Box.createVerticalStrut(6));
    }

    private JButton navItem(String text, boolean enabled, Runnable action) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setFont(Theme.BODY);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setBackground(Theme.CARD);
        button.setForeground(enabled ? Theme.TEXT : Theme.TEXT_MUTED);
        button.setEnabled(enabled);
        button.getAccessibleContext().setAccessibleName(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_DARK);
        bar.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel welcome = new JLabel("Welcome, " + user.getFullName() + "!");
        welcome.setFont(Theme.HEADING);
        welcome.setForeground(Theme.TEXT);
        bar.add(welcome, BorderLayout.WEST);

        JLabel badge = new JLabel("  " + user.getDashboardTitle() + "  ");
        badge.setOpaque(true);
        badge.setBackground(Theme.GREEN);
        badge.setForeground(Color.WHITE);
        badge.setFont(Theme.BODY);
        bar.add(badge, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildHome() {
        JPanel home = new JPanel(new BorderLayout(0, 15));
        home.setBackground(Theme.BG_DARK);
        home.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        home.add(buildBanner(), BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(2, 2, 15, 15));
        stats.setOpaque(false);
        stats.add(statCard("Total Users", statUsers));
        stats.add(statCard("Farms", statFarms));
        stats.add(statCard("Yield Records", statYields));
        stats.add(statCard("Total Harvest", statKg));

        JPanel actions = Ui.card();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setPreferredSize(new Dimension(240, 0));
        actions.add(Ui.heading("Quick Actions"));
        actions.add(Box.createVerticalStrut(12));
        actions.add(Ui.button("Manage Users", user.canManageUsers(), () -> showScreen(USERS)));
        actions.add(Box.createVerticalStrut(8));
        actions.add(Ui.button("Manage Farms", user.canRecordYield(), () -> showScreen(FARMS)));
        actions.add(Box.createVerticalStrut(8));
        actions.add(Ui.button("Record Yield", user.canRecordYield(), () -> showScreen(YIELDS)));
        actions.add(Box.createVerticalStrut(8));
        actions.add(Ui.button("View Reports", true, () -> showScreen(REPORTS)));
        actions.add(Box.createVerticalGlue());

        JPanel middle = new JPanel(new BorderLayout(15, 0));
        middle.setOpaque(false);
        middle.add(stats, BorderLayout.CENTER);
        middle.add(actions, BorderLayout.EAST);
        home.add(middle, BorderLayout.CENTER);
        return home;
    }

    private JPanel buildBanner() {
        JPanel banner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(46, 150, 60),
                        getWidth(), 0, new Color(20, 60, 35)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        banner.setPreferredSize(new Dimension(0, 110));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel title = new JLabel(user.getDashboardTitle());
        title.setFont(Theme.TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        String text = user.canManageUsers()
                ? "Full control. Complete management."
                : "Manage your farms efficiently.";
        JLabel subtitle = new JLabel(text);
        subtitle.setFont(Theme.BODY);
        subtitle.setForeground(new Color(220, 240, 225));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        banner.add(title);
        banner.add(Box.createVerticalStrut(6));
        banner.add(subtitle);
        return banner;
    }

    private JPanel statCard(String label, JLabel value) {
        JPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(Ui.muted(label));
        card.add(Box.createVerticalStrut(8));
        card.add(value);
        return card;
    }

    private static JLabel bigNumber() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("SansSerif", Font.BOLD, 26));
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void showScreen(String screen) {
        if (screen.equals(HOME)) {
            refreshHome();
        } else if (screen.equals(USERS)) {
            usersPanel.refresh();
        } else if (screen.equals(FARMS)) {
            farmsPanel.refresh();
        } else if (screen.equals(YIELDS)) {
            yieldsPanel.refresh();
        } else if (screen.equals(REPORTS)) {
            reportsPanel.refresh();
        }
        cards.show(content, screen);

        // Highlight the active menu item, as in the mockup
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean active = entry.getKey().equals(screen);
            button.setBackground(active ? Theme.GREEN : Theme.CARD);
            if (button.isEnabled()) {
                button.setForeground(active ? Color.WHITE : Theme.TEXT);
            }
        }
    }

    private void refreshHome() {
        try {
            statUsers.setText(user.canManageUsers()
                    ? String.valueOf(new UserDAO().findAll().size()) : "-");
            statFarms.setText(String.valueOf(new FarmDAO().findAll().size()));
            YieldDAO yields = new YieldDAO();
            statYields.setText(String.valueOf(yields.findAll().size()));
            statKg.setText(String.format("%.0f kg", yields.totalKg()));
        } catch (SQLException ex) {
            Ui.error(this, ex);
        }
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}