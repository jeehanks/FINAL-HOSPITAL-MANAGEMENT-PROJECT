package service;

import model.Role;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Default policy: each role has a fixed set of permissions. A new role = one new line here. */
public class RoleBasedAccessPolicy implements AccessPolicy {
    private final Map<Role, Set<Permission>> rules = new EnumMap<>(Role.class);

    public RoleBasedAccessPolicy() {
        rules.put(Role.DOCTOR, EnumSet.of(
                Permission.START_CONSULTATION, Permission.EDIT_CONSULTATION,
                Permission.VIEW_MEDICAL_RECORD, Permission.CREATE_PRESCRIPTION,
                Permission.VIEW_PRESCRIPTIONS));
        rules.put(Role.ADMIN, EnumSet.of(
                Permission.VIEW_MEDICAL_RECORD, Permission.VIEW_PRESCRIPTIONS));
        rules.put(Role.PHARMACIST, EnumSet.of(
                Permission.VIEW_PRESCRIPTIONS, Permission.DISPENSE_PRESCRIPTION));
        rules.put(Role.RECEPTIONIST, EnumSet.noneOf(Permission.class));
        rules.put(Role.ACCOUNTANT, EnumSet.noneOf(Permission.class));
    }

    @Override
    public boolean isAllowed(Actor actor, Permission permission) {
        return rules.getOrDefault(actor.role(), Set.of()).contains(permission);
    }
}
