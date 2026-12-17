package fr.pierremontage.bdm;

import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Tirage au sort de début de partie avec suspense : "Qui sera l'AVEUGLE ? ... le SOURD ? ... le MUET ?"
 * Les noms défilent en titre pour tout le monde, ralentissent, puis le rôle est révélé.
 * Les rôles ne sont réellement appliqués (écran noir, etc.) qu'à la fin, pour que tout le monde voie le tirage.
 */
public final class RoleDraw {
    private static final Role[] ORDER = {Role.BLIND, Role.DEAF, Role.MUTE};
    /** Intervalle (en ticks) entre deux noms affichés : ça ralentit pour le suspense. */
    private static final int[] INTERVALS = {2, 2, 2, 2, 2, 2, 3, 3, 3, 4, 4, 5, 6, 7, 8, 10};
    private static final int PAUSE_BEFORE_REVEAL = 18;
    private static final int HOLD_AFTER_REVEAL = 55;

    private static RoleDraw active;

    private enum Phase { SPIN, REVEAL, HOLD }

    private final MinecraftServer server;
    private final List<UUID> pool;      // noms qui défilent
    private final UUID[] winners;       // winners[i] = joueur qui aura ORDER[i]
    private int roleIdx = 0;
    private int frame = 0;
    private int wait = 20;              // petit temps d'attente avant le premier défilement
    private Phase phase = Phase.SPIN;

    private RoleDraw(MinecraftServer server, List<UUID> pool, UUID[] winners) {
        this.server = server;
        this.pool = pool;
        this.winners = winners;
    }

    public static boolean isRunning() {
        return active != null;
    }

    /**
     * Lance un tirage parmi les joueurs donnés (au moins 3). Retourne false si un tirage est déjà en cours
     * ou s'il y a moins de 3 joueurs.
     */
    public static boolean start(MinecraftServer server, List<ServerPlayerEntity> candidates) {
        if (active != null || candidates.size() < 3) return false;
        List<UUID> ids = new ArrayList<>();
        for (ServerPlayerEntity p : candidates) ids.add(p.getUuid());
        List<UUID> shuffled = new ArrayList<>(ids);
        Collections.shuffle(shuffled);
        UUID[] winners = {shuffled.get(0), shuffled.get(1), shuffled.get(2)};
        active = new RoleDraw(server, ids, winners);
        broadcastTitle(server, Text.literal("TIRAGE AU SORT").formatted(Formatting.GOLD, Formatting.BOLD),
            Text.literal("Qui va souffrir ?").formatted(Formatting.YELLOW), 10, 40, 10);
        return true;
    }

    public static void cancel() {
        active = null;
    }

    /** À appeler à chaque tick serveur. */
    public static void tickAll(MinecraftServer server) {
        if (active == null) return;
        if (active.server != server) {
            active = null;
            return;
        }
        active.tick();
    }

    private void tick() {
        if (wait > 0) {
            wait--;
            return;
        }
        switch (phase) {
            case SPIN -> {
                if (frame == 0) {
                    broadcastTitle(server, Text.empty(), Text.empty(), 0, 12, 0);
                }
                if (frame < INTERVALS.length) {
                    showSpin();
                    wait = INTERVALS[frame] - 1;
                    frame++;
                } else {
                    phase = Phase.REVEAL;
                    wait = PAUSE_BEFORE_REVEAL;
                }
            }
            case REVEAL -> {
                reveal();
                phase = Phase.HOLD;
                wait = HOLD_AFTER_REVEAL;
            }
            case HOLD -> {
                roleIdx++;
                if (roleIdx >= ORDER.length) {
                    finish();
                } else {
                    phase = Phase.SPIN;
                    frame = 0;
                }
            }
        }
    }

    private List<UUID> remainingPool() {
        List<UUID> rest = new ArrayList<>();
        for (UUID id : pool) {
            boolean taken = false;
            for (int i = 0; i < roleIdx; i++) if (winners[i].equals(id)) taken = true;
            if (!taken) rest.add(id);
        }
        return rest;
    }

    private void showSpin() {
        List<UUID> rest = remainingPool();
        UUID shown = rest.get(server.getOverworld().getRandom().nextInt(rest.size()));
        // La dernière image avant le suspense n'affiche jamais le gagnant, pour faire monter la tension.
        if (frame == INTERVALS.length - 1 && rest.size() > 1) {
            while (shown.equals(winners[roleIdx])) {
                shown = rest.get(server.getOverworld().getRandom().nextInt(rest.size()));
            }
        }
        Role role = ORDER[roleIdx];
        broadcastTitle(server,
            Text.literal(nameOf(shown)).formatted(Formatting.WHITE, Formatting.BOLD),
            Text.literal("Qui sera " + article(role) + " ?").formatted(color(role)), 0, 12, 0);
        float pitch = 0.8F + 0.6F * frame / INTERVALS.length;
        broadcastSound(server, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6F, pitch);
    }

    private void reveal() {
        ServerPlayerEntity winner = server.getPlayerManager().getPlayer(winners[roleIdx]);
        if (winner == null) {
            server.getPlayerManager().broadcast(Text.literal(
                "Tirage annulé : un joueur tiré au sort s'est déconnecté. Relance /handicap draw.")
                .formatted(Formatting.RED), false);
            active = null;
            return;
        }
        Role role = ORDER[roleIdx];
        broadcastTitle(server,
            Text.literal(winner.getName().getString()).formatted(color(role), Formatting.BOLD),
            Text.literal("est " + article(role) + " !").formatted(Formatting.WHITE), 4, 45, 10);
        broadcastSound(server, SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0F, 0.7F + 0.2F * roleIdx);
        server.getPlayerManager().broadcast(Text.literal(
            winner.getName().getString() + " est " + article(role) + " !").formatted(color(role)), false);
    }

    private void finish() {
        active = null;
        for (int i = 0; i < ORDER.length; i++) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(winners[i]);
            if (p != null) BlindDeafMuteMod.setRole(p, ORDER[i]);
        }
        server.getPlayerManager().broadcast(Text.literal(
            "Les rôles sont attribués. Bonne chance !").formatted(Formatting.GOLD), false);
    }

    // ---------------------------------------------------------------- utilitaires

    private String nameOf(UUID id) {
        ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
        return p == null ? "???" : p.getName().getString();
    }

    private static String article(Role role) {
        return switch (role) {
            case BLIND -> "l'AVEUGLE";
            case DEAF -> "le SOURD";
            case MUTE -> "le MUET";
            case NONE -> "personne";
        };
    }

    private static Formatting color(Role role) {
        return switch (role) {
            case BLIND -> Formatting.AQUA;
            case DEAF -> Formatting.RED;
            case MUTE -> Formatting.YELLOW;
            case NONE -> Formatting.WHITE;
        };
    }

    private static void broadcastTitle(MinecraftServer server, Text title, Text subtitle,
                                       int fadeIn, int stay, int fadeOut) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.networkHandler.sendPacket(new TitleFadeS2CPacket(fadeIn, stay, fadeOut));
            p.networkHandler.sendPacket(new SubtitleS2CPacket(subtitle));
            p.networkHandler.sendPacket(new TitleS2CPacket(title));
        }
    }

    private static void broadcastSound(MinecraftServer server, SoundEvent sound, float volume, float pitch) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.networkHandler.sendPacket(new PlaySoundS2CPacket(
                Registries.SOUND_EVENT.getEntry(sound), SoundCategory.MASTER,
                p.getX(), p.getY(), p.getZ(), volume, pitch, p.getRandom().nextLong()));
        }
    }
}
