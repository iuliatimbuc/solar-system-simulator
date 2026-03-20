package ui.panels;


import logic.*;
import model.*;
import ui.Components;
import ui.Theme;

import javax.swing.*;

public class Stage6Panel extends JPanel {

    private final SolarSystem sys;
    private JComboBox<String> fromCombo, toCombo;
    private JTextArea resultArea;

    public Stage6Panel(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setLayout(new java.awt.BorderLayout(0, Theme.PAD));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        build();
    }

    private void build() {
        JPanel top = Components.card();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Components.header("Stage 6 - Dynamic Transfer Window (Moving Solar System)"));
        top.add(Box.createVerticalStrut(6));
        top.add(Components.muted("Ca Stage 5, dar planetele CONTINUA să se miște în timpul zborului."));
        top.add(Box.createVerticalStrut(4));
        top.add(Components.muted("60 snapshot-uri verificate per zi candidat. Pas de căutare: 5 zile."));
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
        JButton go = Components.button(" Find Dynamic Window");
        go.addActionListener(e -> search());
        ctrl.add(go);
        top.add(ctrl);
        add(top, java.awt.BorderLayout.NORTH);

        resultArea = Components.resultArea();
        resultArea.setText("Selectează planetele si apasă Find Dynamic Window.");
        add(Components.scroll(resultArea), java.awt.BorderLayout.CENTER);
    }

    private void search() {
        int fi = fromCombo.getSelectedIndex();
        int ti = toCombo.getSelectedIndex();
        if (fi == ti) { resultArea.setText("Alege planete diferite."); return; }
        Planet from = sys.getPlanet(fi);
        Planet to   = sys.getPlanet(ti);
        resultArea.setForeground(Theme.MUTED);
        resultArea.setText("Se cauta cu verificare dinamica te rugăm așteaptă.");

        new SwingWorker<TransferWindow, Void>() {
            @Override protected TransferWindow doInBackground() {
                return WindowTransfer.findDynamic(from, to, sys.getRocket(), sys.getPlanets());
            }
            @Override protected void done() {
                try {
                    TransferWindow w = get();
                    resultArea.setForeground(Theme.TEXT);
                    if (w == null) {
                        resultArea.setText(Stage5Panel.noWindowMsg());
                    } else {
                        String text = "FEREASTRA DINAMICA - cale verificată pe toată durata zborului.\n\n";
                        text += Stage5Panel.formatWindow(w, from, to, sys.getPlanets());
                        resultArea.setText(text);
                    }
                } catch (Exception ex) {
                    resultArea.setText("Eroare: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
