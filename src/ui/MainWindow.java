package ui;


import model.SolarSystem;
import ui.panels.*;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

public class MainWindow extends JFrame {

    public MainWindow() {
        super("Space Challenge");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 680));
        setPreferredSize(new Dimension(1150, 780));
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        SolarSystem sys = SolarSystem.getInstance();

        // Header
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setPaint(Theme.headerGradient(getWidth()));
                g2.fillRect(0, getHeight() - 2, getWidth(), 2);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 52));
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel titleLbl = new JLabel("Space Challenge");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.TEXT);
        header.add(titleLbl, BorderLayout.WEST);


        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT) {
            @Override public void updateUI() {
                super.updateUI();
                setUI(new DarkTabUI());
            }
        };
        tabs.setBackground(Theme.BG);
        tabs.setForeground(Theme.TEXT);
        tabs.setFont(Theme.FONT_BODY);

        tabs.addTab("Stage 1 - Escape Velocities", new Stage1Panel(sys));
        tabs.addTab("Stage 2 - Launch Parameters", new Stage2Panel(sys));
        tabs.addTab("Stage 3 - Journey Planner",   new Stage3Panel(sys));
        tabs.addTab("Stage 4 - Planet Positions",  new Stage4Panel(sys));
        tabs.addTab("Stage 5 - Transfer Window",   new Stage5Panel(sys));
        tabs.addTab("Stage 6 - Dynamic Window",    new Stage6Panel(sys));
        tabs.addTab("Stage 7 - Visualiser",        new Stage7Panel(sys));

        add(tabs, BorderLayout.CENTER);

        // Status bar
        JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        status.setBackground(Theme.SURFACE);
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        addChip(status, "G = 6.67×10^-11",           Theme.ACCENT);
        addChip(status, "4 engines × 10 m/s²",       Theme.ACCENT2);
        addChip(status, "9 planete (incl. Pluto)",    Theme.ACCENT3);
        addChip(status, "1 AU = 149,597,870.7 km",   Theme.MUTED);
        add(status, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void addChip(JPanel parent, String text, Color colour) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_MONO_SM);
        l.setForeground(colour);
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), 60), 1),
                BorderFactory.createEmptyBorder(1, 6, 1, 6)));
        parent.add(l);
    }

    // Dark tab UI
    private static class DarkTabUI extends BasicTabbedPaneUI {

        @Override protected void installDefaults() {
            super.installDefaults();
            contentBorderInsets  = new Insets(0, 0, 0, 0);
            tabInsets = new Insets(10, 14, 10, 14);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
        }

        @Override protected void paintTabBackground(Graphics g, int tabPlacement,
                                                    int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected) {
                g2.setColor(Theme.BG);
                g2.fillRoundRect(x + 2, y + 1, w - 4, h - 1, 8, 8);
                g2.setPaint(Theme.headerGradient(4));
                g2.fillRect(x + 2, y + 1, 3, h - 2);
            } else {
                g2.setColor(Theme.SURFACE);
                g2.fillRect(x, y, w, h);
            }
            g2.dispose();
        }

        @Override protected void paintTabBorder(Graphics g, int tabPlacement,
                                                int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            if (isSelected) {
                g.setColor(Theme.BORDER);
                g.drawLine(x + 2, y, x + w - 4, y);
                g.drawLine(x + 2, y + h - 1, x + w - 4, y + h - 1);
            }
        }

        @Override protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {}

        @Override protected void paintFocusIndicator(Graphics g, int tabPlacement,
                                                     Rectangle[] rects, int tabIndex, Rectangle iconRect,
                                                     Rectangle textRect, boolean isSelected) {}

        @Override protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
            return 38;
        }

        @Override protected int calculateMaxTabWidth(int tabPlacement) {
            return 210;
        }
    }
}
