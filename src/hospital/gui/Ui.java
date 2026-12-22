package hospital.gui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;

/** Shared look & feel + feedback helpers so all screens stay consistent. */
public final class Ui {
    private Ui() {
    }

    public static final Color PRIMARY = new Color(0x0E7C86), DARK = new Color(0x0B3C49), BG = new Color(0xF4F7F8),
            DANGER = new Color(0xC0392B), MUTED = new Color(0x6B7C85);
    public static final Font BASE = new Font("SansSerif", Font.PLAIN, 14), TITLE = new Font("SansSerif", Font.BOLD, 22);

    public static JButton button(String text, Color bg, ActionListener a) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(BASE.deriveFont(Font.BOLD));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.getAccessibleContext().setAccessibleName(text);
        b.addActionListener(a);
        return b;
    }

    public static JLabel title(String t) {
        JLabel l = new JLabel(t);
        l.setFont(TITLE);
        l.setForeground(DARK);
        return l;
    }

    public static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(28);
        t.setFont(BASE);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(BASE.deriveFont(Font.BOLD));
        t.setSelectionBackground(new Color(0xCDEBEE));
        t.setSelectionForeground(Color.BLACK);
        return t;
    }

    public static JLabel emptyState(String msg) {
        JLabel l = new JLabel(msg, SwingConstants.CENTER);
        l.setFont(BASE.deriveFont(16f));
        l.setForeground(MUTED);
        return l;
    }

    public static void onChange(JTextField f, Runnable r) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                r.run();
            }

            public void removeUpdate(DocumentEvent e) {
                r.run();
            }

            public void changedUpdate(DocumentEvent e) {
                r.run();
            }
        });
    }

    public static void error(Component c, String m) {
        JOptionPane.showMessageDialog(c, m, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component c, String m) {
        JOptionPane.showMessageDialog(c, m, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component c, String m) {
        return JOptionPane.showConfirmDialog(c, m, "Please confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void labeled(JPanel form, String label, JComponent field) {
        JLabel l = new JLabel(label);
        l.setLabelFor(field);
        form.add(l);
        form.add(field);
    }
}
