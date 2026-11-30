package grafika.ui.color;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/** Przekrój kostki RGB: kwadrat 256x256, na którym zmieniają się dwa pozostałe kanały. */
public class RgbSlicePanel extends JPanel {
    private static final String[] AXIS = {"R", "G", "B"};
    private static final int MARGIN = 36;

    private final BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
    private int axis = 2;
    private int value = 128;
    private int[] hover;   // {r, g, b} pod kursorem

    public RgbSlicePanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(360, 420));
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
                repaint();
            }
        };
        addMouseMotionListener(adapter);
        rebuild();
    }

    public void setSlice(int axis, int value) {
        this.axis = axis;
        this.value = value;
        rebuild();
        repaint();
    }

    private void rebuild() {
        int h = (axis + 1) % 3;
        int v = (axis + 2) % 3;
        for (int x = 0; x < 256; x++) {
            for (int y = 0; y < 256; y++) {
                int[] c = new int[3];
                c[axis] = value;
                c[h] = x;
                c[v] = 255 - y;
                image.setRGB(x, y, (c[0] << 16) | (c[1] << 8) | c[2]);
            }
        }
    }

    private int size() {
        return Math.max(64, Math.min(getWidth() - 2 * MARGIN, getHeight() - 2 * MARGIN - 20));
    }

    private void updateHover(int mx, int my) {
        int size = size();
        int x0 = (getWidth() - size) / 2;
        int y0 = MARGIN;
        if (mx < x0 || my < y0 || mx >= x0 + size || my >= y0 + size) {
            hover = null;
        } else {
            int u = (mx - x0) * 256 / size;
            int w = (my - y0) * 256 / size;
            int[] c = new int[3];
            c[axis] = value;
            c[(axis + 1) % 3] = u;
            c[(axis + 2) % 3] = 255 - w;
            hover = c;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = size();
        int x0 = (getWidth() - size) / 2;
        int y0 = MARGIN;
        g.drawImage(image, x0, y0, size, size, null);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x0, y0, size, size);

        g.setColor(Color.BLACK);
        g.drawString("Przekrój kostki: " + AXIS[axis] + " = " + value, x0, y0 - 14);
        g.drawString(AXIS[(axis + 1) % 3] + " →", x0 + size - 24, y0 + size + 16);
        g.drawString(AXIS[(axis + 2) % 3] + " ↑", x0 - 24, y0 + 12);
        if (hover != null) {
            g.drawString("R=" + hover[0] + "  G=" + hover[1] + "  B=" + hover[2], x0, y0 + size + 34);
        }
        g.dispose();
    }
}