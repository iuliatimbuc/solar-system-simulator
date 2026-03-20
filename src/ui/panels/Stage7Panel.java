package ui.panels;

import model.*;
import ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Stage7Panel extends JPanel {

    private final SolarSystem sys;
    private SolarSystemCanvas canvas;
    private JSlider daySlider;
    private JTextField dayField;
    private JLabel dayLabel;
    private Timer animTimer;
    private double animSpeed = 10;

    public Stage7Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        JPanel ctrl = Components.card();
        ctrl.setLayout(new BoxLayout(ctrl, BoxLayout.Y_AXIS));
        ctrl.add(Components.header("Stage 7 - Solar System Visualiser"));
        ctrl.add(Box.createVerticalStrut(4));
        ctrl.add(Components.muted("Hover pe planetă pentru date. Folosește slider-ul sau animația pentru a avansa în timp."));
        ctrl.add(Box.createVerticalStrut(10));

        // Day row
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row1.setOpaque(false);
        dayLabel = new JLabel("Ziua: 0");
        dayLabel.setFont(Theme.FONT_MONO);
        dayLabel.setForeground(Theme.ACCENT);
        dayLabel.setPreferredSize(new Dimension(200, 24));
        row1.add(dayLabel);
        dayField = Components.textField(8);
        dayField.setText("0");
        row1.add(dayField);
        JButton setBtn = Components.button("Set");
        setBtn.setPreferredSize(new Dimension(80, 28));
        setBtn.addActionListener(e -> applyDayField());
        row1.add(setBtn);
        ctrl.add(row1);
        ctrl.add(Box.createVerticalStrut(8));

        // Slider
        daySlider = new JSlider(0, (int)(1000 * 365.25), 0);
        daySlider.setBackground(Theme.SURFACE);
        daySlider.setOpaque(false);
        daySlider.addChangeListener(e -> {
            double d = daySlider.getValue();
            canvas.setDay(d);
            updateLabel(d);
        });
        ctrl.add(daySlider);
        ctrl.add(Box.createVerticalStrut(8));

        // Animation controls
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        row2.add(Components.muted("Viteză:"));
        JComboBox<String> speedCombo = Components.combo(new String[]{
                "1 zi/frame", "10 zile/frame", "100 zile/frame", "1000 zile/frame"});
        speedCombo.setSelectedIndex(1);
        speedCombo.addActionListener(e -> animSpeed = switch (speedCombo.getSelectedIndex()) {
            case 0 -> 1; case 1 -> 10; case 2 -> 100; default -> 1000;
        });
        row2.add(speedCombo);

        JButton playBtn  = Components.button("Play");
        JButton pauseBtn = Components.button("Pauză");
        JButton resetBtn = Components.button("Reset");
        pauseBtn.setEnabled(false);

        playBtn.addActionListener(e -> {
            startAnim(); playBtn.setEnabled(false); pauseBtn.setEnabled(true);
        });
        pauseBtn.addActionListener(e -> {
            stopAnim(); playBtn.setEnabled(true); pauseBtn.setEnabled(false);
        });
        resetBtn.addActionListener(e -> {
            stopAnim(); canvas.setDay(0); daySlider.setValue(0);
            updateLabel(0); dayField.setText("0");
            playBtn.setEnabled(true); pauseBtn.setEnabled(false);
        });

        row2.add(playBtn); row2.add(pauseBtn); row2.add(resetBtn);
        ctrl.add(row2);
        add(ctrl, BorderLayout.NORTH);

        canvas = new SolarSystemCanvas(sys);
        add(canvas, BorderLayout.CENTER);
    }

    private void applyDayField() {
        try {
            double d = Double.parseDouble(dayField.getText().trim());
            if (d < 0) throw new NumberFormatException();
            canvas.setDay(d);
            daySlider.setValue((int) Math.min(d, daySlider.getMaximum()));
            updateLabel(d);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Număr invalid.", "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateLabel(double d) {
        dayLabel.setText(String.format("Ziua: %,.0f  (%.1f ani)", d, d / 365.25));
        dayField.setText(String.format("%.0f", d));
    }

    private void startAnim() {
        if (animTimer != null && animTimer.isRunning()) return;
        animTimer = new Timer(30, e -> {
            double d = canvas.getDay() + animSpeed;
            canvas.setDay(d);
            daySlider.setValue((int) Math.min(d, daySlider.getMaximum()));
            updateLabel(d);
        });
        animTimer.start();
    }

    private void stopAnim() {
        if (animTimer != null) animTimer.stop();
    }
}
