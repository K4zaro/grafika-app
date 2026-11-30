package grafika.ui.color;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

/**
 * Kostka RGB w 3D (własna projekcja perspektywiczna). Kolor punktu (x,y,z) z [0,1]^3 to (R,G,B) = (x,y,z)*255.
 * Kostka może być "przecięta": zostaje część, w której współrzędna wybranej osi <= cut.
 */
public class RgbCubePanel extends JPanel {
    private static final int CELLS = 24;
    private static final double CAMERA = 3.2;
    private static final String[] AXIS = {"R", "G", "B"};

    private double yaw = Math.toRadians(-35);
    private double pitch = Math.toRadians(25);
    private int axis = 2;
    private double cut = 1.0;
    private int lastX;
    private int lastY;

    private double cx;
    private double cy;
    private double scale;

    public RgbCubePanel() {
        setBackground(new Color(110, 110, 120));
        setPreferredSize(new java.awt.Dimension(420, 420));
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                yaw += (e.getX() - lastX) * 0.01;
                pitch += (e.getY() - lastY) * 0.01;
                lastX = e.getX();
                lastY = e.getY();
                repaint();
            }
        };
        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    public void setCut(int axis, double cut) {
        this.axis = axis;
        this.cut = Math.max(0, Math.min(1, cut));
        repaint();
    }

    public void resetView() {
        yaw = Math.toRadians(-35);
        pitch = Math.toRadians(25);
        repaint();
    }

    private double[] rotate(double x, double y, double z) {
        double cosY = Math.cos(yaw);
        double sinY = Math.sin(yaw);
        double x1 = x * cosY + z * sinY;
        double z1 = -x * sinY + z * cosY;
        double cosP = Math.cos(pitch);
        double sinP = Math.sin(pitch);
        return new double[]{x1, y * cosP - z1 * sinP, y * sinP + z1 * cosP};
    }

    private double[] viewSpace(double[] p) {
        return rotate(p[0] - 0.5, p[1] - 0.5, p[2] - 0.5);
    }

    private Point2D.Double project(double[] p) {
        double[] v = viewSpace(p);
        double k = CAMERA / (CAMERA - v[2]);
        return new Point2D.Double(cx + scale * v[0] * k, cy - scale * v[1] * k);
    }

    private static Color colorAt(double[] p) {
        return new Color(to255(p[0]), to255(p[1]), to255(p[2]));
    }

    private static int to255(double v) {
        return (int) Math.max(0, Math.min(255, Math.round(v * 255)));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        cx = getWidth() / 2.0;
        cy = getHeight() / 2.0;
        scale = Math.min(getWidth(), getHeight()) * 0.3;

        double[] max = {1, 1, 1};
        max[axis] = cut;
        for (int a = 0; a < 3; a++) {
            for (int side = 0; side < 2; side++) {
                drawFace(g, a, side, max);
            }
        }
        drawAxisLabels(g);

        g.setColor(Color.WHITE);
        g.setFont(getFont().deriveFont(11f));
        g.drawString("Przeciągnij myszą, aby obracać kostką", 8, getHeight() - 8);
        g.dispose();
    }

    private void drawFace(Graphics2D g, int a, int side, double[] max) {
        int b = (a + 1) % 3;
        int c = (a + 2) % 3;
        double fixed = side == 0 ? 0 : max[a];

        double[] normal = new double[3];
        normal[a] = side == 0 ? -1 : 1;
        double[] center = new double[3];
        center[a] = fixed;
        center[b] = max[b] / 2;
        center[c] = max[c] / 2;

        // odrzucanie ścian tylnych (bryła wypukła -> nie trzeba sortować)
        double[] cv = viewSpace(center);
        double[] nv = rotate(normal[0], normal[1], normal[2]);
        double dot = nv[0] * (-cv[0]) + nv[1] * (-cv[1]) + nv[2] * (CAMERA - cv[2]);
        if (dot <= 0) {
            return;
        }

        for (int i = 0; i < CELLS; i++) {
            for (int j = 0; j < CELLS; j++) {
                double b0 = max[b] * i / CELLS;
                double b1 = max[b] * (i + 1) / CELLS;
                double c0 = max[c] * j / CELLS;
                double c1 = max[c] * (j + 1) / CELLS;
                double[] mid = new double[3];
                mid[a] = fixed;
                mid[b] = (b0 + b1) / 2;
                mid[c] = (c0 + c1) / 2;
                Path2D.Double cell = quad(a, fixed, b0, b1, c0, c1);
                g.setColor(colorAt(mid));          // wzór: kolor = (x, y, z) * 255
                g.setStroke(new BasicStroke(1f));
                g.fill(cell);
                g.draw(cell);
            }
        }

        Path2D.Double outline = quad(a, fixed, 0, max[b], 0, max[c]);
        boolean cutFace = a == axis && side == 1 && cut < 1.0;
        g.setStroke(new BasicStroke(cutFace ? 2.5f : 1f));
        g.setColor(cutFace ? Color.WHITE : new Color(0, 0, 0, 110));
        g.draw(outline);
    }

    private Path2D.Double quad(int a, double fixed, double b0, double b1, double c0, double c1) {
        int b = (a + 1) % 3;
        int c = (a + 2) % 3;
        double[][] corners = {{b0, c0}, {b1, c0}, {b1, c1}, {b0, c1}};
        Path2D.Double path = new Path2D.Double();
        for (int k = 0; k < 4; k++) {
            double[] p = new double[3];
            p[a] = fixed;
            p[b] = corners[k][0];
            p[c] = corners[k][1];
            Point2D.Double pt = project(p);
            if (k == 0) {
                path.moveTo(pt.x, pt.y);
            } else {
                path.lineTo(pt.x, pt.y);
            }
        }
        path.closePath();
        return path;
    }

    private void drawAxisLabels(Graphics2D g) {
        g.setFont(getFont().deriveFont(Font.BOLD, 14f));
        g.setColor(Color.WHITE);
        for (int i = 0; i < 3; i++) {
            double[] p = new double[3];
            p[i] = 1;
            Point2D.Double pt = project(p);
            g.drawString(AXIS[i], (float) pt.x + 6, (float) pt.y - 6);
        }
        Point2D.Double origin = project(new double[]{0, 0, 0});
        g.drawString("0", (float) origin.x + 6, (float) origin.y - 6);
    }
}