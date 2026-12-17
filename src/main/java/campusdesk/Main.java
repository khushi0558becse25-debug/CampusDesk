package campusdesk;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                Database.init();
                Auth.createDefaultAdmin();
                start();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "CampusDesk could not start: " + ex.getMessage());
            }
        });
    }

    private static void start() {
        if (LoginDialog.login()) show();
    }

    private static void show() {
        CardLayout layout = new CardLayout();
        JPanel pages = new JPanel(layout);
        DashboardPanel dashboard = new DashboardPanel();
        pages.add(dashboard, "Dashboard");

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UI.NAVY);
        sidebar.setBorder(new EmptyBorder(24, 14, 24, 14));
        sidebar.setPreferredSize(new Dimension(200, 0));
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
        menu.setOpaque(false);
        menu.add(UI.label("CampusDesk", Font.BOLD, 24, Color.WHITE));
        sidebar.add(menu, BorderLayout.NORTH);

        ArrayList<String> names = new ArrayList<>(List.of("Dashboard", "Students", "Courses", "Attendance", "Marks", "Timetable"));
        ArrayList<BasePanel> screens = new ArrayList<>(List.of(new StudentPanel(), new CoursePanel(),
                new AttendancePanel(), new MarksPanel(), new TimetablePanel()));
        if (Auth.isAdmin()) {
            names.addAll(List.of("Faculty", "Fees", "Users"));
            screens.addAll(List.of(new FacultyPanel(), new FeePanel(), new UserPanel()));
        } else {
            for (int i : new int[]{0, 1, 4}) screens.get(i).readOnly();
        }
        ReportPanel reports = new ReportPanel();
        names.add("Reports");
        JButton[] links = new JButton[names.size()];
        for (int i = 0; i < links.length; i++) {
            int index = i;
            String name = names.get(i);
            if (name.equals("Reports")) pages.add(reports, name);
            else if (i > 0) pages.add(screens.get(i - 1), name);
            links[i] = UI.button(name, UI.NAVY);
            links[i].setHorizontalAlignment(SwingConstants.LEFT);
            links[i].addActionListener(e -> {
                for (JButton b : links) b.setBackground(UI.NAVY);
                links[index].setBackground(UI.BLUE);
                if (index == 0) dashboard.onShow();
                else if (name.equals("Reports")) reports.onShow();
                else screens.get(index - 1).onShow(); // polymorphism
                layout.show(pages, name);
            });
            menu.add(links[i]);
        }

        JFrame frame = new JFrame("CampusDesk - College Management System (" + Auth.user() + ", " + Auth.role() + ")");
        JButton logout = UI.button("Log out", UI.RED);
        logout.addActionListener(e -> {
            frame.dispose();
            start();
        });
        sidebar.add(logout, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(sidebar, BorderLayout.WEST);
        frame.add(pages);
        frame.setSize(1180, 720);
        frame.setMinimumSize(new Dimension(1000, 650));
        frame.setLocationRelativeTo(null);
        links[0].doClick();
        frame.setVisible(true);
    }
}
