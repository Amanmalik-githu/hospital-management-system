package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.DbUtil;

public class BillPanel extends CrudPanel {
    public BillPanel() {
        super("bills",
            new String[]{"Patient ID", "Consultation", "Medicine", "Room", "Total (auto)", "Date (yyyy-mm-dd)"},
            new String[]{"patient_id", "consultation", "medicine", "room", "total", "bill_date"},
            "SELECT b.id, b.patient_id, b.consultation, b.medicine, b.room, b.total, b.bill_date, p.name AS patient "
          + "FROM bills b JOIN patients p ON p.id = b.patient_id ORDER BY b.id DESC");
        fields[4].setEditable(false);
        fields[4].setBackground(new Color(236, 239, 241));

        JButton printBtn = Theme.button("Print Bill", Theme.PRIMARY_DARK);
        printBtn.addActionListener(e -> showBill());
        extra.add(printBtn);
    }

    @Override protected void beforeSave() {
        fields[4].setText(String.valueOf(num(1) + num(2) + num(3)));
    }

    private double num(int i) {
        try { return Double.parseDouble(fields[i].getText().trim()); }
        catch (Exception e) { return 0; }
    }

    private String nz(Object o) {
        if (o == null) return "-";
        return o.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String info(String name, Object v) {
        return "<tr><td width='35%'><b>" + name + "</b></td><td>" + nz(v) + "</td></tr>";
    }

    private String amount(String name, Object v) {
        return "<tr><td>" + name + "</td><td align='right'>" + nz(v) + "</td></tr>";
    }

    private void showBill() {
        if (selectedId < 0) { msg("Pehle table se bill select karo"); return; }
        try {
            DefaultTableModel m = DbUtil.query(
                "SELECT b.id, b.bill_date, b.consultation, b.medicine, b.room, b.total, "
              + "p.id, p.name, p.age, p.gender, p.phone, p.address, p.disease "
              + "FROM bills b JOIN patients p ON p.id = b.patient_id WHERE b.id = ?", selectedId);
            if (m.getRowCount() == 0) { msg("Bill nahi mila"); return; }
            Object[] v = new Object[13];
            for (int i = 0; i < 13; i++) v[i] = m.getValueAt(0, i);

            String html = "<html><body>"
                + "<table width='100%'><tr><td align='center'>"
                + "<font size='6' color='#00796B'><b>Hospital Management System</b></font><br>"
                + "<font size='4'>Patient Bill / Invoice</font></td></tr></table><hr>"
                + "<table width='100%'><tr><td><b>Bill No: </b>" + nz(v[0]) + "</td>"
                + "<td align='right'><b>Date: </b>" + nz(v[1]) + "</td></tr></table><br>"
                + "<table width='100%' border='1' cellpadding='6' cellspacing='0'>"
                + "<tr bgcolor='#E0F2F1'><td colspan='2'><b>Patient Details</b></td></tr>"
                + info("Patient ID", v[6]) + info("Name", v[7])
                + info("Age / Gender", nz(v[8]) + " / " + nz(v[9]))
                + info("Phone", v[10]) + info("Address", v[11]) + info("Disease", v[12])
                + "</table><br>"
                + "<table width='100%' border='1' cellpadding='6' cellspacing='0'>"
                + "<tr bgcolor='#00796B'><td><font color='white'><b>Description</b></font></td>"
                + "<td align='right'><font color='white'><b>Amount (Rs.)</b></font></td></tr>"
                + amount("Consultation Fee", v[2]) + amount("Medicine Charges", v[3])
                + amount("Room Charges", v[4])
                + "<tr bgcolor='#E0F2F1'><td><b>TOTAL</b></td><td align='right'><b>" + nz(v[5]) + "</b></td></tr>"
                + "</table><br><br><br>"
                + "<table width='100%'><tr><td>Patient Signature</td>"
                + "<td align='right'>Authorised Signature</td></tr></table><br>"
                + "<center><i>Thank you. Get well soon!</i></center></body></html>";

            JEditorPane pane = new JEditorPane("text/html", html);
            pane.setEditable(false);

            JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Bill Preview",
                    Dialog.ModalityType.APPLICATION_MODAL);
            JButton print = Theme.button("Print", Theme.GREEN);
            JButton close = Theme.button("Close", Theme.GREY);
            print.addActionListener(e -> {
                try { pane.print(); }
                catch (Exception ex) { msg("Print error: " + ex.getMessage()); }
            });
            close.addActionListener(e -> d.dispose());

            JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
            bar.add(print); bar.add(close);
            d.setLayout(new BorderLayout());
            d.add(new JScrollPane(pane), BorderLayout.CENTER);
            d.add(bar, BorderLayout.SOUTH);
            d.setSize(700, 720);
            d.setLocationRelativeTo(this);
            d.setVisible(true);
        } catch (Exception ex) {
            msg("Error: " + ex.getMessage());
        }
    }
}