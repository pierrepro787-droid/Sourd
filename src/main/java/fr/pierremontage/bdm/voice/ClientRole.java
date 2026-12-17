package fr.pierremontage.bdm.voice;

import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.client.BlindDeafMuteClient;

final class ClientRole {
    private ClientRole() {}

    static boolean isDeaf() {
        return BlindDeafMuteClient.getCurrentRole() == Role.DEAF;
    }
}
