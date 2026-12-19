package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/**
 * One place for colors, fonts and small style helpers, so all screens look the same.
 * (If the team already has a shared theme class, merge this one into it.)
 */
public final class GuiTheme {
    public static final Color PRIMARY = new Color(0x0F766E);
    public static final Color PRIMARY_DARK = new Color(0x115E59);
    public static final Color BACKGROUND = new Color(0xF4F7F9);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xD5DEE4);
    public static final Color TEXT = new Color(0x1F2933);
    public static final Color MUTED = new Color(0x667784);
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color ERROR = new Color(0xB91C1C);
    public static final Color WARNING = new Color(0xB45309);

    public static final Font BASE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 16);

    private GuiTheme() {
    }

    /** White panel with a titled border. */
    public static JPanel card(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(CARD);
        TitledBorder titled = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), " " + title + " ");
        titled.setTitleFont(BOLD);
        titled.setTitleColor(PRIMARY_DARK);
        panel.setBorder(BorderFactory.createCompoundBorder(titled, BorderFactory.createEmptyBorder(6, 8, 8, 8)));
        return panel;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BOLD);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setMargin(new java.awt.Insets(6, 14, 6, 14));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BASE);
        button.setFocusPainted(false);
        button.setMargin(new java.awt.Insets(5, 12, 5, 12));
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = primaryButton(text);
        button.setBackground(ERROR);
        return button;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BASE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BASE);
        label.setForeground(MUTED);
        return label;
    }

    /** A table whose cells cannot be edited. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(BASE);
        table.setRowHeight(26);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xCCE7E4));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(BOLD);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    /** Colors a status text column (green, orange, red) so states are easy to see. */
    public static void colorStatusColumn(JTable table, int column) {
        table.getColumnModel().getColumn(column).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String text = String.valueOf(value);
                if (!selected) {
                    // qualified names: the renderer is a JLabel and inherits a constant called ERROR
                    setForeground(switch (text) {
                        case "DISPENSED", "COMPLETED", "SENT" -> GuiTheme.SUCCESS;
                        case "PENDING", "PARTIALLY_DISPENSED", "IN_PROGRESS", "QUEUED" -> GuiTheme.WARNING;
                        case "REJECTED", "CANCELLED" -> GuiTheme.ERROR;
                        default -> GuiTheme.TEXT;
                    });
                }
                setFont(BOLD);
                return this;
            }
        });
    }

    /** Empty-state message shown when a table has no rows. */
    public static JPanel emptyHint(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = muted(message);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(100, 28));
        return panel;
    }
}
