package fr.pierremontage.bdm.voice;

import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.EntitySoundPacketEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.LocationalSoundPacketEvent;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.StaticSoundPacketEvent;
import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.RoleStore;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Intégration Simple Voice Chat :
 * - MUET  : le serveur annule chaque paquet micro envoyé par ce joueur.
 * - SOURD : le serveur n'envoie plus aucun paquet audio (proximité, positionnel, groupes)
 *           à ce joueur. Le client remplace en plus l'audio reçu par du silence (sécurité).
 * Tous les autres joueurs se parlent normalement via le voice chat.
 */
public class BdmVoicechatPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return "blind_deaf_mute";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        // --- MUET : bloqué côté serveur ---
        registration.registerEvent(MicrophonePacketEvent.class, event -> {
            if (event.getSenderConnection() == null) return;
            var sender = event.getSenderConnection().getPlayer();
            if (sender != null && RoleStore.get(sender.getUuid()) == Role.MUTE) {
                event.cancel();
            }
        });

        // --- SOURD : plus aucun paquet audio envoyé à ce joueur (côté serveur) ---
        registration.registerEvent(EntitySoundPacketEvent.class, event -> {
            if (isDeaf(event.getReceiverConnection())) event.cancel();
        });
        registration.registerEvent(LocationalSoundPacketEvent.class, event -> {
            if (isDeaf(event.getReceiverConnection())) event.cancel();
        });
        registration.registerEvent(StaticSoundPacketEvent.class, event -> {
            if (isDeaf(event.getReceiverConnection())) event.cancel();
        });

        // --- SOURD : sécurité côté client (silence sur les trames reçues) ---
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            registration.registerEvent(ClientReceiveSoundEvent.class, event -> {
                if (ClientRole.isDeaf()) {
                    event.setRawAudio(new short[960]);
                }
            });
        }
    }

    private static boolean isDeaf(VoicechatConnection connection) {
        if (connection == null || connection.getPlayer() == null) return false;
        return RoleStore.get(connection.getPlayer().getUuid()) == Role.DEAF;
    }
}
