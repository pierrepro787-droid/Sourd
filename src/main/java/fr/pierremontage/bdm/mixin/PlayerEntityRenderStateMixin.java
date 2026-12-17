package fr.pierremontage.bdm.mixin;

import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.client.BdmRoleHolder;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerEntityRenderStateMixin implements BdmRoleHolder {
    @Unique
    private Role bdm$role = Role.NONE;

    @Override
    public Role bdm$getRole() {
        return bdm$role;
    }

    @Override
    public void bdm$setRole(Role role) {
        this.bdm$role = role;
    }
}
