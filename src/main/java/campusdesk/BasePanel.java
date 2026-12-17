package campusdesk;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/** Common layout: search box, table and form. Each screen inherits from this. */
public abstract class BasePanel extends JPanel {
    protected interface Task { void run() throws Exception; }

    private final JTextField search = new JTextField(20);
    private final DefaultTableModel model;
    private final JTable table;
    private final JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
    private final JPanel buttons = new JPanel(new GridLayout(0, 2, 8, 8));
    protected Integer selectedId; // database id of the selected row

    protected BasePanel(String title, String... columns) {
        super(new BorderLayout(18, 18));
        setBackground(UI.BACKGROUND);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UI.label(title, Font.BOLD, 26, UI.TEXT), BorderLayout.WEST);
        JPanel find = new JPanel();
        find.setOpaque(false);
        find.add(new JLabel("Search name / ID / code:"));
        search.setPreferredSize(new Dimension(200, 34));
        find.add(search);
        top.add(find, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel list = UI.card();
        list.add(UI.table(table));
        // Columns whose names start with "_" hold ids and are hidden from view
        for (int i = columns.length - 1; i >= 0; i--)
            if (columns[i].startsWith("_")) table.removeColumn(table.getColumnModel().getColumn(i));
        add(list, BorderLayout.CENTER);

        JPanel form = UI.card();
        form.setPreferredSize(new Dimension(280, 0));
        fields.setOpaque(false);
        buttons.setOpaque(false);
        form.add(fields, BorderLayout.NORTH);
        form.add(buttons, BorderLayout.SOUTH);
        add(form, BorderLayout.EAST);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { safely(BasePanel.this::reload); }
            public void removeUpdate(DocumentEvent e) { safely(BasePanel.this::reload); }
            public void changedUpdate(DocumentEvent e) { safely(BasePanel.this::reload); }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0) return;
            Object[] values = new Object[model.getColumnCount()];
            for (int i = 0; i < values.length; i++) values[i] = model.getValueAt(row, i);
            selectedId = ((Number) values[0]).intValue();
            fill(values);
        });
    }

    protected <T extends JComponent> T field(String name, T input) {
        fields.add(UI.label(name, Font.BOLD, 12, UI.GREY));
        input.setPreferredSize(new Dimension(240, 32));
        fields.add(input);
        return input;
    }

    protected void action(String text, Color colour, Task task) {
        JButton b = UI.button(text, colour);
        b.addActionListener(e -> safely(task));
        buttons.add(b);
    }

    /** Runs a task and shows any error in a dialog instead of crashing. */
    protected void safely(Task task) {
        try {
            task.run();
        } catch (Exception ex) {
            String message = String.valueOf(ex.getMessage());
            if (message.contains("UNIQUE")) message = "That ID or code already exists.";
            JOptionPane.showMessageDialog(this, message, "CampusDesk", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** View-only mode for Faculty: hides the form and every button except the profile one. */
    public void readOnly() {
        fields.setVisible(false);
        for (Component b : buttons.getComponents())
            if (!((JButton) b).getText().equals("View profile")) buttons.remove(b);
    }

    protected void requireSelection() {
        if (selectedId == null) throw new IllegalStateException("Select a row in the table first.");
    }

    protected void deleteSelected(String tableName, String warning) throws Exception {
        requireSelection();
        if (JOptionPane.showConfirmDialog(this, warning, "Confirm delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Database.update("DELETE FROM " + tableName + " WHERE id=?", selectedId); // fixed table names only
        reset();
    }

    protected void reload() throws Exception {
        selectedId = null;
        model.setRowCount(0);
        String pattern = "%" + search.getText().trim() + "%";
        for (Object[] row : rows(pattern)) model.addRow(row);
    }

    protected void reset() throws Exception {
        clear();
        reload();
    }

    protected static void loadCombo(JComboBox<Item> box, String sql, Item first) throws Exception {
        box.removeAllItems();
        if (first != null) box.addItem(first);
        for (Object[] r : Database.query(sql))
            box.addItem(new Item(((Number) r[0]).intValue(), r[1].toString()));
    }

    protected static void select(JComboBox<Item> box, Object id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Integer itemId = box.getItemAt(i).id();
            if (id == null ? itemId == null : itemId != null && itemId == ((Number) id).intValue())
                box.setSelectedIndex(i);
        }
    }

    protected static Integer chosen(JComboBox<Item> box, String what) {
        Item item = (Item) box.getSelectedItem();
        if (item == null) throw new IllegalStateException("Add a " + what + " first.");
        return item.id();
    }

    /** Called each time the screen is opened. */
    public void onShow() { safely(this::reset); }

    protected abstract ArrayList<Object[]> rows(String pattern) throws Exception;
    protected abstract void fill(Object[] row);
    protected abstract void clear();
}
