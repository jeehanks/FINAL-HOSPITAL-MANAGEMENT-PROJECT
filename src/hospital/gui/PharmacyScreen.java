package hospital.gui;

import hospital.facade.HospitalFacade;
import hospital.model.pharmacy.Medication;
import hospital.service.PharmacyManagement;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;


public class PharmacyScreen extends JFrame {
    private final PharmacyManagement pharmacy;
    private List<Medication> stock = new ArrayList<>();
    private final DefaultTableModel tableModel;
    private final JTable stockTable;

    private final JTextField idField = new JTextField(8);
    private final JTextField nameField = new JTextField(14);
    private final JTextField qtyField = new JTextField("10", 5);
    private final JTextField reorderField = new JTextField("5", 5);
    private final JTextField adjustField = new JTextField("5", 5);
    private final JLabel statusLabel = new JLabel("Ready");

    public PharmacyScreen(HospitalFacade facade) {
        this.pharmacy = facade.pharmacy();
        setTitle("Pharmacy Stock");
        setSize(760, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // --- Top: Add / Register Stock Item ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Add Stock Item"));

        topPanel.add(new JLabel("ID:"));
        topPanel.add(idField);
        topPanel.add(new JLabel("Medication:"));
        topPanel.add(nameField);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(qtyField);
        topPanel.add(new JLabel("Reorder At:"));
        topPanel.add(reorderField);

        JButton addBtn = new JButton("Add");
        topPanel.add(addBtn);
        add(topPanel, BorderLayout.NORTH);

        // --- Center: Stock Table ---
        String[] columns = {"ID", "Medication", "Quantity", "Reorder Level", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        stockTable = new JTable(tableModel);
        stockTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(stockTable), BorderLayout.CENTER);

        // --- Bottom: Restock / Dispense + Status ---
        JPanel bottomPanel = new JPanel(new BorderLayout(4, 4));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Adjust Stock"));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionRow.add(new JLabel("Amount:"));
        actionRow.add(adjustField);
        JButton restockBtn = new JButton("Restock (+)");
        JButton dispenseBtn = new JButton("Dispense (-)");
        actionRow.add(restockBtn);
        actionRow.add(dispenseBtn);

        bottomPanel.add(actionRow, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshTable();
        addBtn.addActionListener(e -> handleAddItem());
        restockBtn.addActionListener(e -> handleAdjust(true));
        dispenseBtn.addActionListener(e -> handleAdjust(false));
    }

    private void handleAddItem() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        if (id.isEmpty() || name.isEmpty()) {
            showError("ID and medication name are required.");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            int reorder = Integer.parseInt(reorderField.getText().trim());
            if (qty < 0 || reorder < 0) {
                showError("Quantities must be 0 or greater.");
                return;
            }

            if (pharmacy.getInventory().findById(id).isPresent()) {
                showError("That ID is already used.");
                return;
            }
            pharmacy.getInventory().save(new Medication(id, name, "", 0, qty, reorder));
            idField.setText("");
            nameField.setText("");
            refreshTable();
            setStatus("Added " + name + " (" + qty + " in stock)");
        } catch (NumberFormatException ex) {
            showError("Enter valid integers for Quantity and Reorder At.");
        }
    }

    private void handleAdjust(boolean isRestock) {
        int row = stockTable.getSelectedRow();
        if (row < 0) {
            showError("Select a medication row first.");
            return;
        }

        try {
            int delta = Integer.parseInt(adjustField.getText().trim());
            if (delta <= 0) {
                showError("Adjustment amount must be > 0.");
                return;
            }

            Medication item = stock.get(row);
            if (isRestock) {
                pharmacy.addStock(item, delta);
                setStatus("Restocked " + item.getName() + " by +" + delta);
            } else {
                if (delta > item.getStock()) {
                    showError("Not enough stock for " + item.getName() + " (" + item.getStock() + " left).");
                    return;
                }
                item.deduct(delta);
                pharmacy.getInventory().save(item);
                setStatus("Dispensed " + delta + " of " + item.getName());
            }

            refreshTable();
            stockTable.setRowSelectionInterval(row, row);
        } catch (NumberFormatException ex) {
            showError("Enter a valid integer adjustment amount.");
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        stock = pharmacy.getInventory().findAll();
        for (Medication item : stock) {
            String status = item.getStock() == 0 ? "OUT OF STOCK"
                    : (item.getStock() <= item.getReorderLevel() ? "LOW STOCK" : "OK");
            tableModel.addRow(new Object[]{item.getId(), item.getName(), item.getStock(), item.getReorderLevel(), status});
        }
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private void showError(String msg) {
        statusLabel.setText("Error: " + msg);
        JOptionPane.showMessageDialog(this, msg, "Stock Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void launch(HospitalFacade facade) {
        SwingUtilities.invokeLater(() -> new PharmacyScreen(facade).setVisible(true));
    }
}