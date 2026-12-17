package campusdesk;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;

/** Shared colours, fonts and styled components. */
public final class UI {
    public static final Color NAVY = new Color(24, 33, 61), BLUE = new Color(67, 97, 238),
            RED = new Color(214, 64, 69), GREY = new Color(108, 117, 135),
            BACKGROUND = new Color(244, 246, 251), TEXT = new Color(33, 37, 50);

    private UI() { }

    public static Font font(int style, int size) { return new Font("SansSerif", style, size); }

    public static JLabel label(String text, int style, int size, Color colour) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(colour);
        return l;
    }

    public static JButton button(String text, Color colour) {
        JButton b = new JButton(text);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(colour);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setFont(font(Font.BOLD, 13));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    public static JScrollPane table(JTable t) {
        t.setRowHeight(32);
        t.setFont(font(Font.PLAIN, 13));
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(230, 233, 240));
        t.setSelectionBackground(new Color(220, 227, 255));
        t.setSelectionForeground(TEXT);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(font(Font.BOLD, 13));
        header.setBorder(new EmptyBorder(9, 6, 9, 6));
        t.getTableHeader().setDefaultRenderer(header);
        JScrollPane scroll = new JScrollPane(t);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }
}
