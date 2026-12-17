package campusdesk;

import javax.swing.*;
import java.util.ArrayList;

public class StudentPanel extends BasePanel {
    private final JTextField id, name, email, phone;
    private final JComboBox<Item> course;

    public StudentPanel() {
        super("Students", "_id", "Student ID", "Name", "Email", "Phone", "Course", "_course");
        id = field("Student ID", new JTextField());
        name = field("Full name", new JTextField());
        email = field("Email (optional)", new JTextField());
        phone = field("Phone (optional)", new JTextField());
        course = field("Course", new JComboBox<Item>());
        action("Add", UI.BLUE, () -> save(false));
        action("Update", UI.NAVY, () -> save(true));
        action("Delete", UI.RED, () -> deleteSelected("students", "Delete this student, including attendance, marks and fee records?"));
        action("Clear", UI.GREY, this::reset);
        action("View profile", UI.BLUE, () -> {
            requireSelection();
            StudentProfile.open(this, selectedId);
        });
    }

    private void save(boolean update) throws Exception {
        if (update) requireSelection();
        Item item = (Item) course.getSelectedItem();
        Student s = new Student(id.getText(), name.getText(), email.getText(), phone.getText(),
                item == null ? null : item.id());
        if (update)
            Database.update("UPDATE students SET code=?, name=?, email=?, phone=?, course_id=? WHERE id=?",
                    s.getStudentId(), s.getName(), s.getEmail(), s.getPhone(), s.getCourseId(), selectedId);
        else
            Database.update("INSERT INTO students(code,name,email,phone,course_id,created_at) VALUES(?,?,?,?,?,date('now','localtime'))",
                    s.getStudentId(), s.getName(), s.getEmail(), s.getPhone(), s.getCourseId());
        reset();
    }

    @Override
    public void onShow() {
        safely(() -> {
            loadCombo(course, "SELECT id, code || ' - ' || name FROM courses ORDER BY code", new Item(null, "Not assigned"));
            reset();
        });
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        return Database.query("SELECT s.id, s.code, s.name, s.email, s.phone, c.name, s.course_id FROM students s "
                + "LEFT JOIN courses c ON c.id=s.course_id WHERE s.name LIKE ? OR s.code LIKE ? ORDER BY s.code", p, p);
    }

    @Override
    protected void fill(Object[] r) {
        id.setText((String) r[1]);
        name.setText((String) r[2]);
        email.setText((String) r[3]);
        phone.setText((String) r[4]);
        select(course, r[6]);
    }

    @Override
    protected void clear() {
        for (JTextField f : new JTextField[]{id, name, email, phone}) f.setText("");
        if (course.getItemCount() > 0) course.setSelectedIndex(0);
    }
}
