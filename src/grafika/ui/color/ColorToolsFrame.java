package grafika.ui.color;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

public class ColorToolsFrame extends JFrame {

    public ColorToolsFrame() {
        super("Przestrzenie barw");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Konwersja RGB ↔ CMYK", new ColorPickerPanel());
        tabs.addTab("Kostka RGB", new RgbCubeView());
        add(tabs);

        setSize(900, 620);
        setLocationRelativeTo(null);
    }
}