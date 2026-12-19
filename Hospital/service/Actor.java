package service;

import model.Role;

/**
 * The logged-in user as seen by Member 3's services: who (id) and which role.
 * Member 1 builds it from the logged-in User:  new Actor(user.getId(), user.getRole()).
 * For a doctor, the user id must be the same as the doctor id used by Member 2.
 */
public record Actor(String userId, Role role) {
    public Actor {
        if (userId == null || userId.isBlank() || role == null) {
            throw new IllegalArgumentException("Actor needs a user id and a role");
        }
    }
}
