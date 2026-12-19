package gui;

import exceptions.HospitalException;
import model.Consultation;
import model.DiagnosisEntry;
import model.MedicalRecord;
import model.Prescription;
import model.TestRequest;
import service.Actor;
import service.MedicalRecordService;
import utils.Formats;
import utils.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Patient medical file viewer (read only): consultations, diagnosis timeline, prescriptions.
 * Used by doctors and administrators. Contains no business rules.
 */
public class MedicalRecordPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient MedicalRecordService records;
    private final transient Actor actor;

    private final JTextField patientIdField = new JTextField(12);
    private final JLabel patientTitle = new JLabel("No patient loaded");
    private final JLabel summary = GuiTheme.muted("Enter a patient id and press Open file.");
    private final DefaultTableModel consultationModel =
            GuiTheme.readOnlyModel("Started", "Doctor", "Status", "Diagnoses", "Consultation");
    private final DefaultTableModel diagnosisModel = GuiTheme.readOnlyModel("Date", "Diagnosis", "Doctor", "Consultation");
    private final DefaultTableModel prescriptionModel =
            GuiTheme.readOnlyModel("Prescription", "Created", "Status", "Medications");
    private final JTextArea details = new JTextArea();
    private final Feedback.StatusBar status = new Feedback.StatusBar();
    private transient List<Consultation> shown = List.of();

    public MedicalRecordPanel(MedicalRecordService records, Actor actor) {
        this.records = records;
        this.actor = actor;

        setLayout(new BorderLayout(10, 10));
        setBackground(GuiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildTop(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private JPanel buildTop() {
        JPanel card = GuiTheme.card("Patient medical file");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row.setOpaque(false);
        row.add(GuiTheme.label("Patient id:"));
        row.add(patientIdField);
        JButton open = GuiTheme.primaryButton("Open file");
        open.addActionListener(e -> openFile());
        patientIdField.addActionListener(e -> openFile());
        row.add(open);
        patientTitle.setFont(GuiTheme.TITLE);
        patientTitle.setForeground(GuiTheme.PRIMARY_DARK);
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        info.add(patientTitle, BorderLayout.NORTH);
        info.add(summary, BorderLayout.SOUTH);
        card.add(row, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(GuiTheme.BOLD);

        JTable consultationTable = GuiTheme.table(consultationModel);
        GuiTheme.colorStatusColumn(consultationTable, 2);
        consultationTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails(consultationTable.getSelectedRow());
            }
        });
        details.setEditable(false);
        details.setFont(GuiTheme.BASE);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(consultationTable), new JScrollPane(details));
        split.setResizeWeight(0.5);
        split.setBorder(null);
        tabs.addTab("Consultations", split);

        tabs.addTab("Diagnosis timeline", new JScrollPane(GuiTheme.table(diagnosisModel)));

        JTable rxTable = GuiTheme.table(prescriptionModel);
        GuiTheme.colorStatusColumn(rxTable, 2);
        tabs.addTab("Prescriptions", new JScrollPane(rxTable));
        return tabs;
    }

    /** Opens the file of the patient typed in the field. */
    public void openFile() {
        String patientId = Validator.clean(patientIdField.getText());
        if (patientId.isEmpty()) {
            status.error("Enter a patient id.");
            return;
        }
        loadPatient(patientId);
    }

    /** Opens the file of the given patient (also used by other screens). */
    public final void loadPatient(String patientId) {
        patientIdField.setText(patientId);
        try {
            MedicalRecord record = records.getRecord(actor, patientId);
            patientTitle.setText(records.patientName(patientId) + "  (" + patientId + ")");
            shown = record.getConsultationsNewestFirst();
            fillConsultations();
            fillDiagnoses(record.getAllDiagnoses());
            fillPrescriptions(records.getPreviousPrescriptions(actor, patientId));
            summary.setText(shown.size() + " consultation(s), "
                    + record.getAllDiagnoses().size() + " diagnosis(es).");
            details.setText(shown.isEmpty() ? "This patient has no consultations yet." : "Select a consultation to see details.");
            status.success("Medical file opened.");
        } catch (HospitalException e) {
            clear();
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    private void clear() {
        patientTitle.setText("No patient loaded");
        summary.setText("Enter a patient id and press Open file.");
        consultationModel.setRowCount(0);
        diagnosisModel.setRowCount(0);
        prescriptionModel.setRowCount(0);
        details.setText("");
        shown = List.of();
    }

    private void fillConsultations() {
        consultationModel.setRowCount(0);
        for (Consultation c : shown) {
            StringBuilder diagnoses = new StringBuilder();
            c.getDiagnoses().forEach(d -> diagnoses.append(diagnoses.length() == 0 ? "" : "; ").append(d));
            consultationModel.addRow(new Object[]{Formats.dateTime(c.getStartedAt()), c.getDoctorId(),
                    c.getStatus(), diagnoses.length() == 0 ? "-" : diagnoses.toString(), c.getId()});
        }
    }

    private void fillDiagnoses(List<DiagnosisEntry> entries) {
        diagnosisModel.setRowCount(0);
        for (DiagnosisEntry e : entries) {
            diagnosisModel.addRow(new Object[]{Formats.dateTime(e.date()), e.diagnosis().toString(),
                    e.doctorId(), e.consultationId()});
        }
    }

    private void fillPrescriptions(List<Prescription> list) {
        prescriptionModel.setRowCount(0);
        for (Prescription p : list) {
            StringBuilder meds = new StringBuilder();
            p.getItems().forEach(i -> meds.append(meds.length() == 0 ? "" : ", ").append(i.getMedicationName()));
            prescriptionModel.addRow(new Object[]{p.getId(), Formats.dateTime(p.getCreatedAt()), p.getStatus(),
                    meds.toString()});
        }
    }

    private void showDetails(int row) {
        if (row < 0 || row >= shown.size()) {
            return;
        }
        Consultation c = shown.get(row);
        StringBuilder text = new StringBuilder();
        text.append("Consultation ").append(c.getId()).append(" (").append(c.getStatus()).append(")\n");
        text.append("Doctor: ").append(c.getDoctorId()).append("   Appointment: ").append(c.getAppointmentId()).append('\n');
        text.append("Started: ").append(Formats.dateTime(c.getStartedAt()))
                .append("   Completed: ").append(Formats.dateTime(c.getCompletedAt())).append("\n\n");
        text.append("Symptoms: ").append(c.getSymptoms().isEmpty() ? "-" : c.getSymptoms()).append('\n');
        text.append("Vital signs: ").append(c.getVitals().map(Object::toString).orElse("-")).append('\n');
        text.append("Diagnoses: ");
        if (c.getDiagnoses().isEmpty()) {
            text.append('-');
        }
        c.getDiagnoses().forEach(d -> text.append("\n   - ").append(d));
        text.append("\nTests: ");
        if (c.getTestRequests().isEmpty()) {
            text.append('-');
        }
        for (TestRequest t : c.getTestRequests()) {
            text.append("\n   - ").append(t);
        }
        text.append("\nPrescriptions: ").append(c.getPrescriptionIds().isEmpty() ? "-" : String.join(", ", c.getPrescriptionIds()));
        text.append("\nNotes: ").append(c.getNotes().isEmpty() ? "-" : c.getNotes());
        details.setText(text.toString());
        details.setCaretPosition(0);
    }
}
