package src.hospital.gui;

import src.hospital.Exception.HospitalException;
import src.hospital.facade.HospitalFacade;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame(HospitalFacade facade, Runnable onSuccess) {
        super("Smart Hospital - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new GridBagLayout()); root.setBackground(Ui.BG);
        JPanel card = new JPanel(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xD5DEE2)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));
        JLabel head = Ui.title("Smart Hospital"); head.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Sign in to continue"); sub.setForeground(Ui.MUTED); sub.setAlignmentX(LEFT_ALIGNMENT);
        JTextField user = new JTextField(20); JPasswordField pass = new JPasswordField(20);
        JLabel error = new JLabel(" "); error.setForeground(Ui.DANGER); error.setAlignmentX(LEFT_ALIGNMENT);
        JButton login = Ui.button("Log in", Ui.PRIMARY, e -> {
            try {
                facade.login(user.getText(), new String(pass.getPassword()));
                dispose(); onSuccess.run();
            } catch (HospitalException ex) { error.setText(ex.getMessage()); pass.setText(""); }
        });
        login.setAlignmentX(LEFT_ALIGNMENT);
        getRootPane().setDefaultButton(login);
        card.add(head); card.add(sub); card.add(Box.createVerticalStrut(18));
        card.add(lbl("Username", user)); card.add(user); card.add(Box.createVerticalStrut(10));
        card.add(lbl("Password", pass)); card.add(pass); card.add(Box.createVerticalStrut(8));
        card.add(error); card.add(Box.createVerticalStrut(8)); card.add(login);
        root.add(card);
        setContentPane(root); setSize(520, 440); setLocationRelativeTo(null);
    }
    private static JLabel lbl(String t, JComponent f) { JLabel l = new JLabel(t); l.setLabelFor(f); l.setAlignmentX(LEFT_ALIGNMENT); return l; }
}
