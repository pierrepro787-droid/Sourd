package fr.pierremontage.bdm.client;

import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.client.render.AccessoryFeatureRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.scoreboard.AbstractTeam;

public class BlindDeafMuteClient implements ClientModInitializer {
    private static volatile Role currentRole = Role.NONE;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> currentRole = readLocalRole(client));

        // Accessoires 3D sur tous les joueurs (le rôle est lu depuis leur équipe scoreboard).
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
            (entityType, entityRenderer, registrationHelper, context) -> {
                if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                    registrationHelper.register(new AccessoryFeatureRenderer(playerRenderer));
                }
            });

        // Aveugle : noir complet sur le HUD (dessiné en dernier, au-dessus de tout).
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> blackoutIfBlind(drawContext));

        // Aveugle : noir complet sur TOUS les écrans (inventaire, pause, chat, menus), après leur rendu.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
            ScreenEvents.afterRender(screen).register((s, drawContext, mouseX, mouseY, delta) ->
                blackoutIfBlind(drawContext)));
    }

    private static void blackoutIfBlind(DrawContext context) {
        if (currentRole != Role.BLIND) return;
        context.getMatrices().push();
        // z élevé : sinon les objets d'inventaire (dessinés avec un z positif) passeraient au-dessus du noir.
        context.getMatrices().translate(0.0F, 0.0F, 5000.0F);
        context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 0xFF000000);
        context.getMatrices().pop();
    }

    public static Role getCurrentRole() {
        return currentRole;
    }

    private static Role readLocalRole(MinecraftClient client) {
        if (client.player == null) return Role.NONE;
        AbstractTeam team = client.player.getScoreboardTeam();
        return team == null ? Role.NONE : Role.fromTeamName(team.getName());
    }
}
