package ui.panels;


import logic.Physics;
import model.Planet;
import model.Rocket;
import ui.Components;
import ui.Theme;
import model.SolarSystem;
import util.Fmt;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class Stage2Panel extends JPanel {

    private final SolarSystem sys;

    public Stage2Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, Theme.PAD));
        setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        Rocket r = sys.getRocket();

        JPanel desc = Components.card();
        desc.setLayout(new BoxLayout(desc, BoxLayout.Y_AXIS));
        desc.add(Components.header("Stage 2 - Rocket Launch Parameters"));
        desc.add(Box.createVerticalStrut(6));
        desc.add(Components.muted(String.format(
                "Rocket: %d engines × %.0f m/s^2  =  %.0f m/s^2 total",
                r.getEngineCount(), r.getAccelPerEngine(), r.getTotalAcceleration())));
        desc.add(Box.createVerticalStrut(4));
        desc.add(Components.muted("t = v_esc / a       d = 1/2 a t^2"));
        add(desc, BorderLayout.NORTH);

        List<Planet> planets = sys.getPlanets();
        double accel = r.getTotalAcceleration();

        String[] cols = {"Planet", "Escape Velocity", "Time to Esc. Vel.", "Distance Travelled", "Alt. from Centre"};
        Object[][] data = new Object[planets.size()][cols.length];

        for (int i = 0; i < planets.size(); i++) {
            Planet p = planets.get(i);
            double v = Physics.escapeVelocity(p);
            double t = Physics.timeToVelocity(v, accel);
            double d = Physics.distanceDuringBurn(accel, t);
            data[i][0] = p.getName();
            data[i][1] = Fmt.kmPerSec(v);
            data[i][2] = Fmt.duration(t);
            data[i][3] = Fmt.km(d);
            data[i][4] = Fmt.km(p.getRadiusM() + d);
        }

        JTable table = Components.resultTable(cols, data);
        table.getColumnModel().getColumn(2).setCellRenderer(colourRenderer(Theme.ACCENT));
        table.getColumnModel().getColumn(3).setCellRenderer(colourRenderer(Theme.ACCENT2));
        table.getColumnModel().getColumn(4).setCellRenderer(colourRenderer(Theme.MUTED));
        table.getColumnModel().getColumn(0).setCellRenderer(planetRenderer(planets));

        add(Components.scroll(table), BorderLayout.CENTER);

        JLabel note = Components.muted(
                "Earth: t = 11,183 / 40 ≈ 279 s   ->   d = 1/2 * 40 * 27962 ≈ 1,556,820 m ≈ 1,560 km");
        note.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        add(note, BorderLayout.SOUTH);
    }

    private static DefaultTableCellRenderer colourRenderer(Color c) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                                                                     boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                l.setForeground(c);
                l.setBackground(sel ? Theme.accentAlpha(50) : Theme.SURFACE2);
                l.setFont(Theme.FONT_MONO_SM);
                return l;
            }
        };
    }

    private static DefaultTableCellRenderer planetRenderer(List<Planet> planets) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                                                                     boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (row < planets.size()) l.setIcon(Stage1Panel.dot(planets.get(row).getColor()));
                l.setBackground(sel ? Theme.accentAlpha(50) : Theme.SURFACE2);
                l.setForeground(Theme.TEXT);
                l.setFont(Theme.FONT_MONO_SM);
                return l;
            }
        };
    }
}
