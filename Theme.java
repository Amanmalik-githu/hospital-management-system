package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class Theme {
    public static final Color PRIMARY = new Color(0, 121, 107);
    public static final Color PRIMARY_DARK = new Color(0, 77, 64);
    public static final Color BG = new Color(244, 247, 249);
    public static final Color ROW_ALT = new Color(230, 244, 241);
    public static final Color GREEN = new Color(46, 125, 50);
    public static final Color BLUE = new Color(25, 118, 210);
    public static final Color RED = new Color(198, 40, 40);
    public static final Color GREY = new Color(96, 125, 139);
    public static final Font BASE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    public static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        l.setForeground(new Color(55, 71, 79));
        return l;
    }

    public static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(BASE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(176, 190, 197)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    public static void styleTable(JTable t) {
        t.setFont(BASE);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(178, 223, 219));
        t.setSelectionForeground(Color.BLACK);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(BOLD);
        h.setBackground(PRIMARY);
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 32));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : ROW_ALT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return comp;
            }
        });
    }
}