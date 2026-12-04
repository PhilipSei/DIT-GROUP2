package agritrack.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// A background panel with softly rising, semi-transparent bubbles
public class BubblePanel extends JPanel {

    private static final int BUBBLE_COUNT = 25;
    private static final Color[] PALETTE = {
            new Color(76, 175, 80),    // green (crops)
            new Color(139, 195, 74),   // light green
            new Color(33, 150, 243),   // blue (water)
    };

    private final List<Bubble> bubbles = new ArrayList<>();
    private final Random random = new Random();

    public BubblePanel() {
        setPreferredSize(new Dimension(420, 300));

        // Moves the bubbles about 33 times per second
        Timer timer = new Timer(30, e -> {
            moveBubbles();
            repaint();
        });
        timer.start();
    }

    private void moveBubbles() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) {
            return;
        }
        if (bubbles.isEmpty()) {
            createBubbles(w, h);
        }
        for (Bubble b : bubbles) {
            b.update();
            if (b.y + b.radius < 0) {
                b.reset(w, h);
            }
        }
    }

    private void createBubbles(int w, int h) {
        for (int i = 0; i < BUBBLE_COUNT; i++) {
            Bubble b = new Bubble();
            b.reset(w, h);
            b.y = random.nextDouble() * h; // spread them out at start
            bubbles.add(b);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Soft sky-to-water background
        g2.setPaint(new GradientPaint(0, 0, new Color(230, 245, 235),
                0, getHeight(), new Color(190, 225, 240)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        for (Bubble b : bubbles) {
            g2.setColor(b.color);
            g2.fill(new Ellipse2D.Double(b.x - b.radius, b.y - b.radius,
                    b.radius * 2, b.radius * 2));

            // Small highlight to make each bubble look glossy
            g2.setColor(new Color(255, 255, 255, 140));
            g2.fill(new Ellipse2D.Double(b.x - b.radius * 0.5, b.y - b.radius * 0.6,
                    b.radius * 0.4, b.radius * 0.4));
        }
        g2.dispose();
    }

    // One bubble: position, size, speed and colour
    private class Bubble {
        double x, y, radius, speed, phase;
        Color color;

        void reset(int w, int h) {
            radius = 15 + random.nextDouble() * 45;
            speed = 0.5 + random.nextDouble() * 1.5;
            x = random.nextDouble() * w;
            y = h + radius;
            phase = random.nextDouble() * Math.PI * 2;
            Color base = PALETTE[random.nextInt(PALETTE.length)];
            int alpha = 50 + random.nextInt(60);
            color = new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
        }

        void update() {
            y -= speed;
            phase += 0.02;
            x += Math.sin(phase) * 0.5; // gentle side-to-side drift
        }
    }
}