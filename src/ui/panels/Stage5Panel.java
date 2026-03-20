package ui.panels;

import logic.*;
import model.*;
import ui.*;
import util.Fmt;

import javax.swing.*;
import java.util.List;

public class Stage5Panel extends JPanel {

    private final SolarSystem sys;
    private JComboBox<String> fromCombo, toCombo;
    private JTextArea resultArea;

    public Stage5Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new java.awt.BorderLayout(0, Theme.PAD));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        JPanel top = Components.card();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Components.header("Stage 5 - Optimal Transfer Window (Frozen)"));
        top.add(Box.createVerticalStrut(6));
        top.add(Components.muted("Start: t₀ + 100 ani. Condiții: apropierea minima + cale libera. Max: 10 ani."));
        top.add(Box.createVerticalStrut(4));
        top.add(Components.muted("Sistemul solar îngheața odată ce fereastra e găsită."));
        top.add(Box.createVerticalStrut(12));

        String[] names = sys.getPlanets().stream().map(Planet::getName).toArray(String[]::new);
        fromCombo = Components.combo(names);
        fromCombo.setSelectedIndex(3);
        toCombo = Components.combo(names);
        toCombo.setSelectedIndex(2);

        JPanel ctrl = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        ctrl.setOpaque(false);
        ctrl.add(Components.muted("From:")); ctrl.add(fromCombo);
        ctrl.add(Components.muted("To:"));   ctrl.add(toCombo);
        JButton go = Components.button("Find Window");
        go.addActionListener(e -> search());
        ctrl.add(go);
        top.add(ctrl);
        add(top, java.awt.BorderLayout.NORTH);

        resultArea = Components.resultArea();
        resultArea.setText("Selecteaza planetele și apasa Find Window.");
        add(Components.scroll(resultArea), java.awt.BorderLayout.CENTER);
    }

    private void search() {
        int fi = fromCombo.getSelectedIndex();
        int ti = toCombo.getSelectedIndex();
        if (fi == ti) { resultArea.setText("Alege planete diferite."); return; }
        Planet from = sys.getPlanet(fi);
        Planet to   = sys.getPlanet(ti);
        resultArea.setForeground(Theme.MUTED);
        resultArea.setText("Se cauta (pâna la 10 ani, rezoluție 1 zi)");

        new SwingWorker<TransferWindow, Void>() {
            @Override protected TransferWindow doInBackground() {
                return WindowTransfer.findFrozen(from, to, sys.getRocket(), sys.getPlanets());
            }
            @Override protected void done() {
                try {
                    TransferWindow w = get();
                    resultArea.setForeground(Theme.TEXT);
                    resultArea.setText(w == null ? noWindowMsg() : formatWindow(w, from, to, sys.getPlanets()));
                } catch (Exception ex) {
                    resultArea.setText("Eroare: " + ex.getMessage());
                }
            }
        }.execute();
    }

    static String formatWindow(TransferWindow w, Planet from, Planet to, List<Planet> all) {
        String ln = "─".repeat(56);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("FEREASTRA: %s -> %s%n%s%n", from.getName(), to.getName(), ln));
        sb.append(String.format("  Deschidere: t₀ + 100 ani + %.2f ani  (%s zile)%n",
                w.waitDays / 365.25, Fmt.f0(w.waitDays)));
        sb.append(String.format("  Separare  : %s (%s AU)%n",
                Fmt.km(w.separationAU * Physics.AU_M), Fmt.f4(w.separationAU)));
        sb.append(ln).append("\n");
        if (w.journey != null)
            sb.append(Stage3Panel.formatJourney(w.journey, from, to, w.separationAU));
        sb.append(ln).append("\n");
        sb.append("  POZIȚII PLANETE la fereastra de transfer:\n");
        for (int i = 0; i < all.size(); i++)
            sb.append(String.format("    %-10s  %s%n", all.get(i).getName(), Fmt.deg(w.planetAngles[i])));
        return sb.toString();
    }

    static String noWindowMsg() {
        return "Nicio fereastră potrivită găsita în 10 ani.\n" +
                "Calea e blocată permanent sau planetele nu se apropie suficient.";
    }
}
