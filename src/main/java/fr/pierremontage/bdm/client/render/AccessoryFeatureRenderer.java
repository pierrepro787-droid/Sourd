package fr.pierremontage.bdm.client.render;

import fr.pierremontage.bdm.BlindDeafMuteMod;
import fr.pierremontage.bdm.Role;
import fr.pierremontage.bdm.client.BdmRoleHolder;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.util.List;

/**
 * Dessine les accessoires 3D absurdes selon le rôle du joueur (aveugle / sourd / muet).
 * Les pavés sont définis dans accessories.json ; ils sont attachés à la tête ou au torse
 * du modèle du joueur, donc ils suivent la rotation de la tête, l'accroupissement, etc.
 */
public class AccessoryFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WHITE = Identifier.of(BlindDeafMuteMod.MOD_ID, "textures/misc/white.png");

    public AccessoryFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        Role role = ((BdmRoleHolder) state).bdm$getRole();
        if (role == Role.NONE) return;
        List<AccessoryBox> boxes = AccessoryLibrary.forRole(role);
        if (boxes.isEmpty()) return;

        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        PlayerEntityModel model = this.getContextModel();
        float age = state.age;

        drawFrame(matrices, consumer, light, boxes, true, model.head, -4.0F, age);
        drawFrame(matrices, consumer, light, boxes, false, model.body, 0.0F, age);
    }

    /** headCenterY : décalage vers le centre de la tête (le pivot de la tête est au niveau du cou). */
    private static void drawFrame(MatrixStack matrices, VertexConsumer consumer, int light,
                                  List<AccessoryBox> boxes, boolean head, ModelPart part,
                                  float originY, float age) {
        matrices.push();
        part.rotate(matrices);
        matrices.translate(0.0F, originY / 16.0F, 0.0F);
        matrices.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        for (AccessoryBox b : boxes) {
            if (b.onHead() == head) drawBox(matrices, consumer, light, b, age);
        }
        matrices.pop();
    }

    private static void drawBox(MatrixStack matrices, VertexConsumer vc, int light, AccessoryBox b, float age) {
        float y = b.y();
        float ry = b.ry();
        switch (b.anim()) {
            case BOB -> y += (float) Math.sin(age * 0.15F) * 0.35F;
            case WAG -> ry += (float) Math.sin(age * 0.6F) * 30.0F;
            default -> { }
        }

        matrices.push();
        matrices.translate(b.x(), y, b.z());
        if (b.rz() != 0.0F) matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(b.rz()));
        if (ry != 0.0F) matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ry));
        if (b.rx() != 0.0F) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(b.rx()));

        MatrixStack.Entry e = matrices.peek();
        float hx = b.sx() / 2.0F, hy = b.sy() / 2.0F, hz = b.sz() / 2.0F;
        int c = b.argb();

        // +X / -X
        quad(vc, e, c, light, 1, 0, 0, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, hx, -hy, hz);
        quad(vc, e, c, light, -1, 0, 0, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, -hx, -hy, -hz);
        // +Y / -Y
        quad(vc, e, c, light, 0, 1, 0, -hx, hy, -hz, -hx, hy, hz, hx, hy, hz, hx, hy, -hz);
        quad(vc, e, c, light, 0, -1, 0, -hx, -hy, hz, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz);
        // +Z / -Z
        quad(vc, e, c, light, 0, 0, 1, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, -hx, -hy, hz);
        quad(vc, e, c, light, 0, 0, -1, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, hx, -hy, -hz);

        matrices.pop();
    }

    private static void quad(VertexConsumer vc, MatrixStack.Entry e, int argb, int light,
                             float nx, float ny, float nz,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4) {
        vertex(vc, e, argb, light, nx, ny, nz, x1, y1, z1, 0, 0);
        vertex(vc, e, argb, light, nx, ny, nz, x2, y2, z2, 0, 1);
        vertex(vc, e, argb, light, nx, ny, nz, x3, y3, z3, 1, 1);
        vertex(vc, e, argb, light, nx, ny, nz, x4, y4, z4, 1, 0);
    }

    private static void vertex(VertexConsumer vc, MatrixStack.Entry e, int argb, int light,
                               float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        vc.vertex(e, x, y, z)
            .color(argb)
            .texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(light)
            .normal(e, nx, ny, nz);
    }
}
