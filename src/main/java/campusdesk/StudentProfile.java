package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
/** Read-only window combining everything known about one student. */
public final class StudentProfile {
    private StudentProfile() { }

    public static void open(Component parent, int id) throws Exception {
        Object[] s = Database.query("SELECT s.code, s.name, s.email, s.phone, COALESCE(c.code || ' - ' || c.name,'Not assigned'), "
                + "(SELECT COALESCE(ROUND(AVG(status='Present')*100,1) || '%','No records') FROM attendance WHERE student_id=s.id) "
                + "FROM students s LEFT JOIN courses c ON c.id=s.course_id WHERE s.id=?", id).get(0);
        JPanel info = UI.card();
        info.setLayout(new GridLayout(0, 2, 8, 6));
        String[] labels = {"Student ID", "Name", "Email", "Phone", "Enrolled course", "Attendance"};
        for (int i = 0; i < labels.length; i++) {
            info.add(UI.label(labels[i], Font.BOLD, 13, UI.GREY));
            info.add(UI.label(String.valueOf(s[i]), Font.PLAIN, 14, UI.TEXT));
        }
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Marks", table("SELECT c.name, m.obtained, m.total, ROUND(m.obtained*100/m.total,2) FROM marks m "
                + "JOIN courses c ON c.id=m.course_id WHERE m.student_id=?", id, "Course", "Marks", "Total", "%"));
        if (Auth.isAdmin()) {
            tabs.add("Fee status", table("SELECT " + FeePanel.COLUMNS + " FROM (" + FeePanel.FEES + ") WHERE sid=?",
                    id, "Total", "Paid", "Balance", "Last payment", "Status"));
            tabs.add("Payments", table("SELECT p.paid_on, printf('%.2f',p.amount/100.0) FROM fee_payments p "
                    + "JOIN fees f ON f.id=p.fee_id WHERE f.student_id=? ORDER BY p.paid_on", id, "Date", "Amount"));
        }
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(parent), "Student profile", Dialog.ModalityType.APPLICATION_MODAL);
        d.add(info, BorderLayout.NORTH);
        d.add(tabs);
        d.setSize(620, 500);
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }

    private static JScrollPane table(String sql, int id, String... columns) throws Exception {
        var model = new javax.swing.table.DefaultTableModel(columns, 0);
        for (Object[] row : Database.query(sql, id)) model.addRow(row);
        JTable t = new JTable(model);
        t.setDefaultEditor(Object.class, null);
        return UI.table(t);
    }
}
