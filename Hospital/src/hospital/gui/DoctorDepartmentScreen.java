package hospital.gui;

import hospital.Exception.HospitalException;
import hospital.facade.HospitalFacade;
import hospital.model.person.Doctor;
import hospital.model.person.Staff;
import hospital.model.setup.Department;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Owner: M2
// Admin screen: departments and their doctors
public class DoctorDepartmentScreen extends JPanel {
    private final HospitalFacade f;
    private final JComboBox<String> departmentBox = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Doctor", "Speciality", "Fee", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Ui.table(model);
    private ArrayList<Doctor> shown = new ArrayList<>(); // the doctors in the table, in the same order

    public DoctorDepartmentScreen(HospitalFacade f) {
        this.f = f;
        setLayout(new BorderLayout(0, 12));
        setBackground(Ui.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(new JLabel("Department:"));
        bar.add(departmentBox);
        bar.add(Ui.button("+ Add department", Ui.PRIMARY, e -> addDepartment()));
        bar.add(Ui.button("+ Add doctor", Ui.PRIMARY, e -> addDoctor()));
        bar.add(Ui.button("Deactivate doctor", Ui.DANGER, e -> deactivateDoctor()));

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Ui.title("Doctors & Departments"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        for (Department d : f.departments().getDepartments()) {
            departmentBox.addItem(d.getName());
        }
        departmentBox.addActionListener(e -> refresh());
        refresh();
    }

    // the names in the box have the same order as the departments list
    private Department selectedDepartment() {
        int index = departmentBox.getSelectedIndex();
        return index < 0 ? null : f.departments().getDepartments().get(index);
    }

    // shows the doctors of the selected department
    private void refresh() {
        model.setRowCount(0);
        Department department = selectedDepartment();
        if (department == null) return;

        shown = f.departments().getDoctorsByDepartmentId(department.getId());
        for (Doctor d : shown) {
            model.addRow(new Object[]{d.getId(), d.getName(), d.getSpeciality(), d.getConsultantFee(),
                    d.getActivity() ? "Active" : "Inactive"});
        }
    }

    private void addDepartment() {
        String name = JOptionPane.showInputDialog(this, "Department name:");
        if (name == null) return; // user pressed cancel
        if (name.isBlank()) { Ui.error(this, "Name is required."); return; }
        f.departments().addDepartment(name.trim());
        departmentBox.addItem(name.trim());
        departmentBox.setSelectedIndex(departmentBox.getItemCount() - 1);
    }

    // First the admin creates the doctor's account in the Users screen,
    // then here we give him a department, a speciality and a fee.
    private void addDoctor() {
        Department department = selectedDepartment();
        if (department == null) { Ui.error(this, "Add a department first."); return; }

        ArrayList<Doctor> newDoctors = new ArrayList<>();
        JComboBox<String> doctorBox = new JComboBox<>();
        for (Staff s : f.auth().listStaff()) {
            if (s instanceof Doctor && f.departments().getDepartmentByDoctorId(s.getId()) == null) {
                newDoctors.add((Doctor) s);
                doctorBox.addItem(s.getName());
            }
        }
        if (newDoctors.isEmpty()) {
            Ui.error(this, "No new doctors. Create a user with role Doctor in the Users screen first.");
            return;
        }

        JTextField speciality = new JTextField(15), fee = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        Ui.labeled(form, "Doctor", doctorBox);
        Ui.labeled(form, "Speciality", speciality);
        Ui.labeled(form, "Fee", fee);
        int answer = JOptionPane.showConfirmDialog(this, form, "Add doctor to " + department.getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        try {
            double feeNumber = Double.parseDouble(fee.getText().trim());
            if (speciality.getText().isBlank() || !(feeNumber > 0)) {
                Ui.error(this, "Speciality is required and the fee must be more than 0.");
                return;
            }
            Doctor doctor = newDoctors.get(doctorBox.getSelectedIndex());
            doctor.setSpeciality(speciality.getText().trim());
            doctor.setConsultantFee(feeNumber);
            f.departments().addDoctorToDepartment(doctor, department.getId());
            refresh();
        } catch (NumberFormatException e) { Ui.error(this, "Fee must be a number."); }
    }

    private void deactivateDoctor() {
        int row = table.getSelectedRow();
        if (row < 0) { Ui.error(this, "Select a doctor first."); return; }
        Doctor doctor = shown.get(table.convertRowIndexToModel(row));
        if (!Ui.confirm(this, "Deactivate " + doctor.getName() + "?")) return;
        try {
            f.auth().setActive(doctor.getId(), false); // stops the login
            f.departments().deactivateDoctor(doctor);  // stops new appointments
            refresh();
        } catch (HospitalException e) { Ui.error(this, e.getMessage()); }
    }
}
