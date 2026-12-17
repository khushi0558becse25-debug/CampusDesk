package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
/** Admin only: create logins and reset passwords. */
public class UserPanel extends BasePanel {
    private final JTextField name;
    private final JPasswordField password;
    private final JComboBox<String> role;

    public UserPanel() {
        super("User accounts", "_id", "Username", "Role");
        name = field("Username", new JTextField());
        password = field("Password (6+ characters)", new JPasswordField());
        role = field("Role", new JComboBox<>(new String[]{"Faculty", "Admin"}));
        action("Save", UI.BLUE, this::save);
        action("Delete", UI.RED, () -> {
            requireSelection();
            if (name.getText().equalsIgnoreCase(Auth.user())) throw new IllegalStateException("You cannot delete your own account.");
            deleteSelected("users", "Delete this account?");
        });
        action("Clear", UI.GREY, this::reset);
    }

    private void save() throws Exception {
        String user = Person.required(name.getText(), "Username");
        char[] secret = password.getPassword();
        if (secret.length < 6) throw new IllegalArgumentException("Password must have at least 6 characters.");
        if (user.equalsIgnoreCase(Auth.user()) && !role.getSelectedItem().equals(Auth.role()))
            throw new IllegalStateException("You cannot change your own role.");
        Database.update("INSERT INTO users(username,password_hash,role) VALUES(?,?,?) ON CONFLICT(username) "
                + "DO UPDATE SET password_hash=excluded.password_hash, role=excluded.role", user, Auth.hash(secret), role.getSelectedItem());
        reset();
    }

    @Override
    protected ArrayList<Object[]> rows(String p) throws Exception {
        return Database.query("SELECT id, username, role FROM users WHERE username LIKE ? ORDER BY username", p);
    }

    @Override
    protected void fill(Object[] r) {
        name.setText((String) r[1]);
        role.setSelectedItem(r[2]);
        password.setText("");
    }

    @Override
    protected void clear() {
        name.setText("");
        password.setText("");
    }
}
