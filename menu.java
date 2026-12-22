import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;

public class menu extends JFrame {

    ArrayList<Point> stars = new ArrayList<>();

    public menu() {
        setTitle("NEON-DODGE");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        NeonPanel panel = new NeonPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(35, 50, 45, 50));

        NeonLabel title = new NeonLabel("NEON-DODGE");
        panel.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        JButton play = createButton("PLAY");
        JButton exit = createButton("EXIT");

        play.addActionListener(e -> {
            dispose();
            new SpaceDodge();
        });

        exit.addActionListener(e -> System.exit(0));

        panel.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                stars.clear();

                for (int i = 0; i < 100; i++) {
                    stars.add(new Point((int)(Math.random() * panel.getWidth()), (int)(Math.random() * panel.getHeight())));
                }

                panel.repaint();
            }
        });

        Timer t = new Timer(16, e -> {
            for (Point star : stars) {
                star.y += 1;

                if (star.y > panel.getHeight()) {
                    star.y = 0;
                    star.x = (int)(Math.random() * panel.getWidth());
                }
            }

            panel.repaint();
        });

        buttons.add(Box.createVerticalGlue());
        buttons.add(play);
        buttons.add(Box.createVerticalStrut(25));
        buttons.add(exit);
        buttons.add(Box.createVerticalGlue());

        panel.add(buttons, BorderLayout.CENTER);

        add(panel);
        setVisible(true);

        t.start();
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setForeground(new Color(225, 190, 255));
        button.setBackground(Color.BLACK);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(new Dimension(250, 65));
        button.setMaximumSize(new Dimension(250, 65));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(190, 70, 255), 2, true),
            new EmptyBorder(10, 30, 10, 30)
        ));

        return button;
    }

    class NeonPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(5, 2, 15));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(Color.WHITE);
            for (Point star : stars) {
                g2.fillOval(star.x, star.y, 3, 3);
            }

            for (int i = 8; i >= 1; i--) {
                g2.setColor(new Color(170, 40, 255, 15));
                g2.setStroke(new BasicStroke(i * 2));
                g2.drawRoundRect(
                    25, 25, getWidth() - 50, getHeight() - 50, 30, 30
                );
            }

            g2.setColor(new Color(205, 130, 255));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(
                28, 28, getWidth() - 56, getHeight() - 56, 30, 30
            );

            g2.dispose();
        }
    }

    class NeonLabel extends JLabel {
        NeonLabel(String text) {
            super(text);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Arial", Font.BOLD, 55));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            g2.setFont(getFont());

            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -3; dy <= 3; dy++) {
                    g2.setColor(new Color(180, 50, 255, 40));
                    g2.drawString(getText(), tx + dx, ty + dy);
                }
            }

            g2.setColor(new Color(235, 210, 255));
            g2.drawString(getText(), tx, ty);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        new menu();
    }
}