package src.hospital.gui;

<<<<<<< HEAD
import src.hospital.facade.HospitalFacade;
import src.hospital.model.person.Role;

=======
import hospital.facade.HospitalFacade;
import hospital.model.person.Role;
>>>>>>> ae21bf7e6191584d83cfcfa6eb98509e84c88ff6

import javax.swing.JComponent;
import java.util.Set;
import java.util.function.Function;

/** A navigable screen. Every teammate registers theirs with one line in Main (Open/Closed). */
public record ScreenModule(String title, Set<Role> roles, Function<HospitalFacade, JComponent> factory) { }
