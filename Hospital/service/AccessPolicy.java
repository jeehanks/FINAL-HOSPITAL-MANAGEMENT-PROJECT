package service;

import exceptions.UnauthorizedException;

/**
 * Who can do what. Services depend on this interface (Dependency Inversion),
 * so the rules can change without touching the services.
 */
public interface AccessPolicy {

    /** Ordinary check, no exception. The GUI uses it to enable or disable buttons. */
    boolean isAllowed(Actor actor, Permission permission);

    /** Used by services to refuse an unauthorized operation. */
    default void ensureAllowed(Actor actor, Permission permission) throws UnauthorizedException {
        if (!isAllowed(actor, permission)) {
            throw new UnauthorizedException("A user with role " + actor.role()
                    + " is not allowed to do this (" + permission + ").");
        }
    }
}
