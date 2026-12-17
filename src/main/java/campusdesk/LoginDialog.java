package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.border.EmptyBorder;

public final class LoginDialog {
    private LoginDialog() { }

    /** Returns true after a successful login, false if the window is closed. */
    public static boolean login() {
        JDialog d = new JDialog((Frame) null, "CampusDesk - Sign in", true);
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(28, 40, 28, 40));
        JTextField name = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JLabel error = UI.label(" ", Font.PLAIN, 12, UI.RED);
        JButton go = UI.button("Sign in", UI.BLUE);
        p.add(UI.label("CampusDesk", Font.BOLD, 28, UI.NAVY));
        p.add(UI.label("College Management System", Font.PLAIN, 14, UI.GREY));
        p.add(new JLabel("Username"));
        p.add(name);
        p.add(new JLabel("Password"));
        p.add(password);
        p.add(error);
        p.add(go);
        boolean[] ok = {false};
        go.addActionListener(e -> {
            try {
                ok[0] = Auth.login(name.getText(), password.getPassword());
                if (ok[0]) d.dispose();
                else error.setText("Wrong username or password.");
            } catch (Exception ex) {
                error.setText(ex.getMessage());
            }
        });
        d.getRootPane().setDefaultButton(go);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.add(p);
        d.pack();
        d.setLocationRelativeTo(null);
        d.setVisible(true);
        return ok[0];
    }
}
