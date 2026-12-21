package src.hospital.gui;

import src.hospital.facade.HospitalFacade;
import src.hospital.model.person.Staff;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Role-based navigation shell: sidebar shows only modules the logged-in role
 * may open.
 */
public class MainWindow extends JFrame {
    private final JPanel content = new JPanel(new BorderLayout());

    public MainWindow(HospitalFacade facade, List<ScreenModule> modules, Runnable onLogout) {
        super("Smart Hospital Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Staff user = facade.auth().getCurrentUser();

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Ui.DARK);
        side.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        JLabel brand = new JLabel("+ Smart Hospital");
        brand.setForeground(Color.WHITE);
        brand.setFont(Ui.BASE.deriveFont(Font.BOLD, 17f));
        side.add(brand);
        side.add(Box.createVerticalStrut(20));

        ScreenModule first = null;
        for (ScreenModule m : modules) {
            // Ensure Role is imported and used correctly
            if (!m.roles().contains(user.getRole()))
                continue;
            if (first == null)
                first = m;
            JButton b = Ui.button(m.title(), Ui.DARK, e -> show(m, facade));
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        top.add(new JLabel(user.getName() + "  |  " + user.getRole().label()), BorderLayout.WEST);
        top.add(Ui.button("Log out", Ui.PRIMARY, e -> {
            dispose();
            onLogout.run();
        }), BorderLayout.EAST);

        content.setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(side, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        if (first != null)
            show(first, facade);
        else
            content.add(Ui.emptyState("No screens are available for your role yet."));
    }

    private void show(ScreenModule m, HospitalFacade f) {
        content.removeAll();
        content.add(m.factory().apply(f), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}
