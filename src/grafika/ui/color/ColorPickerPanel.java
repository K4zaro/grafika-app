package grafika.ui.color;

import grafika.color.ColorConverter;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Locale;

/** Wybór koloru w RGB lub CMYK z podglądem i konwersją w czasie rzeczywistym. */
public class ColorPickerPanel extends JPanel {
    private static final String[] RGB_NAMES = {"R (czerwony)", "G (zielony)", "B (niebieski)"};
    private static final String[] CMYK_NAMES = {"C (cyjan) %", "M (magenta) %", "Y (żółty) %", "K (czarny) %"};

    private final ChannelControl[] rgbControls = new ChannelControl[3];
    private final ChannelControl[] cmykControls = new ChannelControl[4];
    private final double[] rgb = {30, 144, 255};   // 0..255
    private final double[] cmyk = new double[4];   // 0..100
    private final JPanel swatch = new JPanel();
    private final JLabel info = new JLabel();

    public ColorPickerPanel() {
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            rgbControls[i] = new ChannelControl(RGB_NAMES[i], 255, 0, v -> onRgbChanged(idx, v));
        }
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            cmykControls[i] = new ChannelControl(CMYK_NAMES[i], 100, 1, v -> onCmykChanged(idx, v));
        }

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel groups = new JPanel(new GridLayout(1, 2, 12, 0));
        groups.add(buildGroup("RGB", rgbControls));
        groups.add(buildGroup("CMYK", cmykControls));
        add(groups, BorderLayout.NORTH);

        swatch.setPreferredSize(new Dimension(200, 120));
        swatch.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createTitledBorder("Wybrany kolor"));
        bottom.add(swatch, BorderLayout.CENTER);
        bottom.add(info, BorderLayout.SOUTH);
        add(bottom, BorderLayout.CENTER);

        pushRgbToControls();
        convertRgbToCmyk();
        refresh();
    }

    private JPanel buildGroup(String title, ChannelControl[] controls) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        for (int i = 0; i < controls.length; i++) {
            controls[i].addTo(panel, i);
        }
        return panel;
    }

    private void onRgbChanged(int index, double value) {
        for (int i = 0; i < 3; i++) {
            rgb[i] = Math.round(rgb[i]);       // spójność z tym, co widać w polach
        }
        rgb[index] = value;
        convertRgbToCmyk();
        refresh();
    }

    private void onCmykChanged(int index, double value) {
        cmyk[index] = value;
        double[] c = ColorConverter.cmykToRgb(cmyk[0] / 100, cmyk[1] / 100, cmyk[2] / 100, cmyk[3] / 100);
        for (int i = 0; i < 3; i++) {
            rgb[i] = c[i] * 255;
        }
        pushRgbToControls();
        refresh();
    }

    private void convertRgbToCmyk() {
        double[] c = ColorConverter.rgbToCmyk(rgb[0] / 255, rgb[1] / 255, rgb[2] / 255);
        for (int i = 0; i < 4; i++) {
            cmyk[i] = c[i] * 100;
            cmykControls[i].setValue(cmyk[i]);
        }
    }

    private void pushRgbToControls() {
        for (int i = 0; i < 3; i++) {
            rgbControls[i].setValue(rgb[i]);
        }
    }

    private void refresh() {
        int r = (int) Math.round(rgb[0]);
        int g = (int) Math.round(rgb[1]);
        int b = (int) Math.round(rgb[2]);
        swatch.setBackground(new Color(r, g, b));
        info.setText(String.format(Locale.US,
                "<html>RGB: (%d, %d, %d) &nbsp;&nbsp; HEX: #%02X%02X%02X<br>"
                        + "CMYK: (%.1f%%, %.1f%%, %.1f%%, %.1f%%)</html>",
                r, g, b, r, g, b, cmyk[0], cmyk[1], cmyk[2], cmyk[3]));
    }
}