package grafika.ui.color;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Kostka RGB 3D + przekrój (obok) + sterowanie położeniem przekroju. */
public class RgbCubeView extends JPanel {
    private final RgbCubePanel cube = new RgbCubePanel();
    private final RgbSlicePanel slice = new RgbSlicePanel();
    private final JComboBox<String> axisBox = new JComboBox<>(new String[]{"R", "G", "B"});
    private final JSlider cutSlider = new JSlider(0, 255, 128);
    private final JLabel valueLabel = new JLabel();

    public RgbCubeView() {
        setLayout(new BorderLayout());

        JPanel views = new JPanel(new GridLayout(1, 2, 6, 0));
        views.add(cube);
        views.add(slice);
        add(views, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controls.setBorder(BorderFactory.createTitledBorder("Przekrój"));
        controls.add(new JLabel("Oś cięcia:"));
        controls.add(axisBox);
        controls.add(cutSlider);
        controls.add(valueLabel);
        JButton reset = new JButton("Resetuj widok");
        reset.addActionListener(e -> cube.resetView());
        controls.add(reset);
        add(controls, BorderLayout.SOUTH);

        axisBox.setSelectedIndex(2);
        axisBox.addActionListener(e -> update());
        cutSlider.addChangeListener(e -> update());
        update();
    }

    private void update() {
        int axis = axisBox.getSelectedIndex();
        int value = cutSlider.getValue();
        valueLabel.setText(axisBox.getSelectedItem() + " = " + value);
        cube.setCut(axis, value / 255.0);
        slice.setSlice(axis, value);
    }
}