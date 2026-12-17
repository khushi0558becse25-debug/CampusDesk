package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TimetablePanel extends BasePanel {
    private final JComboBox<Item> course, faculty;
    private final JComboBox<String> day;
    private final JTextField start, end, room;

    public TimetablePanel() {
        super("Timetable", "_id", "Day", "Start", "End", "Course", "Faculty", "Room", "_course", "_faculty");
        course = field("Course", new JComboBox<Item>());
        faculty = field("Faculty", new JComboBox<Item>());
        day = field("Day", new JComboBox<>(new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"}));
        start = field("Start (HH:mm, 24-hour)", new JTextField());
        end = field("End (HH:mm, 24-hour)", new JTextField());
        room = field("Classroom", new JTextField());
        action("Add", UI.BLUE, () -> save(false));
        action("Update", UI.NAVY, () -> save(true));
        action("Delete", UI.RED, () -> deleteSelected("timetable", "Delete this class?"));
        action("Clear", UI.GREY, this::reset);
    }

    private static String time(JTextField f) {
        try {
            return LocalTime.parse(f.getText().trim(), DateTimeFormatter.ofPattern("H:mm"))
                    .format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter times as HH:mm, for example 09:30.");
        }
    }

    private void save(boolean update) throws Exception {
        if (update) requireSelection();
        Integer c = chosen(course, "course"), f = chosen(faculty, "faculty member");
        String d = (String) day.getSelectedItem(), from = time(start), to = time(end);
        String place = Person.required(room.getText(), "Classroom");
        if (from.compareTo(to) >= 0) throw new IllegalArgumentException("End time must be after start time.");
        int id = update ? selectedId : -1;
        Database.transaction(con -> {
            if (!Database.query(con, "SELECT 1 FROM timetable WHERE day=? AND start_time<? AND end_time>? "
                    + "AND (faculty_id=? OR room=?) AND id<>?", d, to, from, f, place, id).isEmpty())
                throw new IllegalStateException("Clash: that faculty member or classroom is already booked then.");
            if (update)
                Database.update(con, "UPDATE timetable SET course_id=?, faculty_id=?, day=?, start_time=?, end_time=?, room=? WHERE id=?",
                        c, f, d, from, to, place, id);
            else
                Database.update(con, "INSERT INTO timetable(course_id,faculty_id,day,start_time,end_time,room) VALUES(?,?,?,?,?,?)",
                        c, f, d, from, to, place);
        });
        reset();
    }

    @Override
    public void onShow() {
        safely(() -> {
            loadCombo(course, "SELECT id, code || ' - ' || name FROM courses ORDER BY code", null);
            loadCombo(faculty, "SELECT id, code || ' - ' || name FROM faculty ORDER BY code", null);
            reset();
        });
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        return Database.query("SELECT t.id, t.day, t.start_time, t.end_time, c.name, f.name, t.room, c.id, f.id FROM timetable t "
                + "JOIN courses c ON c.id=t.course_id JOIN faculty f ON f.id=t.faculty_id "
                + "WHERE c.name LIKE ? OR c.code LIKE ? OR f.name LIKE ? OR t.room LIKE ? OR t.day LIKE ? "
                + "ORDER BY instr('MoTuWeThFrSa', substr(t.day,1,2)), t.start_time", p, p, p, p, p);
    }

    @Override
    protected void fill(Object[] r) {
        day.setSelectedItem(r[1]);
        start.setText((String) r[2]);
        end.setText((String) r[3]);
        room.setText((String) r[6]);
        select(course, r[7]);
        select(faculty, r[8]);
    }

    @Override
    protected void clear() {
        for (JTextField f : new JTextField[]{start, end, room}) f.setText("");
    }
}
