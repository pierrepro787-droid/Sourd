package fr.pierremontage.bdm;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.server.command.argument.EntityArgumentType;

public class BlindDeafMuteMod implements ModInitializer {
    public static final String MOD_ID = "blind_deaf_mute";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("handicap")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("assign")
                    .then(CommandManager.argument("player", EntityArgumentType.player())
                        .then(CommandManager.argument("role", StringArgumentType.word())
                            .suggests((ctx, builder) -> CommandSource.suggestMatching(
                                List.of("blind", "deaf", "mute", "none"), builder))
                            .executes(context -> {
                                ServerPlayerEntity player = EntityArgumentType.getPlayer(context, "player");
                                String roleName = StringArgumentType.getString(context, "role");
                                Role role = Role.parse(roleName);
                                if (role == null) {
                                    context.getSource().sendError(Text.literal(
                                        "Rôle invalide : blind, deaf, mute ou none."));
                                    return 0;
                                }
                                setRole(player, role);
                                context.getSource().sendFeedback(() -> Text.literal(
                                    player.getName().getString() + " : " + role.name()), true);
                                return 1;
                            }))))
                .then(CommandManager.literal("setup")
                    .then(CommandManager.argument("blind", EntityArgumentType.player())
                        .then(CommandManager.argument("deaf", EntityArgumentType.player())
                            .then(CommandManager.argument("mute", EntityArgumentType.player())
                                .executes(context -> {
                                    ServerPlayerEntity blind = EntityArgumentType.getPlayer(context, "blind");
                                    ServerPlayerEntity deaf = EntityArgumentType.getPlayer(context, "deaf");
                                    ServerPlayerEntity mute = EntityArgumentType.getPlayer(context, "mute");
                                    if (blind.getUuid().equals(deaf.getUuid())
                                        || blind.getUuid().equals(mute.getUuid())
                                        || deaf.getUuid().equals(mute.getUuid())) {
                                        context.getSource().sendError(Text.literal(
                                            "Il faut sélectionner trois joueurs différents."));
                                        return 0;
                                    }
                                    setRole(blind, Role.BLIND);
                                    setRole(deaf, Role.DEAF);
                                    setRole(mute, Role.MUTE);
                                    context.getSource().sendFeedback(() -> Text.literal(
                                        "Défi configuré : " + blind.getName().getString() + " = AVEUGLE, "
                                        + deaf.getName().getString() + " = SOURD, "
                                        + mute.getName().getString() + " = MUET."), true);
                                    return 1;
                                })))))
                .then(CommandManager.literal("reset")
                    .then(CommandManager.argument("player", EntityArgumentType.player())
                        .executes(context -> {
                            ServerPlayerEntity player = EntityArgumentType.getPlayer(context, "player");
                            setRole(player, Role.NONE);
                            context.getSource().sendFeedback(() ->
                                Text.literal("Rôle réinitialisé pour " + player.getName().getString()), true);
                            return 1;
                        })))
                .then(CommandManager.literal("draw")
                    .executes(context -> startDraw(context.getSource(),
                        new ArrayList<>(context.getSource().getServer().getPlayerManager().getPlayerList())))
                    .then(CommandManager.literal("cancel")
                        .executes(context -> {
                            RoleDraw.cancel();
                            context.getSource().sendFeedback(() -> Text.literal("Tirage annulé."), true);
                            return 1;
                        }))
                    .then(CommandManager.argument("a", EntityArgumentType.player())
                        .then(CommandManager.argument("b", EntityArgumentType.player())
                            .then(CommandManager.argument("c", EntityArgumentType.player())
                                .executes(context -> startDraw(context.getSource(), new ArrayList<>(List.of(
                                    EntityArgumentType.getPlayer(context, "a"),
                                    EntityArgumentType.getPlayer(context, "b"),
                                    EntityArgumentType.getPlayer(context, "c")))))))))
                .then(CommandManager.literal("random")
                    .then(CommandManager.argument("a", EntityArgumentType.player())
                        .then(CommandManager.argument("b", EntityArgumentType.player())
                            .then(CommandManager.argument("c", EntityArgumentType.player())
                                .executes(context -> {
                                    List<ServerPlayerEntity> players = new ArrayList<>(List.of(
                                        EntityArgumentType.getPlayer(context, "a"),
                                        EntityArgumentType.getPlayer(context, "b"),
                                        EntityArgumentType.getPlayer(context, "c")));
                                    if (players.stream().map(ServerPlayerEntity::getUuid).distinct().count() != 3) {
                                        context.getSource().sendError(Text.literal(
                                            "Il faut sélectionner trois joueurs différents."));
                                        return 0;
                                    }
                                    Collections.shuffle(players);
                                    setRole(players.get(0), Role.BLIND);
                                    setRole(players.get(1), Role.DEAF);
                                    setRole(players.get(2), Role.MUTE);
                                    context.getSource().sendFeedback(() -> Text.literal(
                                        "Rôles tirés au sort : " + players.get(0).getName().getString() + " = AVEUGLE, "
                                        + players.get(1).getName().getString() + " = SOURD, "
                                        + players.get(2).getName().getString() + " = MUET."), true);
                                    return 1;
                                })))))
                .then(CommandManager.literal("roles")
                    .executes(context -> {
                        StringBuilder sb = new StringBuilder("Rôles actuels :");
                        boolean any = false;
                        for (ServerPlayerEntity p : context.getSource().getServer().getPlayerManager().getPlayerList()) {
                            Role r = RoleStore.get(p.getUuid());
                            if (r == Role.NONE) continue;
                            any = true;
                            sb.append("\n- ").append(p.getName().getString()).append(" : ").append(r.name());
                        }
                        if (!any) sb.append(" aucun.");
                        String msg = sb.toString();
                        context.getSource().sendFeedback(() -> Text.literal(msg), false);
                        return 1;
                    }))
            )
        );

        ServerTickEvents.END_SERVER_TICK.register(RoleDraw::tickAll);

        // Rebuild the runtime voice-role cache from the persistent scoreboard team after reconnect.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            Team team = server.getScoreboard().getScoreHolderTeam(player.getNameForScoreboard());
            Role role = team == null ? Role.NONE : Role.fromTeamName(team.getName());
            RoleStore.set(player.getUuid(), role);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            RoleStore.set(handler.getPlayer().getUuid(), Role.NONE)
        );
    }

    private static int startDraw(ServerCommandSource source, List<ServerPlayerEntity> candidates) {
        if (candidates.stream().map(ServerPlayerEntity::getUuid).distinct().count() != candidates.size()) {
            source.sendError(Text.literal("Il faut des joueurs différents."));
            return 0;
        }
        if (RoleDraw.isRunning()) {
            source.sendError(Text.literal("Un tirage est déjà en cours (/handicap draw cancel pour l'arrêter)."));
            return 0;
        }
        if (!RoleDraw.start(source.getServer(), candidates)) {
            source.sendError(Text.literal("Il faut au moins 3 joueurs connectés pour tirer les rôles."));
            return 0;
        }
        return 1;
    }

    public static void setRole(ServerPlayerEntity player, Role role) {
        Scoreboard scoreboard = player.getServer().getScoreboard();

        // Remove the player from any previous challenge role team.
        Team current = scoreboard.getScoreHolderTeam(player.getNameForScoreboard());
        if (current != null && isChallengeTeam(current)) {
            scoreboard.removeScoreHolderFromTeam(player.getNameForScoreboard(), current);
        }

        RoleStore.set(player.getUuid(), role);
        player.sendMessage(Text.literal(switch (role) {
            case BLIND -> "Tu es AVEUGLE : tu entends et tu parles, mais tu ne vois rien.";
            case DEAF -> "Tu es SOURD : tu vois et tu parles, mais tu n'entends rien.";
            case MUTE -> "Tu es MUET : tu vois et tu entends, mais personne ne t'entend.";
            case NONE -> "Plus de handicap.";
        }), true);
        if (role == Role.NONE) return;

        Team team = scoreboard.getTeam(role.teamName());
        if (team == null) {
            team = scoreboard.addTeam(role.teamName());
            team.setDisplayName(Text.literal(role.name()));
            team.setNameTagVisibilityRule(Team.VisibilityRule.NEVER);
            team.setShowFriendlyInvisibles(false);
        }
        scoreboard.addScoreHolderToTeam(player.getNameForScoreboard(), team);
    }

    private static boolean isChallengeTeam(Team team) {
        return Role.fromTeamName(team.getName()) != Role.NONE;
    }
}
