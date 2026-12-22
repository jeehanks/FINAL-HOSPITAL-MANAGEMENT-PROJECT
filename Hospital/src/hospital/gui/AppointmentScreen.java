package hospital.gui;

import hospital.facade.HospitalFacade;
import hospital.model.appointment.Appointment;
import hospital.model.appointment.AppointmentStatus;
import hospital.model.person.Doctor;
import hospital.model.person.Patient;
import hospital.model.person.Role;
import hospital.service.ScheduleBook;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Owner: M2
// The table has 4 rows: row 0 = slot 0, row 1 = slot 1, row 2 = slot 2, row 3 = slot 3
public class AppointmentScreen extends JPanel {
    private final HospitalFacade f;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Slot", "Doctor", "Patient", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Ui.table(model);

    public AppointmentScreen(HospitalFacade f) {
        this.f = f;
        setLayout(new BorderLayout(0, 12));
        setBackground(Ui.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        if (f.auth().getCurrentUser().getRole() != Role.DOCTOR) { // a doctor can only look
            bar.add(Ui.button("Book", Ui.PRIMARY, e -> book()));
            bar.add(Ui.button("Reschedule", Ui.PRIMARY, e -> reschedule()));
            bar.add(Ui.button("Cancel appointment", Ui.DANGER, e -> cancel()));
            bar.add(Ui.button("Clear finished", Ui.DARK, e -> clearFinished()));
        }

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Ui.title("Appointments"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    // fills the table from ScheduleBook
    private void refresh() {
        model.setRowCount(0);
        for (int i = 0; i < 4; i++) {
            Appointment a = ScheduleBook.getAppointmentAt(i);
            if (a == null) {
                model.addRow(new Object[]{i, "-", "-", "FREE"});
            } else {
                model.addRow(new Object[]{i, a.getDoctor().getName(), a.getPatient().getName(), a.getStatus()});
            }
        }
    }

    // the appointment in the selected row (null if there isn't one)
    private Appointment selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return ScheduleBook.getAppointmentAt(table.convertRowIndexToModel(row));
    }

    private void book() {
        ArrayList<Doctor> doctors = new ArrayList<>();
        JComboBox<String> doctorBox = new JComboBox<>();
        for (Doctor d : f.departments().getDoctors()) {
            if (d.getActivity()) {
                doctors.add(d);
                doctorBox.addItem(d.getName() + " - " + d.getSpeciality());
            }
        }

        ArrayList<Patient> patients = new ArrayList<>();
        JComboBox<String> patientBox = new JComboBox<>();
        for (Patient p : f.patients().search("")) {
            if (p.isActive()) {
                patients.add(p);
                patientBox.addItem(p.getName());
            }
        }

        if (doctors.isEmpty() || patients.isEmpty()) {
            Ui.error(this, "Add a doctor and a patient first.");
            return;
        }

        JComboBox<Integer> slotBox = new JComboBox<>(new Integer[]{0, 1, 2, 3});
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        Ui.labeled(form, "Doctor", doctorBox);
        Ui.labeled(form, "Patient", patientBox);
        Ui.labeled(form, "Slot", slotBox);
        int answer = JOptionPane.showConfirmDialog(this, form, "Book appointment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        int slot = slotBox.getSelectedIndex();
        Appointment a = f.appointments().book(slot, doctors.get(doctorBox.getSelectedIndex()),
                patients.get(patientBox.getSelectedIndex()));
        refresh();

        if (a == null) {
            Ui.error(this, "All slots are full.");
        } else if (a.getTimeSlot() != slot) {
            Ui.info(this, "Slot " + slot + " is taken. Booked in slot " + a.getTimeSlot() + ".");
        }
    }

    private void reschedule() {
        Appointment a = selected();
        if (a == null) { Ui.error(this, "Select an appointment first."); return; }
        if (!f.appointments().reschedule(a)) {
            Ui.error(this, "Can't reschedule: no free slots, or the appointment is not BOOKED.");
        }
        refresh();
    }

    private void cancel() {
        Appointment a = selected();
        if (a == null) { Ui.error(this, "Select an appointment first."); return; }
        if (!Ui.confirm(this, "Cancel the appointment of " + a.getPatient().getName() + "?")) return;
        if (!f.appointments().cancel(a)) {
            Ui.error(this, "Can't cancel: the appointment is " + a.getStatus() + ".");
        }
        refresh();
    }

    // empties the slots of the appointments that are over, so they can be booked again
    private void clearFinished() {
        for (int i = 0; i < 4; i++) {
            Appointment a = ScheduleBook.getAppointmentAt(i);
            if (a != null && (a.getStatus() == AppointmentStatus.COMPLETED || a.getStatus() == AppointmentStatus.NO_SHOW)) {
                ScheduleBook.clearSlot(i);
            }
        }
        refresh();
    }
}
