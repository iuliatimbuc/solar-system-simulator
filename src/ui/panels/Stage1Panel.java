package ui.panels;



import logic.Physics;
import model.Planet;
import model.SolarSystem;
import ui.Components;
import ui.Theme;
import util.Fmt;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class Stage1Panel extends JPanel {

    private final SolarSystem sys;

    public Stage1Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, Theme.PAD));
        setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        JPanel desc = Components.card();
        desc.setLayout(new BoxLayout(desc, BoxLayout.Y_AXIS));
        desc.add(Components.header("Stage 1 - Planetary Escape Velocities"));
        desc.add(Box.createVerticalStrut(8));
        desc.add(Components.muted("v = sqrt(2*G*M/r)     G = 6.67 x 10^(-11) m^3kg^(-1)s^(-2)"));
        add(desc, BorderLayout.NORTH);

        List<Planet> planets = sys.getPlanets();
        double earthEsc = Physics.escapeVelocity(sys.findByName("Earth"));

        String[] cols = {"Planet", "Diameter (km)", "Mass (kg)", "Escape Vel. (m/s)", "Escape Vel. (km/s)", "vs Earth"};
        Object[][] data = new Object[planets.size()][cols.length];

        for (int i = 0; i < planets.size(); i++) {
            Planet p = planets.get(i);
            double v = Physics.escapeVelocity(p);
            data[i][0] = p.getName();
            data[i][1] = Fmt.f0(p.getDiameterKm());
            data[i][2] = String.format("%.3e", p.getMassKg());
            data[i][3] = Fmt.f0(v);
            data[i][4] = Fmt.f2(v / 1_000.0);
            data[i][5] = Fmt.f2(v / earthEsc * 100) + " %";
        }

        JTable table = Components.resultTable(cols, data);
        table.getColumnModel().getColumn(3).setCellRenderer(colourRenderer(Theme.ACCENT));
        table.getColumnModel().getColumn(4).setCellRenderer(colourRenderer(Theme.ACCENT2));
        table.getColumnModel().getColumn(0).setCellRenderer(planetRenderer(planets));

        add(Components.scroll(table), BorderLayout.CENTER);

        JLabel note = Components.muted(
                "Earth: v = sqrt(2 * 6.67*10^(-11) * 6*10^24 / 6,400,000) ≈ 11,183 m/s ≈ 11.2 km/s");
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
                if (row < planets.size()) l.setIcon(dot(planets.get(row).getColor()));
                l.setBackground(sel ? Theme.accentAlpha(50) : Theme.SURFACE2);
                l.setForeground(Theme.TEXT);
                l.setFont(Theme.FONT_MONO_SM);
                return l;
            }
        };
    }

    static Icon dot(Color c) {
        return new Icon() {
            public int getIconWidth()  { return 10; }
            public int getIconHeight() { return 10; }
            public void paintIcon(Component comp, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fillOval(x, y + 1, 9, 9);
                g2.dispose();
            }
        };
    }
}
