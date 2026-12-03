package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
    public MainFrame() {
        super("Hospital Management System");

        JLabel title = new JLabel("Hospital Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Patients  |  Doctors  |  Appointments  |  Billing");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(178, 223, 219));
        JPanel texts = new JPanel(new GridLayout(2, 1));
        texts.setOpaque(false);
        texts.add(title);
        texts.add(sub);

        JButton logout = Theme.button("Logout", Theme.PRIMARY_DARK);
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(logout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        header.add(texts, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);

        tabs.addTab("Patients", new CrudPanel("patients",
            new String[]{"Name", "Age", "Gender", "Phone", "Address", "Disease"},
            new String[]{"name", "age", "gender", "phone", "address", "disease"},
            "SELECT id, name, age, gender, phone, address, disease FROM patients ORDER BY id DESC"));

        tabs.addTab("Doctors", new CrudPanel("doctors",
            new String[]{"Name", "Specialization", "Phone", "Fee"},
            new String[]{"name", "specialization", "phone", "fee"},
            "SELECT id, name, specialization, phone, fee FROM doctors ORDER BY id DESC"));

        tabs.addTab("Appointments", new CrudPanel("appointments",
            new String[]{"Patient ID", "Doctor ID", "Date (yyyy-mm-dd)", "Status"},
            new String[]{"patient_id", "doctor_id", "appt_date", "status"},
            "SELECT a.id, a.patient_id, a.doctor_id, a.appt_date, a.status, p.name AS patient, d.name AS doctor "
          + "FROM appointments a JOIN patients p ON p.id = a.patient_id "
          + "JOIN doctors d ON d.id = a.doctor_id ORDER BY a.id DESC"));

        tabs.addTab("Billing", new BillPanel());

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1100, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}