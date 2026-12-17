package fr.pierremontage.bdm.client;

import fr.pierremontage.bdm.Role;

/** Interface injectée par mixin dans PlayerEntityRenderState pour transporter le rôle jusqu'au renderer. */
public interface BdmRoleHolder {
    Role bdm$getRole();

    void bdm$setRole(Role role);
}
