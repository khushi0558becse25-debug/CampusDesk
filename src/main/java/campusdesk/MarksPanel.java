package campusdesk;

import javax.swing.*;
import java.util.ArrayList;

public class MarksPanel extends BasePanel {
    private final JComboBox<Item> student, course;
    private final JTextField obtained, total;

    public MarksPanel() {
        super("Marks", "_id", "Student ID", "Name", "Course", "Marks", "Total", "%", "Grade", "_student", "_course");
        student = field("Student", new JComboBox<Item>());
        course = field("Course / subject", new JComboBox<Item>());
        obtained = field("Marks obtained", new JTextField());
        total = field("Maximum marks", new JTextField());
        action("Save", UI.BLUE, this::save);
        action("Delete", UI.RED, () -> deleteSelected("marks", "Delete this marks record?"));
        action("Clear", UI.GREY, this::reset);
    }

    public static String grade(double percent) {
        if (percent >= 90) return "A+";
        if (percent >= 80) return "A";
        if (percent >= 70) return "B";
        if (percent >= 60) return "C";
        if (percent >= 50) return "D";
        return "F";
    }

    /** Adds new marks, or updates them if this student and course already exist. */
    private void save() throws Exception {
        Integer studentId = chosen(student, "student");
        Integer courseId = chosen(course, "course");
        double got, max;
        try {
            got = Double.parseDouble(obtained.getText().trim());
            max = Double.parseDouble(total.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Marks must be numbers.");
        }
        if (!(max > 0 && max <= 1000 && got >= 0 && got <= max))
            throw new IllegalArgumentException("Maximum must be 1-1000 and marks must be between 0 and maximum.");
        Database.update("INSERT INTO marks(student_id,course_id,obtained,total) VALUES(?,?,?,?) "
                + "ON CONFLICT(student_id,course_id) DO UPDATE SET obtained=excluded.obtained, total=excluded.total",
                studentId, courseId, got, max);
        reset();
    }

    @Override
    public void onShow() {
        safely(() -> {
            loadCombo(student, "SELECT id, code || ' - ' || name FROM students ORDER BY code", null);
            loadCombo(course, "SELECT id, code || ' - ' || name FROM courses ORDER BY code", null);
            reset();
        });
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        ArrayList<Object[]> result = new ArrayList<>();
        for (Object[] r : Database.query("SELECT m.id, s.code, s.name, c.name, m.obtained, m.total, s.id, c.id FROM marks m "
                + "JOIN students s ON s.id=m.student_id JOIN courses c ON c.id=m.course_id "
                + "WHERE s.name LIKE ? OR s.code LIKE ? ORDER BY s.code, c.name", p, p)) {
            double percent = ((Number) r[4]).doubleValue() * 100 / ((Number) r[5]).doubleValue();
            result.add(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5],
                    String.format("%.2f", percent), grade(percent), r[6], r[7]});
        }
        return result;
    }

    @Override
    protected void fill(Object[] r) {
        obtained.setText(r[4].toString());
        total.setText(r[5].toString());
        select(student, r[8]);
        select(course, r[9]);
    }

    @Override
    protected void clear() {
        obtained.setText("");
        total.setText("100");
    }
}
