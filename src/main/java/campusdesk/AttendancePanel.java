package campusdesk;

import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class AttendancePanel extends BasePanel {
    private final JComboBox<Item> student;
    private final JTextField date;

    public AttendancePanel() {
        super("Attendance", "_id", "Date", "Student ID", "Name", "Status", "_student");
        student = field("Student", new JComboBox<Item>());
        date = field("Date (YYYY-MM-DD)", new JTextField());
        action("Present", UI.BLUE, () -> mark("Present"));
        action("Absent", UI.NAVY, () -> mark("Absent"));
        action("Delete", UI.RED, () -> deleteSelected("attendance", "Delete this attendance record?"));
        action("Clear", UI.GREY, this::reset);
    }

    /** Marking the same student and date again updates the old record. */
    private void mark(String status) throws Exception {
        Integer studentId = chosen(student, "student");
        LocalDate day;
        try {
            day = LocalDate.parse(date.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a real date as YYYY-MM-DD.");
        }
        if (day.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date cannot be in the future.");
        Database.update("INSERT INTO attendance(student_id,day,status) VALUES(?,?,?) "
                + "ON CONFLICT(student_id,day) DO UPDATE SET status=excluded.status",
                studentId, day.toString(), status);
        reload(); // keep the date so the next student can be marked quickly
    }

    @Override
    public void onShow() {
        safely(() -> {
            loadCombo(student, "SELECT id, code || ' - ' || name FROM students ORDER BY code", null);
            reset();
        });
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        return Database.query("SELECT a.id, a.day, s.code, s.name, a.status, s.id FROM attendance a "
                + "JOIN students s ON s.id=a.student_id WHERE s.name LIKE ? OR s.code LIKE ? ORDER BY a.day DESC, s.code", p, p);
    }

    @Override
    protected void fill(Object[] r) {
        date.setText((String) r[1]);
        select(student, r[5]);
    }

    @Override
    protected void clear() {
        date.setText(LocalDate.now().toString());
    }
}
