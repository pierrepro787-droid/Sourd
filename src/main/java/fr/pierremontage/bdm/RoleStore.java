package fr.pierremontage.bdm;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Runtime role cache used by the voice-chat server event.
 * The scoreboard team remains the client-visible role sync mechanism.
 */
public final class RoleStore {
    private static final ConcurrentMap<UUID, Role> ROLES = new ConcurrentHashMap<>();

    private RoleStore() {}

    public static void set(UUID playerId, Role role) {
        if (role == Role.NONE) ROLES.remove(playerId);
        else ROLES.put(playerId, role);
    }

    public static Role get(UUID playerId) {
        return ROLES.getOrDefault(playerId, Role.NONE);
    }
}
