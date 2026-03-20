package ui.panels;

import logic.Physics;
import model.*;
import ui.*;
import util.Fmt;


import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class Stage4Panel extends JPanel {

    private final SolarSystem sys;
    private JTextField dayField;
    private DefaultTableModel tableModel;

    public Stage4Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, Theme.PAD));
        setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        JPanel top = Components.card();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Components.header("Stage 4 - Solar System Position Simulator"));
        top.add(Box.createVerticalStrut(6));
        top.add(Components.muted(
                "Toate planetele pornesc aliniate la t₀ = 0. Unghi = (zi / perioadă) * 360°"));
        top.add(Box.createVerticalStrut(12));

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrl.setOpaque(false);
        ctrl.add(Components.muted("Zile de la t₀:"));
        dayField = Components.textField(10);
        dayField.setText("200");
        ctrl.add(dayField);
        JButton go = Components.button("Simuleaza");
        go.addActionListener(e -> compute());
        ctrl.add(go);
        top.add(ctrl);
        add(top, BorderLayout.NORTH);

        String[] cols = {"Planeta", "Perioada (zile)", "Unghi (grade)", "Orbite complete"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setBackground(Theme.SURFACE2);
        table.setForeground(Theme.TEXT);
        table.setFont(Theme.FONT_MONO_SM);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(2).setCellRenderer(colourRenderer(Theme.ACCENT));
        table.getColumnModel().getColumn(3).setCellRenderer(colourRenderer(Theme.MUTED));
        table.getColumnModel().getColumn(0).setCellRenderer(planetRenderer());

        JTableHeader th = table.getTableHeader();
        th.setBackground(Theme.SURFACE);
        th.setForeground(Theme.MUTED);
        th.setFont(Theme.FONT_LABEL);

        add(Components.scroll(table), BorderLayout.CENTER);

        JLabel note = Components.muted(
                "Verificare: Earth la ziua 200  →  (200 / 365) × 360 = 197.26°   ✓");
        note.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        add(note, BorderLayout.SOUTH);

        compute();
    }

    private void compute() {
        double days;
        try {
            days = Double.parseDouble(dayField.getText().trim());
            if (days < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Introdu un numar valid de zile (pozitiv).", "Input invalid",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        tableModel.setRowCount(0);
        for (Planet p : sys.getPlanets()) {
            double angle  = Physics.planetAngleDeg(p, days);
            long   orbits = (long)(days / p.getPeriodDays());
            tableModel.addRow(new Object[]{
                    p.getName(), Fmt.f2(p.getPeriodDays()), Fmt.deg(angle), orbits});
        }
    }

    private DefaultTableCellRenderer colourRenderer(Color c) {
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

    private DefaultTableCellRenderer planetRenderer() {
        List<Planet> planets = sys.getPlanets();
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
