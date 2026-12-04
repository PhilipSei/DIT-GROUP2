package agritrack.gui;

import agritrack.model.User;
import agritrack.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = new JButton("Log In");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("AgriSmart Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        add(buildBrandPanel());
        add(buildLoginPanel());

        Theme.styleField(usernameField);
        Theme.styleField(passwordField);
        Theme.styleButton(loginButton);

        // Accessibility
        usernameField.getAccessibleContext().setAccessibleName("Username or email");
        passwordField.getAccessibleContext().setAccessibleName("Password");
        loginButton.getAccessibleContext().setAccessibleName("Log in button");
        loginButton.setMnemonic('L');
        usernameField.setToolTipText("Enter your username");
        passwordField.setToolTipText("Enter your password");

        // Event handling
        loginButton.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());

        setSize(900, 540);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
    }

    // Left side: green-to-dark brand panel
    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(24, 110, 48),
                        0, getHeight(), Theme.BG_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JLabel title = new JLabel("<html><span style='color:#FFFFFF'>Agri</span>"
                + "<span style='color:#2ECC40'>Smart</span></html>");
        title.setFont(new Font("SansSerif", Font.BOLD, 44));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Smart Farming. Better Tomorrow.");
        tagline.setFont(Theme.BODY);
        tagline.setForeground(Theme.TEXT_MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(tagline);

        brand.add(content);
        return brand;
    }

    // Right side: the login card
    private JPanel buildLoginPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BG_DARK);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));
        card.setPreferredSize(new Dimension(340, 400));

        JLabel heading = new JLabel("Welcome Back!");
        heading.setFont(Theme.TITLE);
        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your AgriSmart account");
        subtitle.setFont(Theme.BODY);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        addFullWidth(card, usernameField);
        card.add(Box.createVerticalStrut(14));
        addFullWidth(card, passwordField);
        card.add(Box.createVerticalStrut(24));
        addFullWidth(card, loginButton);

        wrapper.add(card);
        return wrapper;
    }

    private void addFullWidth(JPanel panel, JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        panel.add(component);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Wrong username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            } else {
                DashboardFrame dashboard = new DashboardFrame(user);
                dashboard.setVisible(true);
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to the database.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}