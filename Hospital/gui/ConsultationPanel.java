package gui;

import exceptions.HospitalException;
import model.Consultation;
import model.Diagnosis;
import model.DiagnosisEntry;
import model.MedicalRecord;
import model.Prescription;
import model.TestRequest;
import model.Vitals;
import service.Actor;
import service.AppointmentInfo;
import service.ConsultationService;
import service.MedicalRecordService;
import service.MedicationCatalog;
import service.PrescriptionService;
import utils.Formats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultation workspace for the DOCTOR.
 * Left: patient summary and previous diagnoses. Right: forms to record the visit.
 * The panel contains NO business rules: it only calls ConsultationService and
 * PrescriptionService and shows the result or the error message.
 */
public class ConsultationPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient ConsultationService consultations;
    private final transient MedicalRecordService records;
    private final transient PrescriptionService prescriptions;
    private final transient MedicationCatalog catalog;
    private final transient Actor actor;

    // top bar
    private final JComboBox<AppointmentInfo> waiting = new JComboBox<>();
    private final JComboBox<Consultation> inProgress = new JComboBox<>();
    private final JButton startButton = GuiTheme.primaryButton("Start consultation");
    private final JButton openButton = GuiTheme.secondaryButton("Open");

    // patient side
    private final JLabel patientTitle = new JLabel("No consultation open");
    private final JLabel consultationInfo = GuiTheme.muted("Choose a waiting patient and press Start.");
    private final DefaultTableModel historyModel = GuiTheme.readOnlyModel("Date", "Diagnosis", "Consultation");

    // forms
    private final JTextArea symptoms = new JTextArea(3, 30);
    private final JTextField temperature = new JTextField(5);
    private final JTextField systolic = new JTextField(4);
    private final JTextField diastolic = new JTextField(4);
    private final JTextField heartRate = new JTextField(4);
    private final JTextField weight = new JTextField(5);
    private final JTextField diagnosisText = new JTextField(22);
    private final JTextField icdCode = new JTextField(7);
    private final DefaultTableModel diagnosisModel = GuiTheme.readOnlyModel("Diagnosis", "ICD");
    private final JTextArea notes = new JTextArea(3, 30);
    private final JTextField testName = new JTextField(22);
    private final DefaultTableModel testModel = GuiTheme.readOnlyModel("Test", "Status", "Reference");
    private final DefaultTableModel rxModel = GuiTheme.readOnlyModel("Prescription", "Status", "Medications");
    private final JButton completeButton = GuiTheme.primaryButton("Complete consultation");
    private final List<JButton> formButtons = new ArrayList<>();
    private final Feedback.StatusBar status = new Feedback.StatusBar();

    private transient Consultation current;

    public ConsultationPanel(ConsultationService consultations, MedicalRecordService records,
                             PrescriptionService prescriptions, MedicationCatalog catalog, Actor actor) {
        this.consultations = consultations;
        this.records = records;
        this.prescriptions = prescriptions;
        this.catalog = catalog;
        this.actor = actor;

        setLayout(new BorderLayout(10, 10));
        setBackground(GuiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildTopBar(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildPatientSide(), buildFormSide());
        split.setResizeWeight(0.3);
        split.setDividerLocation(330);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        setFormEnabled(false);
        refreshLists();
    }

    // ================================================================== layout

    private JPanel buildTopBar() {
        JPanel card = GuiTheme.card("Today's patients");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row.setOpaque(false);
        row.add(GuiTheme.label("Waiting (checked in):"));
        waiting.setPreferredSize(new Dimension(250, 28));
        waiting.setRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                                                                   int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof AppointmentInfo a) {
                    setText(a.id() + " - " + nameOf(a.patientId()) + " (" + a.patientId() + ")");
                }
                return this;
            }
        });
        row.add(waiting);
        startButton.addActionListener(e -> startConsultation());
        row.add(startButton);
        row.add(Box.createHorizontalStrut(18));
        row.add(GuiTheme.label("Continue open consultation:"));
        inProgress.setPreferredSize(new Dimension(250, 28));
        inProgress.setRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                                                                   int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Consultation c) {
                    setText(nameOf(c.getPatientId()) + " - started " + Formats.dateTime(c.getStartedAt()));
                }
                return this;
            }
        });
        row.add(inProgress);
        openButton.addActionListener(e -> openSelected());
        row.add(openButton);
        JButton refresh = GuiTheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> refreshLists());
        row.add(refresh);
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildPatientSide() {
        JPanel card = GuiTheme.card("Patient summary and history");
        patientTitle.setFont(GuiTheme.TITLE);
        patientTitle.setForeground(GuiTheme.PRIMARY_DARK);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(patientTitle);
        header.add(consultationInfo);
        card.add(header, BorderLayout.NORTH);

        JTable history = GuiTheme.table(historyModel);
        JPanel center = new JPanel(new BorderLayout(4, 4));
        center.setOpaque(false);
        center.add(GuiTheme.label("Previous diagnoses"), BorderLayout.NORTH);
        center.add(new JScrollPane(history), BorderLayout.CENTER);
        card.add(center, BorderLayout.CENTER);
        card.setMinimumSize(new Dimension(280, 200));
        return card;
    }

    /** A panel that always has the width of the scroll pane, so forms never need a horizontal scroll bar. */
    private static class FormColumn extends JPanel implements javax.swing.Scrollable {
        private static final long serialVersionUID = 1L;

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visible, int orientation, int direction) {
            return 80;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private JScrollPane buildFormSide() {
        JPanel forms = new FormColumn();
        forms.setLayout(new BoxLayout(forms, BoxLayout.Y_AXIS));
        forms.setOpaque(false);
        forms.add(symptomsCard());
        forms.add(Box.createVerticalStrut(8));
        forms.add(vitalsCard());
        forms.add(Box.createVerticalStrut(8));
        forms.add(diagnosisCard());
        forms.add(Box.createVerticalStrut(8));
        forms.add(notesCard());
        forms.add(Box.createVerticalStrut(8));
        forms.add(testsCard());
        forms.add(Box.createVerticalStrut(8));
        forms.add(prescriptionCard());
        JScrollPane scroll = new JScrollPane(forms, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Right-aligned row that holds the action button(s) of a card. */
    private JPanel buttonRow(JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        row.setOpaque(false);
        for (JButton button : buttons) {
            row.add(button);
        }
        return row;
    }

    /** Label on the left, field that grows in the middle. */
    private JPanel labeledField(String label, java.awt.Component field) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(GuiTheme.label(label), BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JPanel symptomsCard() {
        JPanel card = GuiTheme.card("Symptoms");
        symptoms.setLineWrap(true);
        symptoms.setWrapStyleWord(true);
        symptoms.setFont(GuiTheme.BASE);
        card.add(new JScrollPane(symptoms), BorderLayout.CENTER);
        card.add(buttonRow(saveButton("Save symptoms", this::saveSymptoms)), BorderLayout.SOUTH);
        return card;
    }

    private JPanel vitalsCard() {
        JPanel card = GuiTheme.card("Vital signs");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        row.setOpaque(false);
        row.add(GuiTheme.label("Temp (C)"));
        row.add(temperature);
        row.add(GuiTheme.label("BP"));
        row.add(systolic);
        row.add(GuiTheme.label("/"));
        row.add(diastolic);
        row.add(GuiTheme.label("Heart rate"));
        row.add(heartRate);
        row.add(GuiTheme.label("Weight (kg)"));
        row.add(weight);
        card.add(row, BorderLayout.CENTER);
        card.add(buttonRow(saveButton("Save vitals", this::saveVitals)), BorderLayout.SOUTH);
        return card;
    }

    private JPanel diagnosisCard() {
        JPanel card = GuiTheme.card("Diagnosis");
        JPanel inputs = new JPanel(new BorderLayout(8, 0));
        inputs.setOpaque(false);
        inputs.add(labeledField("Diagnosis", diagnosisText), BorderLayout.CENTER);
        JPanel icd = labeledField("ICD code (optional)", icdCode);
        inputs.add(icd, BorderLayout.EAST);
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(inputs, BorderLayout.CENTER);
        top.add(buttonRow(saveButton("Add diagnosis", this::addDiagnosis)), BorderLayout.SOUTH);
        card.add(top, BorderLayout.NORTH);
        JScrollPane pane = new JScrollPane(GuiTheme.table(diagnosisModel));
        pane.setPreferredSize(new Dimension(300, 80));
        card.add(pane, BorderLayout.CENTER);
        return card;
    }

    private JPanel notesCard() {
        JPanel card = GuiTheme.card("Doctor's notes");
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notes.setFont(GuiTheme.BASE);
        card.add(new JScrollPane(notes), BorderLayout.CENTER);
        card.add(buttonRow(saveButton("Save notes", this::saveNotes)), BorderLayout.SOUTH);
        return card;
    }

    private JPanel testsCard() {
        JPanel card = GuiTheme.card("Medical tests");
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(labeledField("Test (e.g. Blood count)", testName), BorderLayout.CENTER);
        top.add(saveButton("Request test", this::requestTest), BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);
        JScrollPane pane = new JScrollPane(GuiTheme.table(testModel));
        pane.setPreferredSize(new Dimension(300, 80));
        card.add(pane, BorderLayout.CENTER);
        return card;
    }

    private JPanel prescriptionCard() {
        JPanel card = GuiTheme.card("Prescriptions");
        JTable table = GuiTheme.table(rxModel);
        GuiTheme.colorStatusColumn(table, 1);
        JScrollPane pane = new JScrollPane(table);
        pane.setPreferredSize(new Dimension(300, 80));
        card.add(pane, BorderLayout.CENTER);
        card.add(buttonRow(saveButton("New prescription...", this::newPrescription)), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(status, BorderLayout.CENTER);
        completeButton.addActionListener(e -> completeConsultation());
        bar.add(completeButton, BorderLayout.EAST);
        return bar;
    }

    private JButton saveButton(String text, Runnable action) {
        JButton button = GuiTheme.secondaryButton(text);
        button.addActionListener(e -> action.run());
        formButtons.add(button);
        return button;
    }

    // ================================================================== actions

    private void startConsultation() {
        AppointmentInfo appointment = (AppointmentInfo) waiting.getSelectedItem();
        if (appointment == null) {
            status.error("No waiting patient selected.");
            return;
        }
        try {
            Consultation started = consultations.startConsultation(actor, appointment.id());
            load(started);
            refreshLists();
            status.success("Consultation started.");
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    private void openSelected() {
        Consultation selected = (Consultation) inProgress.getSelectedItem();
        if (selected == null) {
            status.error("No open consultation to continue.");
            return;
        }
        load(selected);
        status.info("Consultation reopened.");
    }

    private void saveSymptoms() {
        run("Symptoms saved.", () -> consultations.recordSymptoms(actor, current.getId(), symptoms.getText()));
    }

    private void saveVitals() {
        try {
            double t = Double.parseDouble(temperature.getText().trim());
            int sys = Integer.parseInt(systolic.getText().trim());
            int dia = Integer.parseInt(diastolic.getText().trim());
            int hr = Integer.parseInt(heartRate.getText().trim());
            double w = Double.parseDouble(weight.getText().trim());
            List<String> problems = Vitals.validate(t, sys, dia, hr, w); // ordinary validation
            if (!problems.isEmpty()) {
                status.error(String.join(" ", problems));
                Feedback.warn(this, String.join("\n", problems));
                return;
            }
            Vitals vitals = new Vitals(t, sys, dia, hr, w);
            run("Vital signs saved.", () -> consultations.recordVitals(actor, current.getId(), vitals));
        } catch (NumberFormatException e) {
            status.error("Vital signs must be numbers (use a dot for decimals).");
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    private void addDiagnosis() {
        try {
            Diagnosis diagnosis = new Diagnosis(diagnosisText.getText(), icdCode.getText());
            if (run("Diagnosis added.", () -> consultations.addDiagnosis(actor, current.getId(), diagnosis))) {
                diagnosisText.setText("");
                icdCode.setText("");
            }
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    private void saveNotes() {
        run("Notes saved.", () -> consultations.recordNotes(actor, current.getId(), notes.getText()));
    }

    private void requestTest() {
        if (run("Test requested.", () -> consultations.requestTest(actor, current.getId(), testName.getText()))) {
            testName.setText("");
            boolean queued = current.getTestRequests().stream()
                    .anyMatch(t -> t.getStatus() == model.TestStatus.QUEUED);
            if (queued) {
                status.info("\u26A0 Test saved, but the laboratory system is offline. It is marked QUEUED.");
            }
        }
    }

    private void newPrescription() {
        if (current == null) {
            return;
        }
        PrescriptionFormDialog dialog = new PrescriptionFormDialog(SwingUtilities.getWindowAncestor(this),
                prescriptions, catalog, actor, current.getId());
        dialog.setVisible(true);
        Prescription created = dialog.getCreated();
        if (created != null) {
            reloadCurrent();
            status.success("Prescription " + created.getId() + " created and sent to the pharmacy.");
        }
    }

    private void completeConsultation() {
        if (current == null) {
            return;
        }
        if (!Feedback.confirm(this, "Complete this consultation?\nIt cannot be changed afterwards.",
                "Complete consultation")) {
            return;
        }
        try {
            Consultation done = consultations.completeConsultation(actor, current.getId());
            load(done);
            refreshLists();
            status.success("Consultation completed. The appointment is now COMPLETED.");
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
        }
    }

    /**
     * Small helper: runs a service call, shows success or the error, then redraws the form.
     * Returns true when the call succeeded.
     */
    private boolean run(String successMessage, ServiceCall call) {
        if (current == null) {
            status.error("Open a consultation first.");
            return false;
        }
        try {
            current = call.execute();
            fillForms();
            status.success(successMessage);
            return true;
        } catch (HospitalException e) {
            Feedback.error(this, e);
            status.error(Feedback.messageFor(e));
            return false;
        }
    }

    @FunctionalInterface
    private interface ServiceCall {
        Consultation execute() throws HospitalException;
    }

    // ================================================================== showing data

    private void load(Consultation consultation) {
        this.current = consultation;
        try {
            patientTitle.setText(records.patientName(consultation.getPatientId())
                    + "  (" + consultation.getPatientId() + ")");
            loadHistory(consultation);
        } catch (HospitalException e) {
            status.error(Feedback.messageFor(e));
        }
        fillForms();
    }

    private void loadHistory(Consultation consultation) throws HospitalException {
        historyModel.setRowCount(0);
        MedicalRecord record = records.getRecord(actor, consultation.getPatientId());
        for (DiagnosisEntry entry : record.getAllDiagnoses()) {
            if (!entry.consultationId().equals(consultation.getId())) {
                historyModel.addRow(new Object[]{Formats.dateTime(entry.date()),
                        entry.diagnosis().toString(), entry.consultationId()});
            }
        }
    }

    private void reloadCurrent() {
        try {
            load(consultations.getConsultation(actor, current.getId()));
        } catch (HospitalException e) {
            status.error(Feedback.messageFor(e));
        }
    }

    private void fillForms() {
        if (current == null) {
            return;
        }
        boolean open = current.isInProgress();
        consultationInfo.setText("Consultation " + current.getId() + " - " + current.getStatus()
                + " - started " + Formats.dateTime(current.getStartedAt()));
        symptoms.setText(current.getSymptoms());
        notes.setText(current.getNotes());
        current.getVitals().ifPresentOrElse(v -> {
            temperature.setText(String.valueOf(v.getTemperatureC()));
            systolic.setText(String.valueOf(v.getSystolic()));
            diastolic.setText(String.valueOf(v.getDiastolic()));
            heartRate.setText(String.valueOf(v.getHeartRate()));
            weight.setText(String.valueOf(v.getWeightKg()));
        }, () -> {
            temperature.setText("");
            systolic.setText("");
            diastolic.setText("");
            heartRate.setText("");
            weight.setText("");
        });

        diagnosisModel.setRowCount(0);
        for (Diagnosis d : current.getDiagnoses()) {
            diagnosisModel.addRow(new Object[]{d.getDescription(), d.getIcdCode()});
        }
        testModel.setRowCount(0);
        for (TestRequest t : current.getTestRequests()) {
            testModel.addRow(new Object[]{t.getTestName(), t.getStatus(), t.getExternalReference()});
        }
        rxModel.setRowCount(0);
        try {
            for (Prescription p : prescriptions.getByConsultation(actor, current.getId())) {
                StringBuilder meds = new StringBuilder();
                p.getItems().forEach(i -> meds.append(meds.length() == 0 ? "" : ", ").append(i.getMedicationName()));
                rxModel.addRow(new Object[]{p.getId(), p.getStatus(), meds.toString()});
            }
        } catch (HospitalException e) {
            status.error(Feedback.messageFor(e));
        }
        setFormEnabled(open);
    }

    private void setFormEnabled(boolean enabled) {
        for (JButton button : formButtons) {
            button.setEnabled(enabled && current != null);
        }
        completeButton.setEnabled(enabled && current != null);
        for (javax.swing.text.JTextComponent field : new javax.swing.text.JTextComponent[]{symptoms, notes,
                temperature, systolic, diastolic, heartRate, weight, diagnosisText, icdCode, testName}) {
            field.setEditable(enabled);
        }
    }

    /** Reloads the "waiting" and "in progress" lists from the services. */
    public final void refreshLists() {
        try {
            waiting.setModel(new DefaultComboBoxModel<>(
                    consultations.getWaitingAppointments(actor).toArray(new AppointmentInfo[0])));
            inProgress.setModel(new DefaultComboBoxModel<>(
                    consultations.findInProgress(actor).toArray(new Consultation[0])));
            startButton.setEnabled(waiting.getItemCount() > 0);
            openButton.setEnabled(inProgress.getItemCount() > 0);
            if (waiting.getItemCount() == 0) {
                status.info("No patients are waiting right now.");
            }
        } catch (HospitalException e) {
            status.error(Feedback.messageFor(e));
        }
    }

    /** Patient name for lists; falls back to the id if the name cannot be found. */
    private String nameOf(String patientId) {
        try {
            return records.patientName(patientId);
        } catch (HospitalException e) {
            return patientId;
        }
    }

    /** Lets other code (and tests) see which consultation is open. */
    public Consultation getCurrentConsultation() {
        return current;
    }

    /**
     * Opens a consultation in the workspace. Other screens can call this, for example
     * Member 2's queue screen right after "Call next".
     */
    public void openConsultation(Consultation consultation) {
        load(consultation);
        status.info("Consultation opened.");
    }
}
