package gui;

import exceptions.HospitalException;
import model.Prescription;
import model.PrescriptionItem;
import model.PrescriptionStatus;
import patterns.observer.PrescriptionListener;
import service.AccessPolicy;
import service.Actor;
import service.Permission;
import service.PrescriptionService;
import utils.Formats;
import utils.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Prescription list for pharmacists, doctors and administrators.
 * Buttons are enabled or disabled by the AccessPolicy (no role names hard-coded here).
 * It listens to PrescriptionService (Observer), so a new prescription appears without pressing Refresh.
 */
public class PrescriptionPanel extends JPanel implements PrescriptionListener {
    private static final long serialVersionUID = 1L;
    private static final String OPEN = "Open (pending work)";
    private static final String ALL = "All";

    private final transient PrescriptionService service;
    private final transient AccessPolicy policy;
    private final transient Actor actor;

    private final JComboBox<String> filter = new JComboBox<>();
    private final JTextField patientFilter = new JTextField(10);
    private final DefaultTableModel listModel =
            GuiTheme.readOnlyModel("Prescription", "Patient", "Doctor", "Created", "Status", "Items");
    private final DefaultTableModel itemModel = GuiTheme.readOnlyModel(
            "Medication", "Dosage", "Frequency", "Days", "Prescribed", "Dispensed", "Remaining");
    private final JTable listTable = GuiTheme.table(listModel);
    private final JTable itemTable = GuiTheme.table(itemModel);
    private final JButton dispenseButton = GuiTheme.primaryButton("Record dispense...");
    private final JButton rejectButton = GuiTheme.dangerButton("Reject...");
    private final JButton cancelButton = GuiTheme.secondaryButton("Cancel prescription...");
    private final Feedback.StatusBar status = new Feedback.StatusBar();
    private transient List<Prescription> shown = new ArrayList<>();

    public PrescriptionPanel(PrescriptionService service, AccessPolicy policy, Actor actor) {
        this.service = service;
        this.policy = policy;
        this.actor = actor;

        setLayout(new BorderLayout(10, 10));
        setBackground(GuiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        service.addListener(this); // Observer: refresh automatically on changes
        refresh();
    }

    private JPanel buildTop() {
        JPanel card = GuiTheme.card("Prescriptions");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row.setOpaque(false);
        row.add(GuiTheme.label("Show:"));
        filter.addItem(OPEN);
        filter.addItem(ALL);
        for (PrescriptionStatus s : PrescriptionStatus.values()) {
            filter.addItem(s.name());
        }
        filter.addActionListener(e -> refresh());
        row.add(filter);
        row.add(GuiTheme.label("Patient id:"));
        patientFilter.addActionListener(e -> refresh());
        row.add(patientFilter);
        JButton refresh = GuiTheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> refresh());
        row.add(refresh);
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JSplitPane buildCenter() {
        GuiTheme.colorStatusColumn(listTable, 4);
        listTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showItems();
            }
        });
        JPanel top = GuiTheme.card("Prescription list");
        top.add(new JScrollPane(listTable), BorderLayout.CENTER);
        JPanel bottom = GuiTheme.card("Medications of the selected prescription");
        bottom.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);
        return split;
    }

    private JPanel buildBottom() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(status, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        boolean canDispense = policy.isAllowed(actor, Permission.DISPENSE_PRESCRIPTION);
        boolean canCancel = policy.isAllowed(actor, Permission.CREATE_PRESCRIPTION);
        dispenseButton.addActionListener(e -> recordDispense());
        rejectButton.addActionListener(e -> reject());
        cancelButton.addActionListener(e -> cancel());
        if (canDispense) {
            buttons.add(rejectButton);
            buttons.add(dispenseButton);
        }
        if (canCancel) {
            buttons.add(cancelButton);
        }
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    // ================================================================== data

    public final void refresh() {
        try {
            List<Prescription> list = loadList();
            String patient = Validator.clean(patientFilter.getText());
            shown = new ArrayList<>();
            for (Prescription p : list) {
                if (patient.isEmpty() || p.getPatientId().equalsIgnoreCase(patient)) {
                    shown.add(p);
                }
            }
            listModel.setRowCount(0);
            for (Prescription p : shown) {
                listModel.addRow(new Object[]{p.getId(), p.getPatientId(), p.getDoctorId(),
                        Formats.dateTime(p.getCreatedAt()), p.getStatus(), p.getItems().size()});
            }
            itemModel.setRowCount(0);
            status.info(shown.isEmpty() ? "No prescriptions match this filter." : shown.size() + " prescription(s).");
            if (!shown.isEmpty()) {
                listTable.setRowSelectionInterval(0, 0); // show the first prescription's medications
            }
            updateButtons();
        } catch (HospitalException e) {
            status.error(Feedback.messageFor(e));
        }
    }

    private List<Prescription> loadList() throws HospitalException {
        String selected = String.valueOf(filter.getSelectedItem());
        if (OPEN.equals(selected)) {
            return service.getPending(actor);
        }
        List<Prescription> all = service.getAll(actor);
        if (ALL.equals(selected) || "null".equals(selected)) {
            return all;
        }
        PrescriptionStatus wanted = PrescriptionStatus.valueOf(selected);
        return all.stream().filter(p -> p.getStatus() == wanted).toList();
    }

    private Prescription selected() {
        int row = listTable.getSelectedRow();
        return row < 0 || row >= shown.size() ? null : shown.get(row);
    }

    private void showItems() {
        itemModel.setRowCount(0);
        Prescription p = selected();
        if (p != null) {
            for (PrescriptionItem i : p.getItems()) {
                itemModel.addRow(new Object[]{i.getMedicationName(), i.getDosage(), i.getFrequency(),
                        i.getDurationDays(), i.getQuantity(), i.getQuantityDispensed(), i.remaining()});
            }
        }
        updateButtons();
    }

    private void updateButtons() {
        Prescription p = selected();
        boolean open = p != null && p.getStatus().isOpen();
        dispenseButton.setEnabled(open);
        rejectButton.setEnabled(p != null && p.getStatus() == PrescriptionStatus.PENDING);
        cancelButton.setEnabled(p != null && p.getStatus() == PrescriptionStatus.PENDING);
    }

    // ================================================================== actions

    private void recordDispense() {
        Prescription p = selected();
        int itemRow = itemTable.getSelectedRow();
        if (p == null) {
            status.error("Select a prescription first.");
            return;
        }
        if (itemRow < 0) {
            status.error("Select the medication to dispense in the lower table.");
            return;
        }
        PrescriptionItem item = p.getItems().get(itemRow);
        String input = JOptionPane.showInputDialog(this,
                "Quantity of " + item.getMedicationName() + " to dispense (max " + item.remaining() + "):",
                "Record dispense", JOptionPane.QUESTION_MESSAGE);
        if (input == null) {
            return; // user cancelled
        }
        try {
            int quantity = Integer.parseInt(input.trim());
            Prescription updated = service.recordDispense(actor, p.getId(), item.getMedicationName(), quantity);
            status.success("Dispensed " + quantity + " x " + item.getMedicationName()
                    + ". Prescription is now " + updated.getStatus() + ".");
        } catch (NumberFormatException e) {
            status.error("Quantity must be a whole number.");
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    private void reject() {
        askReason("Reject prescription", "Reason for rejecting:", (p, reason) -> service.reject(actor, p.getId(), reason),
                "Prescription rejected.");
    }

    private void cancel() {
        askReason("Cancel prescription", "Reason for cancelling:", (p, reason) -> service.cancel(actor, p.getId(), reason),
                "Prescription cancelled.");
    }

    @FunctionalInterface
    private interface ReasonAction {
        Prescription apply(Prescription prescription, String reason) throws HospitalException;
    }

    private void askReason(String title, String question, ReasonAction action, String successMessage) {
        Prescription p = selected();
        if (p == null) {
            status.error("Select a prescription first.");
            return;
        }
        String reason = JOptionPane.showInputDialog(this, question, title, JOptionPane.QUESTION_MESSAGE);
        if (reason == null) {
            return;
        }
        try {
            action.apply(p, reason);
            status.success(successMessage);
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    // ================================================================== Observer callbacks

    @Override
    public void onPrescriptionCreated(Prescription prescription) {
        SwingUtilities.invokeLater(this::refresh);
    }

    @Override
    public void onPrescriptionStatusChanged(Prescription prescription, PrescriptionStatus previousStatus) {
        SwingUtilities.invokeLater(this::refresh);
    }

    /** Call when the panel is closed, so the service does not keep a dead listener. */
    public void dispose() {
        service.removeListener(this);
    }
}
