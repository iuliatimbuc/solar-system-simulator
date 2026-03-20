package ui.panels;

import model.Planet;
import model.SolarSystem;
import ui.Components;
import ui.Theme;
import logic.Physics;
import model.JourneyResult;
import util.Fmt;

import javax.swing.*;
import java.awt.*;

public class Stage3Panel extends JPanel {

    private final SolarSystem sys;
    private JComboBox<String> fromCombo, toCombo;
    private JTextArea resultArea;

    public Stage3Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0, Theme.PAD));
        setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        JPanel top = Components.card();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Components.header("Stage 3 - Interplanetary Journey Planner"));
        top.add(Box.createVerticalStrut(6));
        top.add(Components.muted(
                "Closest approach: planete aliniate cu Soarele. Viteză max = max(esc_from, esc_to)."));
        top.add(Box.createVerticalStrut(12));

        String[] names = sys.getPlanets().stream().map(Planet::getName).toArray(String[]::new);
        fromCombo = Components.combo(names);
        fromCombo.setSelectedIndex(3);
        toCombo = Components.combo(names);
        toCombo.setSelectedIndex(2);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrl.setOpaque(false);
        ctrl.add(Components.muted("From:"));
        ctrl.add(fromCombo);
        ctrl.add(Components.muted("To:"));
        ctrl.add(toCombo);
        JButton go = Components.button("Plan Journey");
        go.addActionListener(e -> compute());
        ctrl.add(go);
        top.add(ctrl);
        add(top, BorderLayout.NORTH);

        resultArea = Components.resultArea();
        resultArea.setText("Selectează originea și destinatia, apoi apasa Plan Journey.");
        add(Components.scroll(resultArea), BorderLayout.CENTER);
    }

    private void compute() {
        int fi = fromCombo.getSelectedIndex();
        int ti = toCombo.getSelectedIndex();
        if (fi == ti) {
            resultArea.setForeground(Theme.ACCENT2);
            resultArea.setText("Originea și destinația trebuie să fie planete diferite.");
            return;
        }
        Planet from = sys.getPlanet(fi);
        Planet to   = sys.getPlanet(ti);
        double sepAU = Physics.closestApproachAU(from, to);
        JourneyResult r = Physics.computeJourney(from, to, sys.getRocket(), sepAU);
        if (r == null) {
            resultArea.setForeground(Theme.WARNING);
            resultArea.setText("Planetele sunt prea aproape.");
            return;
        }
        resultArea.setForeground(Theme.TEXT);
        resultArea.setText(formatJourney(r, from, to, sepAU));
    }

    public static String formatJourney(JourneyResult r, Planet from, Planet to, double sepAU) {
        String ln = "─".repeat(56);
        return String.format(
                "JOURNEY:  %s  ->  %s%n%s%n" +
                        "  Distanță centru-centru   : %s  (%s AU)%n" +
                        "  Viteză croazieră         : %s%n%s%n" +
                        "     Ardere (%s)%n" +
                        "     Timp                  : %s%n" +
                        "     Distanță de suprafață : %s%n%s%n" +
                        "     Croazieră%n" +
                        "     Durată                : %s%n" +
                        "     Distanță              : %s%n%s%n" +
                        "     Decelerare (%s)%n" +
                        "     Începe la             : %s deasupra suprafeței%n" +
                        "     Durată                : %s%n%s%n" +
                        "     TOTAL                 : %s%n" +
                        "     În secunde            : %s s%n",
                from.getName(), to.getName(), ln,
                Fmt.km(r.distanceCenterToCenter), Fmt.f4(sepAU),
                Fmt.kmPerSec(r.cruiseVelocityMs), ln,
                from.getName(), Fmt.duration(r.burnTimeSec), Fmt.km(r.burnDistanceM), ln,
                Fmt.duration(r.cruiseTimeSec), Fmt.km(r.cruiseDistanceM), ln,
                to.getName(), Fmt.km(r.burnDistanceM), Fmt.duration(r.burnTimeSec), ln,
                Fmt.duration(r.totalTimeSec), Fmt.f0(r.totalTimeSec));
    }
}
