package gui;

import exceptions.HospitalException;
import model.Prescription;
import model.PrescriptionItem;
import service.Actor;
import service.MedicationCatalog;
import service.PrescriptionService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/** Dialog where the doctor builds a prescription (medication lines) and saves it. */
public class PrescriptionFormDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final transient PrescriptionService prescriptionService;
    private final transient Actor actor;
    private final String consultationId;

    private final JComboBox<String> medication = new JComboBox<>();
    private final JTextField dosage = new JTextField(10);
    private final JTextField frequency = new JTextField(10);
    private final JSpinner days = new JSpinner(new SpinnerNumberModel(5, 1, 365, 1));
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(10, 1, 1000, 1));
    private final JTextField instructions = new JTextField(20);
    private final DefaultTableModel tableModel = GuiTheme.readOnlyModel(
            "Medication", "Dosage", "Frequency", "Days", "Qty", "Instructions");
    private final JTable table = GuiTheme.table(tableModel);
    private final transient List<PrescriptionItem> items = new ArrayList<>();
    private final Feedback.StatusBar status = new Feedback.StatusBar();
    private transient Prescription created;

    public PrescriptionFormDialog(Window owner, PrescriptionService prescriptionService, MedicationCatalog catalog,
                                  Actor actor, String consultationId) {
        super(owner, "New prescription", ModalityType.APPLICATION_MODAL);
        this.prescriptionService = prescriptionService;
        this.actor = actor;
        this.consultationId = consultationId;

        medication.setEditable(true);
        medication.setFont(GuiTheme.BASE);
        for (String name : catalog.medicationNames()) {
            medication.addItem(name);
        }
        medication.setSelectedItem("");

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(GuiTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(buildForm(), BorderLayout.NORTH);
        root.add(buildTableCard(), BorderLayout.CENTER);
        root.add(buildButtons(), BorderLayout.SOUTH);
        setContentPane(root);
        setSize(760, 520);
        setLocationRelativeTo(owner);
    }

    /** The prescription saved by this dialog, or null if the doctor cancelled. */
    public Prescription getCreated() {
        return created;
    }

    private JPanel buildForm() {
        JPanel card = GuiTheme.card("Add a medication");
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(grid, c, 0, "Medication", medication, "Dosage (e.g. 500 mg)", dosage);
        addRow(grid, c, 1, "Frequency (e.g. 3 times daily)", frequency, "Duration (days)", days);
        addRow(grid, c, 2, "Quantity (units to dispense)", quantity, "Instructions", instructions);

        javax.swing.JButton add = GuiTheme.secondaryButton("Add medication");
        add.addActionListener(e -> addItem());
        javax.swing.JButton remove = GuiTheme.secondaryButton("Remove selected");
        remove.addActionListener(e -> removeSelected());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(remove);
        buttons.add(add);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 4;
        grid.add(buttons, c);

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private void addRow(JPanel grid, GridBagConstraints c, int row, String label1, java.awt.Component field1,
                        String label2, java.awt.Component field2) {
        c.gridy = row;
        c.gridwidth = 1;
        c.gridx = 0;
        c.weightx = 0;
        grid.add(GuiTheme.label(label1), c);
        c.gridx = 1;
        c.weightx = 1;
        grid.add(field1, c);
        c.gridx = 2;
        c.weightx = 0;
        grid.add(GuiTheme.label(label2), c);
        c.gridx = 3;
        c.weightx = 1;
        grid.add(field2, c);
    }

    private JPanel buildTableCard() {
        JPanel card = GuiTheme.card("Medications in this prescription");
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(GuiTheme.emptyHint("No medication added yet."), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildButtons() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(status, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        javax.swing.JButton cancel = GuiTheme.secondaryButton("Cancel");
        cancel.addActionListener(e -> dispose());
        javax.swing.JButton save = GuiTheme.primaryButton("Create prescription");
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    private void addItem() {
        String name = String.valueOf(medication.getEditor().getItem());
        int d = (Integer) days.getValue();
        int q = (Integer) quantity.getValue();
        // ordinary validation first: no exception needed for bad input
        List<String> problems = PrescriptionItem.validate(name, dosage.getText(), frequency.getText(),
                d, q, instructions.getText());
        if (!problems.isEmpty()) {
            status.error(String.join(" ", problems));
            return;
        }
        for (PrescriptionItem existing : items) {
            if (existing.getMedicationName().equalsIgnoreCase(name.trim())) {
                status.error(name.trim() + " is already in this prescription.");
                return;
            }
        }
        try {
            PrescriptionItem item = new PrescriptionItem(name, dosage.getText(), frequency.getText(), d, q,
                    instructions.getText());
            items.add(item);
            tableModel.addRow(new Object[]{item.getMedicationName(), item.getDosage(), item.getFrequency(),
                    item.getDurationDays(), item.getQuantity(), item.getInstructions()});
            medication.setSelectedItem("");
            dosage.setText("");
            frequency.setText("");
            instructions.setText("");
            status.success("Added " + item.getMedicationName() + ".");
        } catch (HospitalException e) {
            status.error(Feedback.messageFor(e));
        }
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            status.error("Select a medication in the table first.");
            return;
        }
        items.remove(row);
        tableModel.removeRow(row);
        status.info("Medication removed.");
    }

    private void save() {
        if (items.isEmpty()) {
            status.error("Add at least one medication first.");
            return;
        }
        try {
            created = prescriptionService.createPrescription(actor, consultationId, new ArrayList<>(items));
            dispose();
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }
}
