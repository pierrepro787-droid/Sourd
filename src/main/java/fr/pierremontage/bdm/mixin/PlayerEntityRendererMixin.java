package fr.pierremontage.bdm.mixin;

import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.client.BdmRoleHolder;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.scoreboard.AbstractTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    /** Copie le rôle du joueur (équipe scoreboard synchronisée) dans le render state. */
    @Inject(
        method = "updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;"
            + "Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
        at = @At("RETURN")
    )
    private void bdm$captureRole(AbstractClientPlayerEntity player, PlayerEntityRenderState state,
                                 float tickDelta, CallbackInfo ci) {
        AbstractTeam team = player.getScoreboardTeam();
        Role role = team == null ? Role.NONE : Role.fromTeamName(team.getName());
        ((BdmRoleHolder) state).bdm$setRole(role);
    }
}
