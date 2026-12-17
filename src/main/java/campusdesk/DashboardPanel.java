package campusdesk;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        super(new BorderLayout(18, 18));
        setBackground(UI.BACKGROUND);
        setBorder(new EmptyBorder(22, 24, 22, 24));
    }

    public void onShow() {
        try {
            removeAll();
            JPanel top = new JPanel(new BorderLayout(0, 16));
            top.setOpaque(false);
            top.add(UI.label("Dashboard", Font.BOLD, 26, UI.TEXT), BorderLayout.NORTH);
            JPanel cards = new JPanel(new GridLayout(0, 4, 14, 14));
            cards.setOpaque(false);
            Color purple = new Color(123, 67, 190), green = new Color(24, 145, 110), orange = new Color(205, 118, 20);
            cards.add(stat("Total students", "SELECT COUNT(*) FROM students", UI.BLUE));
            cards.add(stat("Total faculty", "SELECT COUNT(*) FROM faculty", UI.NAVY));
            cards.add(stat("Total courses", "SELECT COUNT(*) FROM courses", purple));
            cards.add(stat("Today: present / marked", "SELECT COALESCE(SUM(status='Present'),0) || ' / ' || COUNT(*) FROM attendance WHERE day=date('now','localtime')", orange));
            cards.add(stat("Overall attendance", "SELECT COALESCE(ROUND(AVG(status='Present')*100,1),0) || '%' FROM attendance", green));
            if (Auth.isAdmin()) {
                cards.add(stat("Fees collected", "SELECT printf('%.2f', COALESCE(SUM(amount),0)/100.0) FROM fee_payments", green));
                cards.add(stat("Fees pending", "SELECT printf('%.2f', (COALESCE((SELECT SUM(total) FROM fees),0) - COALESCE((SELECT SUM(amount) FROM fee_payments),0))/100.0)", UI.RED));
            }
            top.add(cards);
            add(top, BorderLayout.NORTH);

            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"Student ID", "Name", "Present", "Absent", "Attendance %"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            for (Object[] row : Database.query("SELECT s.code, s.name, SUM(a.status='Present'), SUM(a.status='Absent'), "
                    + "ROUND(AVG(a.status='Present')*100,1) FROM students s JOIN attendance a ON a.student_id=s.id "
                    + "GROUP BY s.id ORDER BY s.code")) model.addRow(row);
            JPanel summary = UI.card();
            summary.add(UI.label("Attendance by student", Font.BOLD, 16, UI.TEXT), BorderLayout.NORTH);
            summary.add(UI.table(new JTable(model)));
            DefaultTableModel recent = new DefaultTableModel(new String[]{"Student ID", "Name", "Course", "Registered"}, 0);
            for (Object[] row : Database.query("SELECT s.code, s.name, c.name, COALESCE(s.created_at,'Before upgrade') FROM students s "
                    + "LEFT JOIN courses c ON c.id=s.course_id ORDER BY s.id DESC LIMIT 5")) recent.addRow(row);
            JPanel latest = UI.card();
            latest.add(UI.label("Recent registrations", Font.BOLD, 16, UI.TEXT), BorderLayout.NORTH);
            JTable recentTable = new JTable(recent);
            recentTable.setDefaultEditor(Object.class, null);
            latest.add(UI.table(recentTable));
            JPanel lists = new JPanel(new GridLayout(1, 2, 14, 0));
            lists.setOpaque(false);
            lists.add(latest);
            lists.add(summary);
            add(lists, BorderLayout.CENTER);
            revalidate();
            repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load dashboard: " + ex.getMessage());
        }
    }

    private JPanel stat(String title, String sql, Color colour) throws Exception {
        JPanel card = UI.card();
        card.setBackground(colour);
        card.add(UI.label(title, Font.PLAIN, 14, Color.WHITE), BorderLayout.NORTH);
        card.add(UI.label(Database.query(sql).get(0)[0].toString(), Font.BOLD, 34, Color.WHITE));
        return card;
    }
}
