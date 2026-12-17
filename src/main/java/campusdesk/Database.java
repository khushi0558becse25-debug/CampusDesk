package campusdesk;

import java.sql.*;
import java.util.ArrayList;

/** All JDBC work happens here. */
public class Database {
    private static final String URL = "jdbc:sqlite:campusdesk.db";

    private static Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON"); // needed for cascading deletes
        }
        return c;
    }

    public static void init() throws SQLException {
        String[] tables = {
            "CREATE TABLE IF NOT EXISTS courses(id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT NOT NULL UNIQUE COLLATE NOCASE, name TEXT NOT NULL, credits INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS students(id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT NOT NULL UNIQUE COLLATE NOCASE, name TEXT NOT NULL, email TEXT, phone TEXT, course_id INTEGER REFERENCES courses(id) ON DELETE SET NULL)",
            "CREATE TABLE IF NOT EXISTS attendance(id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL REFERENCES students(id) ON DELETE CASCADE, day TEXT NOT NULL, status TEXT NOT NULL, UNIQUE(student_id, day))",
            "CREATE TABLE IF NOT EXISTS marks(id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL REFERENCES students(id) ON DELETE CASCADE, course_id INTEGER NOT NULL REFERENCES courses(id) ON DELETE CASCADE, obtained REAL NOT NULL, total REAL NOT NULL, UNIQUE(student_id, course_id))"
        };
        for (String sql : tables) update(sql);
        // Upgrade tables: only additive, so existing data is never touched
        String[] added = {
            "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE COLLATE NOCASE, password_hash TEXT NOT NULL, role TEXT NOT NULL CHECK(role IN ('Admin','Faculty')))",
            "CREATE TABLE IF NOT EXISTS faculty(id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT NOT NULL UNIQUE COLLATE NOCASE, name TEXT NOT NULL, email TEXT, phone TEXT, department TEXT NOT NULL, designation TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS course_faculty(course_id INTEGER NOT NULL REFERENCES courses(id) ON DELETE CASCADE, faculty_id INTEGER NOT NULL REFERENCES faculty(id) ON DELETE CASCADE, PRIMARY KEY(course_id, faculty_id))",
            "CREATE TABLE IF NOT EXISTS timetable(id INTEGER PRIMARY KEY AUTOINCREMENT, course_id INTEGER NOT NULL REFERENCES courses(id) ON DELETE CASCADE, faculty_id INTEGER NOT NULL REFERENCES faculty(id) ON DELETE CASCADE, day TEXT NOT NULL, start_time TEXT NOT NULL, end_time TEXT NOT NULL, room TEXT NOT NULL COLLATE NOCASE)",
            "CREATE TABLE IF NOT EXISTS fees(id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL UNIQUE REFERENCES students(id) ON DELETE CASCADE, total INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS fee_payments(id INTEGER PRIMARY KEY AUTOINCREMENT, fee_id INTEGER NOT NULL REFERENCES fees(id) ON DELETE CASCADE, amount INTEGER NOT NULL CHECK(amount > 0), paid_on TEXT NOT NULL)"
        };
        for (String sql : added) update(sql);
        if (query("SELECT 1 FROM pragma_table_info('students') WHERE name='created_at'").isEmpty())
            update("ALTER TABLE students ADD COLUMN created_at TEXT");
    }

    public interface Work { void run(Connection c) throws Exception; }

    /** Runs several statements as one unit: all succeed or none do. */
    public static void transaction(Work work) throws Exception {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                work.run(c);
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /** INSERT, UPDATE, DELETE and CREATE. */
    public static int update(String sql, Object... values) throws SQLException {
        try (Connection c = connect()) {
            return update(c, sql, values);
        }
    }

    public static int update(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) p.setObject(i + 1, values[i]);
            return p.executeUpdate();
        }
    }

    /** SELECT: each row is returned as an Object array. */
    public static ArrayList<Object[]> query(String sql, Object... values) throws SQLException {
        try (Connection c = connect()) {
            return query(c, sql, values);
        }
    }

    public static ArrayList<Object[]> query(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) p.setObject(i + 1, values[i]);
            try (ResultSet r = p.executeQuery()) {
                ArrayList<Object[]> rows = new ArrayList<>();
                int columns = r.getMetaData().getColumnCount();
                while (r.next()) {
                    Object[] row = new Object[columns];
                    for (int i = 0; i < columns; i++) row[i] = r.getObject(i + 1);
                    rows.add(row);
                }
                return rows;
            }
        }
    }
}
