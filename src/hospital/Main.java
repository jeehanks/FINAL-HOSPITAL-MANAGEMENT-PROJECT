package hospital;

// Owner: M1

import hospital.Exception.HospitalException;
import hospital.facade.HospitalFacade;
import hospital.gui.*;
import hospital.model.person.*;

import javax.swing.*;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

// Creates repositories and managers, then opens the login screen.
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        HospitalFacade facade;
        try {
            facade = HospitalFacade.open("data");
        } catch (HospitalException e) {
            Ui.error(null, e.getMessage());
            return;
        }

        // ADMIN is already registered by StaffFactory itself.
        facade.staffFactory().register(Role.RECEPTIONIST, Receptionist::new);
        facade.staffFactory().register(Role.PHARMACIST, Pharmacist::new);
        // Placeholder speciality and fee until the doctor screen can collect them.
        facade.staffFactory().register(Role.DOCTOR, d -> new Doctor(d, "General", 0));

        showLogin(facade, modules());
    }

    /** One line per screen. Add teammates' screens here once they are built. */
    private static List<ScreenModule> modules() {
        Set<Role> everyone = EnumSet.allOf(Role.class);
        return List.of(
                new ScreenModule("Patients", everyone, PatientPanel::new),
                new ScreenModule("Users", EnumSet.of(Role.ADMIN), AdminPanel::new),
                new ScreenModule("Billing", EnumSet.of(Role.ADMIN, Role.RECEPTIONIST), BillingScreen::new),
                new ScreenModule("Pharmacy", EnumSet.of(Role.ADMIN, Role.PHARMACIST), Main::pharmacyLauncher));
    }

    // PharmacyScreen is a JFrame, so it opens in its own window from a button.
    private static JComponent pharmacyLauncher(HospitalFacade facade) {
        JPanel panel = new JPanel();
        panel.setBackground(Ui.BG);
        panel.add(Ui.button("Open pharmacy stock", Ui.PRIMARY, e -> PharmacyScreen.launch(facade)));
        return panel;
    }

    private static void showLogin(HospitalFacade facade, List<ScreenModule> modules) {
        new LoginFrame(facade, () ->
                new MainWindow(facade, modules, () -> {
                    facade.logout();
                    showLogin(facade, modules);
                }).setVisible(true)
        ).setVisible(true);
    }
}
