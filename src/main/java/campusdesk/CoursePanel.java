package campusdesk;

import javax.swing.*;
import java.util.ArrayList;

public class CoursePanel extends BasePanel {
    private final JTextField code, name, credits;

    public CoursePanel() {
        super("Courses", "_id", "Code", "Course name", "Credits");
        code = field("Course code", new JTextField());
        name = field("Course name", new JTextField());
        credits = field("Credits (1-20)", new JTextField());
        action("Add", UI.BLUE, () -> save(false));
        action("Update", UI.NAVY, () -> save(true));
        action("Delete", UI.RED, () -> deleteSelected("courses", "Delete this course, its marks and timetable entries? Students are kept."));
        action("Clear", UI.GREY, this::reset);
    }

    private void save(boolean update) throws Exception {
        if (update) requireSelection();
        Course c = new Course(code.getText(), name.getText(), credits.getText());
        if (update)
            Database.update("UPDATE courses SET code=?, name=?, credits=? WHERE id=?",
                    c.getCode(), c.getName(), c.getCredits(), selectedId);
        else
            Database.update("INSERT INTO courses(code,name,credits) VALUES(?,?,?)",
                    c.getCode(), c.getName(), c.getCredits());
        reset();
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        return Database.query("SELECT id, code, name, credits FROM courses WHERE name LIKE ? OR code LIKE ? ORDER BY code", p, p);
    }

    @Override
    protected void fill(Object[] r) {
        code.setText((String) r[1]);
        name.setText((String) r[2]);
        credits.setText(r[3].toString());
    }

    @Override
    protected void clear() {
        code.setText("");
        name.setText("");
        credits.setText("");
    }
}
