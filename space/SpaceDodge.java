import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class SpaceDodge extends JFrame {

    ArrayList<Point> stars = new ArrayList<>();
    ArrayList<Point> hexagons = new ArrayList<>();

    int hexSpeed = 3;
    int spawn = 0;
    int spawnRate = 60;
    int difficulty = 0;

    boolean gameOver = false;

    double x, y = 50;
    int speed = 4;
    boolean w, s, a, d, b;

    boolean fullscreen = false;
    Rectangle previousBounds;
    int previousState;

    public SpaceDodge() {
        setTitle("NEON-DODGE");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        JPanel p = new JPanel() {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(10, 10, 40), 0, getHeight(), new Color(0, 0, 5)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g.setColor(Color.WHITE);
                for (Point star : stars) {
                    g.fillOval(star.x, star.y, 3, 3);
                }

                g.setColor(Color.RED);
                for (Point hexagon : hexagons) {
                    g.fillPolygon(createHexagon(hexagon.x, hexagon.y));
                }

                g.setColor(new Color(60, 0, 120));
                g.fillRect((int)x, (int)y, 50, 75);

                g.setFont(new Font("Arial", Font.PLAIN, 18));
                g.setColor(new Color(200, 100, 255));
                g.drawString("WASD = move", 50, 50);
                g.drawString("B = BOOST", 50, 75);
                g.drawString("R = RESTART", 50, 100);

                if (gameOver) {
                    g.setColor(Color.RED);
                    g.setFont(new Font("Arial", Font.BOLD, 48));

                    String text = "GAME OVER";
                    FontMetrics fm = g.getFontMetrics();

                    g.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, getHeight() / 2);

                    g.setFont(new Font("Arial", Font.BOLD, 22));
                    g.setColor(Color.WHITE);
                    String restart = "PRESS R TO RESTART";
                    fm = g.getFontMetrics();

                    g.drawString(restart, (getWidth() - fm.stringWidth(restart)) / 2, getHeight() / 2 + 45);
                }
            }
        };

        p.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                stars.clear();

                for (int i = 0; i < 100; i++) {
                    stars.add(new Point((int)(Math.random() * p.getWidth()), (int)(Math.random() * p.getHeight())));
                }

                x = (p.getWidth() - 50) / 2.0;
                y = (p.getHeight() - 50) / 2.0 + 250;

                p.repaint();
            }
        });

        p.setFocusable(true);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "fullscreen");

        getRootPane().getActionMap().put("fullscreen", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                toggleFullscreen();
            }
        });

        p.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();

                if (k == KeyEvent.VK_W) w = true;
                if (k == KeyEvent.VK_S) s = true;
                if (k == KeyEvent.VK_A) a = true;
                if (k == KeyEvent.VK_D) d = true;
                if (k == KeyEvent.VK_B) b = true;

                if (k == KeyEvent.VK_R) {
                    hexagons.clear();

                    hexSpeed = 3;
                    spawn = 0;
                    spawnRate = 60;
                    difficulty = 0;

                    x = (p.getWidth() - 50) / 2.0;
                    y = (p.getHeight() - 75) / 2.0 + 250;

                    gameOver = false;
                }
            }

            public void keyReleased(KeyEvent e) {
                int k = e.getKeyCode();

                if (k == KeyEvent.VK_W) w = false;
                if (k == KeyEvent.VK_S) s = false;
                if (k == KeyEvent.VK_A) a = false;
                if (k == KeyEvent.VK_D) d = false;
                if (k == KeyEvent.VK_B) b = false;
            }
        });

        new Timer(16, e -> {

            if (!gameOver) {
                double moveX = 0;
                double moveY = 0;

                int currentSpeed = b ? speed * 2 : speed;

                if (w) moveY -= currentSpeed;
                if (s) moveY += currentSpeed;
                if (a) moveX -= currentSpeed;
                if (d) moveX += currentSpeed;

                if (moveX != 0 && moveY != 0) {
                    moveX *= 0.7071;
                    moveY *= 0.7071;
                }

                x += moveX;
                y += moveY;

                x = Math.max(0, Math.min(x, p.getWidth() - 50));
                y = Math.max(0, Math.min(y, p.getHeight() - 75));

                spawn++;

                if (spawn >= spawnRate) {
                    hexagons.add(new Point((int)(Math.random() * (p.getWidth() - 40)), -40));
                    spawn = 0;
                }

                difficulty++;

                if (difficulty >= 300) {
                    hexSpeed++;

                    if (spawnRate > 15) {
                        spawnRate = Math.max(15, spawnRate - 5);
                    }

                    difficulty = 0;
                }

                for (Point hexagon : hexagons) {
                    hexagon.y += hexSpeed;
                }

                hexagons.removeIf(hexagon -> hexagon.y > p.getHeight());

                Rectangle player = new Rectangle((int)x, (int)y, 50, 75);

                for (Point hexagon : hexagons) {
                    if (createHexagon(hexagon.x, hexagon.y).intersects(player)) {
                        gameOver = true;
                        break;
                    }
                }
            }

            for (Point star : stars) {
                star.y += 1;

                if (star.y > p.getHeight()) {
                    star.y = 0;
                    star.x = (int)(Math.random() * p.getWidth());
                }
            }

            p.repaint();
        }).start();

        add(p);
        setVisible(true);
        p.requestFocusInWindow();
    }

    private Polygon createHexagon(int x, int y) {
        return new Polygon(
            new int[] {x + 10, x + 30, x + 40, x + 30, x + 10, x},
            new int[] {y, y, y + 20, y + 40, y + 40, y + 20},
            6
        );
    }

    public void toggleFullscreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

        if (!fullscreen) {
            previousBounds = getBounds();
            previousState = getExtendedState();

            dispose();
            setUndecorated(true);
            setVisible(true);
            device.setFullScreenWindow(this);

            fullscreen = true;
        } else {
            device.setFullScreenWindow(null);

            dispose();
            setUndecorated(false);
            setBounds(previousBounds);
            setExtendedState(previousState);
            setVisible(true);

            fullscreen = false;
        }
    }

    public static void main(String[] args) {
        new SpaceDodge();
    }
}