package src.hospital.gui;

import src.hospital.facade.HospitalFacade;
import src.hospital.model.person.Role;


import javax.swing.JComponent;
import java.util.Set;
import java.util.function.Function;

/** A navigable screen. Every teammate registers theirs with one line in Main (Open/Closed). */
public record ScreenModule(String title, Set<Role> roles, Function<HospitalFacade, JComponent> factory) { }
