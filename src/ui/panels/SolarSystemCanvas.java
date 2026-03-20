package ui.panels;

import logic.Physics;
import model.*;
import ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.Random;

public class SolarSystemCanvas extends JPanel implements MouseMotionListener, MouseListener {

    private final SolarSystem sys;
    private double currentDay = 0;
    private Planet hoveredPlanet = null;
    private final long[][] stars;

    public SolarSystemCanvas(SolarSystem sys) {
        this.sys = sys;
        setBackground(Theme.BG);
        setPreferredSize(new Dimension(700, 480));
        addMouseMotionListener(this);
        addMouseListener(this);

        Random rng = new Random(42);
        stars = new long[120][3];
        for (long[] s : stars) {
            s[0] = rng.nextInt(10000);
            s[1] = rng.nextInt(10000);
            s[2] = rng.nextInt(3) + 1;
        }
    }

    public void setDay(double day) { this.currentDay = day; repaint(); }
    public double getDay()         { return currentDay; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
        List<Planet> planets = sys.getPlanets();
        double maxLog = logOrbit(planets.get(planets.size() - 1).getOrbitAU());
        double scale  = Math.min(w, h) * 0.46 / maxLog;

        drawBackground(g2, w, h);  // fundal gradient radial
        drawStars(g2, w, h);       // puncte albe random
        drawOrbits(g2, cx, cy, planets, scale);  // cercuri punctate
        drawSun(g2, cx, cy);       // gradient galben in centru
        drawPlanets(g2, cx, cy, planets, scale); // cercuri colorate
        drawHUD(g2, w, h);         // text ziua + hover info
    }

    private void drawBackground(Graphics2D g2, int w, int h) {
        g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w / 2f, h / 2f), Math.max(w, h) * 0.7f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x0C, 0x1A, 0x30), Theme.BG}));
        g2.fillRect(0, 0, w, h);
    }

    private void drawStars(Graphics2D g2, int w, int h) {
        for (long[] s : stars) {
            g2.setColor(new Color(1f, 1f, 1f, 0.3f + (s[2] - 1) * 0.2f));
            int sx = (int)(s[0] * w / 10000), sy = (int)(s[1] * h / 10000);
            g2.fillOval(sx, sy, (int) s[2], (int) s[2]);
        }
    }

    private void drawOrbits(Graphics2D g2, int cx, int cy, List<Planet> planets, double scale) {
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{4f, 6f}, 0f));
        g2.setColor(new Color(30, 45, 80, 100));
        for (Planet p : planets) {
            double r = logOrbit(p.getOrbitAU()) * scale;
            g2.drawOval((int)(cx - r), (int)(cy - r), (int)(r * 2), (int)(r * 2));
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawSun(Graphics2D g2, int cx, int cy) {
        float sr = 10;
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), sr * 3,
                new float[]{0f, 0.4f, 1f},
                new Color[]{Color.WHITE, new Color(0xFF, 0xCC, 0), new Color(0xFF, 0x88, 0, 0)}));
        g2.fillOval((int)(cx - sr * 3), (int)(cy - sr * 3), (int)(sr * 6), (int)(sr * 6));
        g2.setColor(new Color(0xFF, 0xEE, 0x88));
        g2.fillOval((int)(cx - sr), (int)(cy - sr), (int)(sr * 2), (int)(sr * 2));
    }

    private void drawPlanets(Graphics2D g2, int cx, int cy, List<Planet> planets, double scale) {
        for (Planet p : planets) {
            double angle = Math.toRadians(Physics.planetAngleDeg(p, currentDay));
            double r = logOrbit(p.getOrbitAU()) * scale;
            int px = (int)(cx + r * Math.cos(angle));
            int py = (int)(cy + r * Math.sin(angle));
            int pr = (int) Math.max(3, Math.min(10, p.getDiameterKm() / 15000.0));
            boolean hov = (p == hoveredPlanet);

            if (hov) {
                g2.setColor(new Color(p.getColor().getRed(), p.getColor().getGreen(),
                        p.getColor().getBlue(), 60));
                g2.fillOval(px - pr * 3, py - pr * 3, pr * 6, pr * 6);
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(px - pr - 3, py - pr - 3, (pr + 3) * 2, (pr + 3) * 2);
                g2.setStroke(new BasicStroke(1f));
            }
            g2.setColor(p.getColor());
            g2.fillOval(px - pr, py - pr, pr * 2, pr * 2);
            g2.setFont(Theme.FONT_MONO_SM);
            g2.setColor(hov ? Theme.ACCENT : new Color(200, 220, 255, 180));
            g2.drawString(p.getName().substring(0, Math.min(3, p.getName().length())),
                    px + pr + 2, py - pr);
        }
    }

    private void drawHUD(Graphics2D g2, int w, int h) {
        g2.setFont(Theme.FONT_MONO_SM);
        g2.setColor(new Color(100, 150, 200, 160));
        g2.drawString(String.format("Ziua %.0f  (%.2f ani)", currentDay, currentDay / 365.25), 10, h - 10);
        if (hoveredPlanet != null) {
            Planet p = hoveredPlanet;
            g2.setColor(Theme.ACCENT);
            g2.drawString(String.format("%s  |  %.2f°  |  %.2f km/s esc.  |  %.2f AU",
                    p.getName(), Physics.planetAngleDeg(p, currentDay),
                    Physics.escapeVelocity(p) / 1000.0, p.getOrbitAU()), 10, h - 28);
        }
    }

    private Point2D.Double screenPos(Planet p, int cx, int cy, double scale) {
        double angle = Math.toRadians(Physics.planetAngleDeg(p, currentDay));
        double r = logOrbit(p.getOrbitAU()) * scale;
        return new Point2D.Double(cx + r * Math.cos(angle), cy + r * Math.sin(angle));
    }

    @Override public void mouseMoved(MouseEvent e) {
        int w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
        double scale = Math.min(w, h) * 0.46 /
                logOrbit(sys.getPlanets().get(sys.getPlanetCount() - 1).getOrbitAU());
        Planet closest = null; double closestD = 20;
        for (Planet p : sys.getPlanets()) {
            Point2D.Double pos = screenPos(p, cx, cy, scale);
            double d = Math.hypot(e.getX() - pos.x, e.getY() - pos.y);
            if (d < closestD) { closestD = d; closest = p; }
        }
        if (closest != hoveredPlanet) {
            hoveredPlanet = closest;
            setCursor(closest != null
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            repaint();
        }
    }

    @Override public void mouseDragged(MouseEvent e) {}
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) { hoveredPlanet = null; repaint(); }

    private static double logOrbit(double orbitAU) {
        return Math.log10(orbitAU + 0.1) + 1.0;
    }
}
