package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Money is stored as whole paise to avoid rounding errors. */
public class FeePanel extends BasePanel {
    /** One row per fee record, with paid amount and status worked out from the payments. */
    static final String FEES = "SELECT f.id id, s.id sid, s.code code, s.name name, f.total total, COALESCE(SUM(p.amount),0) paid, "
            + "MAX(p.paid_on) last FROM fees f JOIN students s ON s.id=f.student_id LEFT JOIN fee_payments p ON p.fee_id=f.id GROUP BY f.id";
    static final String COLUMNS = "printf('%.2f',total/100.0), printf('%.2f',paid/100.0), printf('%.2f',(total-paid)/100.0), "
            + "COALESCE(last,'-'), CASE WHEN paid>=total THEN 'Paid' WHEN paid>0 THEN 'Partially paid' ELSE 'Pending' END";

    private final JComboBox<Item> student;
    private final JTextField total, amount, date;

    public FeePanel() {
        super("Fees", "_id", "Student ID", "Name", "Total", "Paid", "Balance", "Last payment", "Status", "_student");
        student = field("Student", new JComboBox<Item>());
        total = field("Total fee", new JTextField());
        amount = field("Payment amount", new JTextField());
        date = field("Payment date (YYYY-MM-DD)", new JTextField());
        action("Save total", UI.NAVY, this::saveTotal);
        action("Pay amount", UI.BLUE, () -> pay(false));
        action("Pay in full", UI.BLUE, () -> pay(true));
        action("Delete", UI.RED, () -> deleteSelected("fees", "Delete this fee record and ALL its payments?"));
        action("Clear", UI.GREY, this::reset);
    }

    private static long paise(JTextField f) {
        try {
            long value = new BigDecimal(f.getText().trim()).movePointRight(2).longValueExact();
            if (value > 0 && value <= 1_000_000_000L) return value;
        } catch (NumberFormatException | ArithmeticException ex) {
            // reported below
        }
        throw new IllegalArgumentException("Enter an amount above 0 (up to 10000000, 2 decimals).");
    }

    private static long paid(Connection c, int studentId) throws Exception {
        return ((Number) Database.query(c, "SELECT COALESCE(SUM(p.amount),0) FROM fee_payments p "
                + "JOIN fees f ON f.id=p.fee_id WHERE f.student_id=?", studentId).get(0)[0]).longValue();
    }

    private void saveTotal() throws Exception {
        int id = chosen(student, "student");
        long value = paise(total);
        Database.transaction(c -> {
            if (value < paid(c, id)) throw new IllegalArgumentException("Total cannot be less than the amount already paid.");
            Database.update(c, "INSERT INTO fees(student_id,total) VALUES(?,?) ON CONFLICT(student_id) DO UPDATE SET total=excluded.total", id, value);
        });
        reset();
    }

    private void pay(boolean full) throws Exception {
        int id = chosen(student, "student");
        LocalDate day;
        try {
            day = LocalDate.parse(date.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a real date as YYYY-MM-DD.");
        }
        if (day.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date cannot be in the future.");
        long entered = full ? 0 : paise(amount);
        if (JOptionPane.showConfirmDialog(this, "Record this payment?", "Confirm payment",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Database.transaction(c -> {
            ArrayList<Object[]> fee = Database.query(c, "SELECT id, total FROM fees WHERE student_id=?", id);
            if (fee.isEmpty()) throw new IllegalStateException("Save the total fee for this student first.");
            long due = ((Number) fee.get(0)[1]).longValue() - paid(c, id);
            long value = full ? due : entered;
            if (due <= 0 || value > due) throw new IllegalArgumentException("Payment exceeds the outstanding balance.");
            Database.update(c, "INSERT INTO fee_payments(fee_id,amount,paid_on) VALUES(?,?,?)", fee.get(0)[0], value, day.toString());
        });
        reset();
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
        return Database.query("SELECT id, code, name, " + COLUMNS + ", sid FROM (" + FEES + ") WHERE code LIKE ? OR name LIKE ? ORDER BY code", p, p);
    }

    @Override
    protected void fill(Object[] r) {
        total.setText((String) r[3]);
        amount.setText("");
        select(student, r[8]);
    }

    @Override
    protected void clear() {
        total.setText("");
        amount.setText("");
        date.setText(LocalDate.now().toString());
    }
}
