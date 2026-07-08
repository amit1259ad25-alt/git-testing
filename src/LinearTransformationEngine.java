import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LinearTransformationEngine extends JPanel implements ActionListener {
    // Window Settings
    private static final int WIDTH = 800;
    private static final int HEIGHT = 800;
    private static final int GRID_SIZE = 40; // Pixels per grid unit

    // Animation Properties
    private Timer timer;
    private double t = 0.0; // Interpolation factor (0.0 to 1.0)
    private boolean transforming = false;

    // Transformation Matrix Target: [ [a, b], [c, d] ]
    // This represents a Shear Matrix where i-hat stays at (1,0) and j-hat moves to (1,1)
    private final double a = 1.0, b = 1.0;
    private final double c = 0.0, d = 1.0;

    // A sample input vector v = [2, 3]^T to track visually
    private final double vectorX = 2.0;
    private final double vectorY = 3.0;

    public LinearTransformationEngine() {
        // 60 FPS Animation Timer
        timer = new Timer(16, this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Move origin (0,0) to the center of the window
        g2d.translate(WIDTH / 2, HEIGHT / 2);
        // Flip Y-axis so positive numbers go up, matching standard Cartesian math
        g2d.scale(1, -1);

        // 1. Calculate the current interpolated transformation matrix elements
        // Lerp formula: current = start + t * (end - start)
        double currentA = 1.0 + t * (a - 1.0);
        double currentB = 0.0 + t * (b - 0.0);
        double currentC = 0.0 + t * (c - 0.0);
        double currentD = 1.0 + t * (d - 1.0);

        // 2. Draw the Transforming Grid Lines
        drawLinearGrid(g2d, currentA, currentB, currentC, currentD);

        // 3. Draw Basis Vectors (i-hat and j-hat)
        drawVector(g2d, currentA, currentC, Color.GREEN, 3); // i-hat column
        drawVector(g2d, currentB, currentD, Color.RED, 3);   // j-hat column

        // 4. Draw the Transformed Target Vector (v = x*i-hat + y*j-hat)
        double transformedVx = vectorX * currentA + vectorY * currentB;
        double transformedVy = vectorX * currentC + vectorY * currentD;
        drawVector(g2d, transformedVx, transformedVy, Color.YELLOW, 4);
    }

    private void drawLinearGrid(Graphics2D g2d, double a, double b, double c, double d) {
        g2d.setColor(new Color(50, 50, 255, 62));
        g2d.setStroke(new BasicStroke(2));

        int range = 15; // Number of grid lines to draw in each direction
        for (int i = -range; i <= range; i++) {
            // Vertical grid lines (constant x, varying y from -range to range)
            Point p1 = toScreen(i * a + (-range) * b, i * c + (-range) * d);
            Point p2 = toScreen(i * a + range * b, i * c + range * d);
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);

            // Horizontal grid lines (varying x from -range to range, constant y)
            Point p3 = toScreen((-range) * a + i * b, (-range) * c + i * d);
            Point p4 = toScreen(range * a + i * b, range * c + i * d);
            g2d.drawLine(p3.x, p3.y, p4.x, p4.y);
        }
    }

    private void drawVector(Graphics2D g2d, double x, double y, Color color, int thickness) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(thickness));
        Point screenPos = toScreen(x, y);
        g2d.drawLine(0, 0, screenPos.x, screenPos.y);

        // Render a small circle at the tip for visual tracking
        g2d.fillOval(screenPos.x - 4, screenPos.y - 4, 8, 8);
    }

    // Convert vector coordinates to raw screen pixel offsets
    private Point toScreen(double x, double y) {
        return new Point((int) (x * GRID_SIZE), (int) (y * GRID_SIZE));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (transforming) {
            t += 0.01; // Controls animation speed
            if (t >= 1.0) {
                t = 1.0;
                transforming = false;
                timer.stop();
            }
            repaint();
        }
    }

    public void startTransformation() {
        t = 0.0;
        transforming = true;
        timer.start();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("3Blue1Brown Linear Transformation Simulator");
        LinearTransformationEngine engine = new LinearTransformationEngine();
        engine.setBackground(new Color(20, 20, 25)); // Dark 3B1B theme background

        JButton startButton = new JButton("Transform Space");
        startButton.addActionListener(e -> engine.startTransformation());

        frame.setLayout(new BorderLayout());
        frame.add(engine, BorderLayout.CENTER);
        frame.add(startButton, BorderLayout.SOUTH);

        frame.setSize(WIDTH, HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
