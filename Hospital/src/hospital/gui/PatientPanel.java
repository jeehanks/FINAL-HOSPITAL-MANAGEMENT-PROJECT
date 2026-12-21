package src.hospital.gui;

<<<<<<< HEAD
import src.hospital.Exception.HospitalException;
import src.hospital.facade.HospitalFacade;
import src.hospital.model.person.Patient;
import src.hospital.model.person.Role;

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
import java.util.*;
import java.util.List;

/** Patient directory: search, filter, register, edit, activate/deactivate. */
public class PatientPanel extends JPanel {
    private final HospitalFacade f;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone", "Age", "Emergency contact", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Ui.table(model);
    private final JTextField search = new JTextField(22);
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"All", "Active", "Inactive"});
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private List<Patient> shown = new ArrayList<>();

    public PatientPanel(HospitalFacade f) {
        this.f = f;
        Role r = f.auth().getCurrentUser().getRole();
        boolean canEdit = r == Role.ADMIN || r == Role.RECEPTIONIST;
        setLayout(new BorderLayout(0, 12)); setBackground(Ui.BG); setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); bar.setOpaque(false);
        search.getAccessibleContext().setAccessibleName("Search patients");
        bar.add(new JLabel("Search:")); bar.add(search); bar.add(new JLabel("Status:")); bar.add(filter);
        if (canEdit) {
            bar.add(Ui.button("+ Add patient", Ui.PRIMARY, e -> openForm(null)));
            bar.add(Ui.button("Edit", Ui.PRIMARY, e -> withSelected(this::openForm)));
            bar.add(Ui.button("Activate / Deactivate", Ui.DANGER, e -> withSelected(this::toggleActive)));
        }
        JPanel north = new JPanel(new BorderLayout(0, 10)); north.setOpaque(false);
        north.add(Ui.title("Patient Directory"), BorderLayout.NORTH); north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        center.add(new JScrollPane(table), "table");
        center.add(Ui.emptyState("No patients found. Try a different search or add a new patient."), "empty");
        add(center, BorderLayout.CENTER);

        Ui.onChange(search, this::refresh);
        filter.addActionListener(e -> refresh());
        refresh();
    }

    private void refresh() {
        try {
            shown = new ArrayList<>();
            model.setRowCount(0);
            for (Patient p : f.patients().search(search.getText())) {
                String sel = (String) filter.getSelectedItem();
                if ("Active".equals(sel) && !p.isActive() || "Inactive".equals(sel) && p.isActive()) continue;
                shown.add(p);
                model.addRow(new Object[]{p.getId(), p.getName(), p.getPhone(), p.getAge(), p.getEmergencyContact(),
                        p.isActive() ? "Active" : "Inactive"});
            }
            cards.show(center, shown.isEmpty() ? "empty" : "table");
        } catch (HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    private void withSelected(java.util.function.Consumer<Patient> action) {
        int row = table.getSelectedRow();
        if (row < 0) { Ui.error(this, "Select a patient in the table first."); return; }
        action.accept(shown.get(table.convertRowIndexToModel(row)));
    }

    private void toggleActive(Patient p) {
        boolean target = !p.isActive();
        if (!Ui.confirm(this, (target ? "Activate " : "Deactivate ") + p.getName() + "?")) return;
        try { f.patients().setActive(p.getId(), target); refresh(); }
        catch (HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    private void openForm(Patient ex) {
        JTextField name = new JTextField(ex == null ? "" : ex.getName(), 22);
        JTextField phone = new JTextField(ex == null ? "" : ex.getPhone());
        JTextField address = new JTextField(ex == null ? "" : ex.getAddress());
        JTextField dob = new JTextField(ex == null ? "" : ex.getDateOfBirth().toString());
        JTextField emergency = new JTextField(ex == null ? "" : ex.getEmergencyContact());
        JTextField allergies = new JTextField(ex == null ? "" : String.join(", ", ex.getAllergies()));
        while (true) {
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            Ui.labeled(form, "Full name *", name); Ui.labeled(form, "Phone *", phone); Ui.labeled(form, "Address *", address);
            Ui.labeled(form, "Date of birth (yyyy-MM-dd) *", dob); Ui.labeled(form, "Emergency contact *", emergency);
            Ui.labeled(form, "Allergies (comma separated)", allergies);
            int r = JOptionPane.showConfirmDialog(this, form, ex == null ? "Register patient" : "Edit patient " + ex.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;
            LocalDate d = null;
            try { d = LocalDate.parse(dob.getText().trim()); } catch (DateTimeParseException ignored) { /* validator reports it */ }
            List<String> errors = f.patients().validate(name.getText(), phone.getText(), address.getText(), d, emergency.getText());
            if (!errors.isEmpty()) { Ui.error(this, String.join("\n", errors)); continue; }
            List<String> al = new ArrayList<>();
            for (String s : allergies.getText().split(",")) if (!s.isBlank()) al.add(s.trim());
            try {
                if (ex == null) {
                    Patient p = f.patients().register(name.getText(), phone.getText(), address.getText(), d, emergency.getText(), al);
                    Ui.info(this, "Patient registered with ID " + p.getId());
                } else {
                    f.patients().edit(ex.getId(), name.getText(), phone.getText(), address.getText(), d, emergency.getText(), al);
                    Ui.info(this, "Patient updated.");
                }
                refresh(); return;
            } catch (HospitalException e) { Ui.error(this, e.getMessage()); } // keep dialog values so the user can retry
        }
    }
}
