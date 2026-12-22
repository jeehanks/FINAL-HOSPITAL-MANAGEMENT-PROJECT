package hospital.gui;

import hospital.Exception.HospitalException;
import hospital.facade.HospitalFacade;
import hospital.model.appointment.Appointment;
import hospital.model.billing.*;
import hospital.model.person.Patient;
import hospital.persistence.FileRepository;
import hospital.persistence.Repository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Owner: M4
/** Create invoices, take payments and cancel unpaid invoices. */
public class BillingScreen extends JPanel {
    private final Repository<Invoice> invoices = new FileRepository<>("data/invoices.dat");
    private final HospitalFacade f;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Invoice", "Patient", "Subtotal", "Discount", "Total", "Paid", "Remaining", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Ui.table(model);
    private List<Invoice> shown = new ArrayList<>();

    public BillingScreen(HospitalFacade f) {
        this.f = f;
        setLayout(new BorderLayout(0, 12));
        setBackground(Ui.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(Ui.button("+ New invoice", Ui.PRIMARY, e -> newInvoice()));
        bar.add(Ui.button("Record payment", Ui.PRIMARY, e -> pay()));
        bar.add(Ui.button("Cancel invoice", Ui.DANGER, e -> cancel()));
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Ui.title("Billing"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        try {
            shown = invoices.findAll();
            model.setRowCount(0);
            for (Invoice i : shown) {
                String status = i.getState().name();
                model.addRow(new Object[]{i.getId(), i.getAppointment().getPatient().getName(),
                        money(i.getSubtotal()), money(i.getDiscountAmount()), money(i.getTotal()), money(i.getPaid()),
                        money("CANCELLED".equals(status) ? 0 : i.getRemaining()), status});
            }
        } catch (HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    private void newInvoice() {
        JComboBox<String> patient = new JComboBox<>();
        List<Patient> patients = new ArrayList<>();
        try {
            for (Patient p : f.patients().search("")) {
                if (!p.isActive()) continue;
                patients.add(p);
                patient.addItem(p.getId() + " - " + p.getName());
            }
        } catch (HospitalException e) { Ui.error(this, e.getMessage()); return; }
        if (patients.isEmpty()) { Ui.error(this, "Register a patient first."); return; }

        JTextArea items = new JTextArea(6, 30);
        JTextField discount = new JTextField("0", 5);
        JPanel top = new JPanel(new GridLayout(0, 2, 8, 8));
        Ui.labeled(top, "Patient", patient);
        Ui.labeled(top, "Discount %", discount);
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.add(top, BorderLayout.NORTH);
        form.add(new JScrollPane(items), BorderLayout.CENTER);
        form.add(new JLabel("One item per line: description, quantity, unit price"), BorderLayout.SOUTH);

        while (JOptionPane.showConfirmDialog(this, form, "New invoice", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                // No appointment screen yet, so the appointment only carries the patient.
                Appointment a = new Appointment(0, 0, null, patients.get(patient.getSelectedIndex()));
                String id = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                InvoiceBuilder builder = new InvoiceBuilder(id, a);
                for (String line : items.getText().split("\n")) {
                    if (line.isBlank()) continue;
                    String[] x = line.split(",");
                    if (x.length != 3 || x[0].isBlank()) throw new IllegalArgumentException("Check this line: " + line);
                    int qty = Integer.parseInt(x[1].trim());
                    double price = Double.parseDouble(x[2].trim());
                    if (qty <= 0 || !(price > 0) || Double.isInfinite(price))
                        throw new IllegalArgumentException("Quantity and price must be above 0.");
                    builder.addItem(x[0].trim(), qty, price);
                }
                if (builder.getItems().isEmpty()) throw new IllegalArgumentException("Add at least one item.");
                double percent = Double.parseDouble(discount.getText().trim());
                if (!(percent >= 0 && percent <= 100)) throw new IllegalArgumentException("Discount must be 0 to 100.");
                Invoice invoice = builder.build();
                invoice.setDiscountStrategy(new PercentageDiscountStrategy(percent / 100));
                invoices.save(invoice);
                refresh();
                return;
            } catch (NumberFormatException e) {
                Ui.error(this, "Quantity, price and discount must be numbers.");
            } catch (IllegalArgumentException | HospitalException e) {
                Ui.error(this, e.getMessage());
            }
        }
    }

    private Invoice selected() {
        int row = table.getSelectedRow();
        if (row < 0) { Ui.error(this, "Select an invoice first."); return null; }
        return shown.get(table.convertRowIndexToModel(row));
    }

    private void pay() {
        Invoice i = selected();
        if (i == null) return;
        JTextField amount = new JTextField(money(i.getRemaining()), 10);
        JComboBox<String> method = new JComboBox<>(new String[]{"Cash", "Card", "Insurance"});
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        Ui.labeled(form, "Amount", amount);
        Ui.labeled(form, "Method", method);
        if (JOptionPane.showConfirmDialog(this, form, "Payment for " + i.getId(), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            double value = Double.parseDouble(amount.getText().trim());
            if (value > i.getRemaining() + 0.005) { Ui.error(this, "Amount is more than what remains."); return; }
            // Paying the shown balance settles the exact balance, avoiding rounding leftovers.
            if (Math.abs(value - i.getRemaining()) < 0.005) value = i.getRemaining();
            if (!(value > 0)) { Ui.error(this, "Amount must be above 0."); return; }
            i.addPayment(new Payment(value, LocalDateTime.now(), (String) method.getSelectedItem()));
            invoices.save(i);
            refresh();
        } catch (NumberFormatException e) { Ui.error(this, "Enter a valid amount."); }
        catch (IllegalStateException | HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    private void cancel() {
        Invoice i = selected();
        if (i == null || !Ui.confirm(this, "Cancel invoice " + i.getId() + "?")) return;
        try {
            i.getState().cancel(i);
            invoices.save(i);
            refresh();
        } catch (IllegalStateException | HospitalException e) { Ui.error(this, e.getMessage()); }
    }

    // Plain digits with a dot, so the value can be parsed back from the payment box.
    private static String money(double v) {
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }
}
