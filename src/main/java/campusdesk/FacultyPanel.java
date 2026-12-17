package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
public class FacultyPanel extends BasePanel {
    private final JTextField[] in = new JTextField[6];
    private final JComboBox<Item> course;

    public FacultyPanel() {
        super("Faculty", "_id", "Faculty ID", "Name", "Email", "Phone", "Department", "Designation", "Courses");
        String[] labels = {"Faculty ID", "Full name", "Email (optional)", "Phone (optional)", "Department", "Designation"};
        for (int i = 0; i < in.length; i++) in[i] = field(labels[i], new JTextField());
        course = field("Course to assign", new JComboBox<Item>());
        action("Add", UI.BLUE, () -> save(false));
        action("Update", UI.NAVY, () -> save(true));
        action("Assign course", UI.BLUE, () -> assign("INSERT OR IGNORE INTO course_faculty(faculty_id,course_id) VALUES(?,?)"));
        action("Unassign", UI.NAVY, () -> assign("DELETE FROM course_faculty WHERE faculty_id=? AND course_id=?"));
        action("Delete", UI.RED, () -> deleteSelected("faculty", "Delete this faculty member and their timetable entries?"));
        action("Clear", UI.GREY, this::reset);
    }

    private void save(boolean update) throws Exception {
        if (update) requireSelection();
        Faculty f = new Faculty(in[0].getText(), in[1].getText(), in[2].getText(), in[3].getText(), in[4].getText(), in[5].getText());
        Object[] v = {f.getFacultyId(), f.getName(), f.getEmail(), f.getPhone(), f.getDepartment(), f.getDesignation()};
        if (update)
            Database.update("UPDATE faculty SET code=?, name=?, email=?, phone=?, department=?, designation=? WHERE id=?",
                    v[0], v[1], v[2], v[3], v[4], v[5], selectedId);
        else
            Database.update("INSERT INTO faculty(code,name,email,phone,department,designation) VALUES(?,?,?,?,?,?)", v);
        reset();
    }

    private void assign(String sql) throws Exception {
        requireSelection();
        Database.update(sql, selectedId, chosen(course, "course"));
        reset();
    }

    @Override
    public void onShow() {
        safely(() -> {
            loadCombo(course, "SELECT id, code || ' - ' || name FROM courses ORDER BY code", null);
            reset();
        });
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        return Database.query("SELECT f.id, f.code, f.name, f.email, f.phone, f.department, f.designation, "
                + "(SELECT group_concat(c.code, ', ') FROM course_faculty cf JOIN courses c ON c.id=cf.course_id WHERE cf.faculty_id=f.id) "
                + "FROM faculty f WHERE f.name LIKE ? OR f.code LIKE ? ORDER BY f.code", p, p);
    }

    @Override
    protected void fill(Object[] r) {
        for (int i = 0; i < in.length; i++) in[i].setText((String) r[i + 1]);
    }

    @Override
    protected void clear() {
        for (JTextField f : in) f.setText("");
    }
}
