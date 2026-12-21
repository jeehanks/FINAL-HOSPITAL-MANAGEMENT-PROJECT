package src.hospital.gui;

<<<<<<< HEAD
import src.hospital.Exception.HospitalException;
import src.hospital.facade.HospitalFacade;
import src.hospital.model.person.Role;
import src.hospital.model.person.Staff;
=======
import hospital.Exception.HospitalException;
import hospital.facade.HospitalFacade;
import hospital.model.person.*;

>>>>>>> ae21bf7e6191584d83cfcfa6eb98509e84c88ff6
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Administrator screen: manage system users. */
public class AdminPanel extends JPanel {
    private final HospitalFacade f;
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Username", "Role", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Ui.table(model);
    private List<Staff> shown = new ArrayList<>();

    public AdminPanel(HospitalFacade f) {
        this.f = f;
        setLayout(new BorderLayout(0, 12)); setBackground(Ui.BG); setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); bar.setOpaque(false);
        bar.add(Ui.button("+ Add user", Ui.PRIMARY, e -> addUser()));
        bar.add(Ui.button("Activate / Deactivate", Ui.DANGER, e -> toggle()));
        JPanel north = new JPanel(new BorderLayout(0, 10)); north.setOpaque(false);
        north.add(Ui.title("User Administration"), BorderLayout.NORTH); north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH); add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        try {
            shown = f.auth().listStaff(); model.setRowCount(0);
            for (Staff s : shown) model.addRow(new Object[]{s.getId(), s.getName(), s.getUsername(), s.getRole().label(), s.isActive() ? "Active" : "Inactive"});
        } catch (HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    private void toggle() {
        int row = table.getSelectedRow();
        if (row < 0) { Ui.error(this, "Select a user first."); return; }
        Staff s = shown.get(table.convertRowIndexToModel(row));
        if (!Ui.confirm(this, (s.isActive() ? "Deactivate " : "Activate ") + s.getName() + "?")) return;
        try { f.auth().setActive(s.getId(), !s.isActive()); refresh(); }
        catch (HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    private void addUser() {
        JComboBox<Role> role = new JComboBox<>(Role.values());
        JTextField name = new JTextField(20), phone = new JTextField(), address = new JTextField(), dob = new JTextField(),
                user = new JTextField();
        JPasswordField pass = new JPasswordField();
        while (true) {
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            Ui.labeled(form, "Role *", role); Ui.labeled(form, "Full name *", name); Ui.labeled(form, "Phone", phone);
            Ui.labeled(form, "Address", address); Ui.labeled(form, "Date of birth (yyyy-MM-dd) *", dob);
            Ui.labeled(form, "Username *", user); Ui.labeled(form, "Password * (min 6)", pass);
            if (JOptionPane.showConfirmDialog(this, form, "Add user", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            LocalDate d = null;
            try { d = LocalDate.parse(dob.getText().trim()); } catch (DateTimeParseException ignored) { /* reported by service */ }
            try {
                f.auth().addStaff((Role) role.getSelectedItem(), name.getText(), phone.getText(), address.getText(), d,
                        user.getText(), new String(pass.getPassword()));
                Ui.info(this, "User created."); refresh(); return;
            } catch (HospitalException e) { Ui.error(this, e.getMessage()); }
        }
    }
}
