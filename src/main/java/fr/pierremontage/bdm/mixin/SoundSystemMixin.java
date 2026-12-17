package fr.pierremontage.bdm.mixin;

import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.client.BlindDeafMuteClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {
    // Sons immédiats (la plupart des sons du jeu passent par cette méthode).
    @Inject(
        method = "play(Lnet/minecraft/client/sound/SoundInstance;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void bdm$blockSounds(SoundInstance sound, CallbackInfo ci) {
        if (BlindDeafMuteClient.getCurrentRole() == Role.DEAF) {
            ci.cancel();
        }
    }

    // Sons différés.
    @Inject(
        method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void bdm$blockDelayedSounds(SoundInstance sound, int delay, CallbackInfo ci) {
        if (BlindDeafMuteClient.getCurrentRole() == Role.DEAF) {
            ci.cancel();
        }
    }
}
