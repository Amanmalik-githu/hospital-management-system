package ui;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import util.DbUtil;

public class CrudPanel extends JPanel {
    protected final String table, selectSql;
    protected final String[] labels, columns;
    protected final JTextField[] fields;
    protected final JTable grid = new JTable();
    protected final JPanel extra = new JPanel(new GridLayout(0, 1, 8, 8));
    private final JTextField search = Theme.field();
    private TableRowSorter<TableModel> sorter;
    protected int selectedId = -1;

    public CrudPanel(String table, String[] labels, String[] columns, String selectSql) {
        this.table = table; this.labels = labels; this.columns = columns; this.selectSql = selectSql;
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.setOpaque(false);
        fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            fields[i] = Theme.field();
            form.add(Theme.label(labels[i]));
            form.add(fields[i]);
        }

        JButton addBtn = Theme.button("Add", Theme.GREEN);
        JButton updBtn = Theme.button("Update", Theme.BLUE);
        JButton delBtn = Theme.button("Delete", Theme.RED);
        JButton clrBtn = Theme.button("Clear", Theme.GREY);
        JPanel btns = new JPanel(new GridLayout(2, 2, 8, 8));
        btns.setOpaque(false);
        btns.add(addBtn); btns.add(updBtn); btns.add(delBtn); btns.add(clrBtn);

        extra.setOpaque(false);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(btns, BorderLayout.NORTH);
        south.add(extra, BorderLayout.CENTER);

        JLabel title = new JLabel("Record Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Theme.PRIMARY_DARK);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(207, 216, 220)), new EmptyBorder(14, 14, 14, 14)));
        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(360, 0));
        left.add(card, BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        search.setPreferredSize(new Dimension(240, 34));
        top.add(Theme.label("Search:"));
        top.add(search);

        Theme.styleTable(grid);
        JScrollPane sp = new JScrollPane(grid);
        sp.setBorder(new LineBorder(new Color(207, 216, 220)));
        sp.getViewport().setBackground(Color.WHITE);

        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);
        right.add(top, BorderLayout.NORTH);
        right.add(sp, BorderLayout.CENTER);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        addBtn.addActionListener(e -> save(false));
        updBtn.addActionListener(e -> save(true));
        delBtn.addActionListener(e -> delete());
        clrBtn.addActionListener(e -> clear());

        search.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                if (sorter != null)
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText().trim())));
            }
        });

        grid.getSelectionModel().addListSelectionListener(e -> {
            int r = grid.getSelectedRow();
            if (e.getValueIsAdjusting() || r < 0) return;
            int m = grid.convertRowIndexToModel(r);
            selectedId = Integer.parseInt(grid.getModel().getValueAt(m, 0).toString());
            for (int i = 0; i < fields.length; i++) {
                Object v = grid.getModel().getValueAt(m, i + 1);
                fields[i].setText(v == null ? "" : v.toString());
            }
        });

        refresh();
    }

    protected void beforeSave() {}

    protected void refresh() {
        try {
            TableModel model = DbUtil.query(selectSql);
            grid.setModel(model);
            sorter = new TableRowSorter<>(model);
            grid.setRowSorter(sorter);
        } catch (Exception e) {
            msg("Database error: " + e.getMessage());
        }
    }

    private void save(boolean isUpdate) {
        try {
            beforeSave();
            if (fields[0].getText().trim().isEmpty()) { msg(labels[0] + " required hai"); return; }
            int n = fields.length;
            Object[] v = new Object[n + (isUpdate ? 1 : 0)];
            for (int i = 0; i < n; i++) {
                String t = fields[i].getText().trim();
                v[i] = t.isEmpty() ? null : t;
            }
            if (isUpdate) {
                if (selectedId < 0) { msg("Pehle table se row select karo"); return; }
                v[n] = selectedId;
                DbUtil.update("UPDATE " + table + " SET " + String.join("=?,", columns) + "=? WHERE id=?", v);
            } else {
                DbUtil.update("INSERT INTO " + table + "(" + String.join(",", columns) + ") VALUES ("
                        + String.join(",", Collections.nCopies(n, "?")) + ")", v);
            }
            refresh(); clear();
        } catch (Exception e) {
            msg("Error: " + e.getMessage());
        }
    }

    private void delete() {
        if (selectedId < 0) { msg("Pehle table se row select karo"); return; }
        if (JOptionPane.showConfirmDialog(this, "Record delete karna hai?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            DbUtil.update("DELETE FROM " + table + " WHERE id=?", selectedId);
            refresh(); clear();
        } catch (Exception e) {
            msg("Error: " + e.getMessage());
        }
    }

    protected void clear() {
        for (JTextField f : fields) f.setText("");
        selectedId = -1;
        grid.clearSelection();
    }

    protected void msg(String s) { JOptionPane.showMessageDialog(this, s); }
}