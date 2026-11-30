package grafika.ui.color;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;
import java.util.function.DoubleConsumer;

/** Jeden kanał koloru: etykieta + suwak + pole tekstowe, zsynchronizowane ze sobą. */
final class ChannelControl {
    private static final Color ERROR_BG = new Color(255, 200, 200);

    private final String name;
    private final int max;
    private final int decimals;
    private final DoubleConsumer onUserChange;
    private final JSlider slider;
    private final JTextField field = new JTextField(5);
    private final Color normalBg = field.getBackground();
    private double value;
    private boolean silent;

    ChannelControl(String name, int max, int decimals, DoubleConsumer onUserChange) {
        this.name = name;
        this.max = max;
        this.decimals = decimals;
        this.onUserChange = onUserChange;
        this.slider = new JSlider(0, max, 0);

        slider.addChangeListener(e -> {
            if (silent) {
                return;
            }
            value = slider.getValue();
            quietly(() -> {
                field.setText(format(value));
                field.setBackground(normalBg);
            });
            this.onUserChange.accept(value);
        });

        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                textEdited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                textEdited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                textEdited();
            }
        });

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                quietly(() -> {
                    field.setText(format(value));
                    field.setBackground(normalBg);
                });
            }
        });
    }

    private void textEdited() {
        if (silent) {
            return;
        }
        double v;
        try {
            v = Double.parseDouble(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            field.setBackground(ERROR_BG);
            return;
        }
        if (Double.isNaN(v) || v < 0 || v > max) {
            field.setBackground(ERROR_BG);
            return;
        }
        if (decimals == 0) {
            v = Math.round(v);
        }
        value = v;
        field.setBackground(normalBg);
        quietly(() -> slider.setValue((int) Math.round(value)));
        onUserChange.accept(v);
    }

    /** Ustawia wartość programowo (bez wywoływania onUserChange). */
    void setValue(double v) {
        value = Math.max(0, Math.min(max, v));
        quietly(() -> {
            slider.setValue((int) Math.round(value));
            field.setText(format(value));
            field.setBackground(normalBg);
        });
    }

    private String format(double v) {
        return decimals == 0
                ? Long.toString(Math.round(v))
                : String.format(Locale.US, "%." + decimals + "f", v);
    }

    private void quietly(Runnable r) {
        silent = true;
        try {
            r.run();
        } finally {
            silent = false;
        }
    }

    void addTo(JPanel panel, int row) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.insets = new Insets(4, 4, 4, 4);

        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(name), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(slider, g);

        g.gridx = 2;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        panel.add(field, g);
    }
}