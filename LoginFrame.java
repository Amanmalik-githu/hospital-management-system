package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import util.DbUtil;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        super("Hospital Management System - Login");

        JLabel title = new JLabel("Hospital Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Admin Login", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(178, 223, 219));
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(Theme.PRIMARY);
        header.setBorder(new EmptyBorder(22, 10, 22, 10));
        header.add(title);
        header.add(sub);

        JTextField user = Theme.field();
        JPasswordField pass = new JPasswordField();
        pass.setFont(Theme.BASE);
        pass.setBorder(user.getBorder());
        char echo = pass.getEchoChar();
        JCheckBox show = new JCheckBox("Show password");
        show.setFont(Theme.BASE);
        show.setBackground(Color.WHITE);
        show.addActionListener(e -> pass.setEchoChar(show.isSelected() ? (char) 0 : echo));
        JButton login = Theme.button("Login", Theme.PRIMARY);

        JLabel ul = Theme.label("Username");
        JLabel pl = Theme.label("Password");
        for (JComponent c : new JComponent[]{ul, user, pl, pass, show, login}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        pass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(24, 40, 24, 40));
        form.add(ul);
        form.add(Box.createVerticalStrut(4));
        form.add(user);
        form.add(Box.createVerticalStrut(14));
        form.add(pl);
        form.add(Box.createVerticalStrut(4));
        form.add(pass);
        form.add(Box.createVerticalStrut(8));
        form.add(show);
        form.add(Box.createVerticalStrut(16));
        form.add(login);

        login.addActionListener(e -> {
            try {
                var m = DbUtil.query("SELECT id FROM users WHERE username=? AND password=?",
                        user.getText().trim(), new String(pass.getPassword()));
                if (m.getRowCount() > 0) { new MainFrame().setVisible(true); dispose(); }
                else JOptionPane.showMessageDialog(this, "Galat username ya password");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        getRootPane().setDefaultButton(login);
        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        setSize(420, 440);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}