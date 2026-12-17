package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ReportPanel extends JPanel {
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Students", "Attendance summary"});
    private final DefaultTableModel model = new DefaultTableModel();
    private final JLabel summary = UI.label(" ", Font.BOLD, 14, UI.TEXT);

    public ReportPanel() {
        super(new BorderLayout(18, 18));
        setBackground(UI.BACKGROUND);
        setBorder(new EmptyBorder(22, 24, 22, 24));
        if (Auth.isAdmin()) {
            type.addItem("Fee collection summary");
            type.addItem("Fee payments");
        }
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.add(UI.label("Reports   ", Font.BOLD, 26, UI.TEXT));
        top.add(type);
        JButton export = UI.button("Export CSV", UI.BLUE);
        top.add(export);
        add(top, BorderLayout.NORTH);
        JTable t = new JTable(model);
        t.setDefaultEditor(Object.class, null);
        JPanel list = UI.card();
        list.add(UI.table(t));
        list.add(summary, BorderLayout.SOUTH);
        add(list);
        type.addActionListener(e -> onShow());
        export.addActionListener(e -> export());
    }

    public void onShow() {
        try {
            switch ((String) type.getSelectedItem()) {
                case "Students" -> load("SELECT s.code, s.name, s.email, s.phone, c.name FROM students s LEFT JOIN courses c ON c.id=s.course_id ORDER BY s.code",
                        "Student ID", "Name", "Email", "Phone", "Course");
                case "Attendance summary" -> load("SELECT s.code, s.name, COALESCE(SUM(a.status='Present'),0), COALESCE(SUM(a.status='Absent'),0), "
                        + "COALESCE(ROUND(AVG(a.status='Present')*100,1),'-') FROM students s LEFT JOIN attendance a ON a.student_id=s.id GROUP BY s.id ORDER BY s.code",
                        "Student ID", "Name", "Present", "Absent", "Attendance %");
                case "Fee collection summary" -> load("SELECT status, COUNT(*), printf('%.2f',SUM(total)/100.0), printf('%.2f',SUM(paid)/100.0), printf('%.2f',SUM(total-paid)/100.0) FROM "
                        + "(SELECT total, paid, CASE WHEN paid>=total THEN 'Paid' WHEN paid>0 THEN 'Partially paid' ELSE 'Pending' END status FROM (" + FeePanel.FEES + ")) GROUP BY status",
                        "Status", "Students", "Total", "Collected", "Pending");
                default -> load("SELECT p.paid_on, s.code, s.name, printf('%.2f',p.amount/100.0) FROM fee_payments p JOIN fees f ON f.id=p.fee_id "
                        + "JOIN students s ON s.id=f.student_id ORDER BY p.paid_on DESC", "Date", "Student ID", "Name", "Amount");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load report: " + ex.getMessage());
        }
    }

    private void load(String sql, String... columns) throws Exception {
        model.setDataVector(new Object[0][], columns);
        for (Object[] row : Database.query(sql)) model.addRow(row);
        summary.setText("Rows: " + model.getRowCount());
    }

    private static String csv(Object value) {
        String s = value == null ? "" : value.toString();
        if (s.startsWith("=") || s.startsWith("@")) s = "'" + s; // stops spreadsheet formulas
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(type.getSelectedItem().toString().replace(' ', '_') + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(this, "Replace the existing file?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        StringBuilder out = new StringBuilder();
        for (int r = -1; r < model.getRowCount(); r++) {
            for (int c = 0; c < model.getColumnCount(); c++)
                out.append(c == 0 ? "" : ",").append(csv(r < 0 ? model.getColumnName(c) : model.getValueAt(r, c)));
            out.append("\r\n");
        }
        try {
            Files.writeString(file.toPath(), out, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Saved " + file.getName());
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
        }
    }
}
