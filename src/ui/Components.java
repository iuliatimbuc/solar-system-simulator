package ui;


import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public final class Components {

    private Components() {}

    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setPaint(Theme.headerGradient(getWidth()));
                g2.fillRect(0, 0, getWidth(), 3);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        return p;
    }

    public static JLabel header(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_HEADER);
        l.setForeground(Theme.ACCENT);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BODY);
        l.setForeground(Theme.TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_MONO_SM);
        l.setForeground(Theme.MUTED);
        return l;
    }

    public static JButton button(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed()
                        ? Theme.ACCENT.darker()
                        : getModel().isRollover() ? Theme.ACCENT.brighter() : Theme.ACCENT;
                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.BLACK);
        b.setFont(Theme.FONT_LABEL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(180, 32));
        return b;
    }

    public static JTextField textField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setBackground(Theme.SURFACE2);
        tf.setForeground(Theme.TEXT);
        tf.setCaretColor(Theme.ACCENT);
        tf.setFont(Theme.FONT_MONO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                new EmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(Theme.SURFACE2);
        cb.setForeground(Theme.TEXT);
        cb.setFont(Theme.FONT_MONO);
        cb.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        return cb;
    }

    public static JTextArea resultArea() {
        JTextArea ta = new JTextArea();
        ta.setFont(Theme.FONT_MONO);
        ta.setBackground(Theme.SURFACE2);
        ta.setForeground(Theme.TEXT);
        ta.setEditable(false);
        ta.setBorder(new EmptyBorder(10, 12, 10, 12));
        return ta;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(Theme.SURFACE2);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        sp.getViewport().setBackground(Theme.SURFACE2);
        sp.getVerticalScrollBar().setBackground(Theme.SURFACE);
        return sp;
    }

    public static JTable resultTable(String[] headers, Object[][] data) {
        DefaultTableModel model = new DefaultTableModel(data, headers) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setBackground(Theme.SURFACE2);
        table.setForeground(Theme.TEXT);
        table.setFont(Theme.FONT_MONO_SM);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(24);
        table.setShowGrid(true);
        table.setSelectionBackground(Theme.accentAlpha(50));
        table.setSelectionForeground(Theme.TEXT);

        JTableHeader th = table.getTableHeader();
        th.setBackground(Theme.SURFACE);
        th.setForeground(Theme.MUTED);
        th.setFont(Theme.FONT_LABEL);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        return table;
    }
}
