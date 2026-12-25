package io.github.flemmli97.fateubw.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.servant.Cuchulainn;
import io.github.flemmli97.tenshilib.client.model.ItemHolderModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class GaeBolgThrowChargeLayer<T extends BaseServant, M extends EntityModel<T> & ItemHolderModel> extends ConditionalServantLayer<T, M> {

    public static final ResourceLocation TEXTURE = Fate.modRes("textures/misc/swirl.png");

    public GaeBolgThrowChargeLayer(RenderLayerParent<T, M> renderer) {
        super(renderer, Cuchulainn.GAE_BOLG_CHARGING);
    }

    @Override
    public void renderLayer(PoseStack stack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, float progress) {
        stack.pushPose();
        Matrix4f mat = stack.last().pose();
        mat.setRotationXYZ(0, 0, 0);
        stack.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        stack.translate(0, 0, -0.4 * entity.getScale());
        stack.mulPose(Axis.ZP.rotationDegrees(-(entity.tickCount + partialTick) * 5));
        VertexConsumer vert = buffer.getBuffer(FateRenders.getColorizeTexture(TEXTURE));
        float size = progress * 6 + Mth.sin((entity.tickCount + partialTick) * 0.2f) * 0.3f;
        float r = 146 / 255f, g = 0, b = 0, a = .8f;
        vert.addVertex(mat, size, size, 0).setColor(r, g, b, a).setUv(0, 0).setLight(0xff00ff);
        vert.addVertex(mat, size, -size, 0).setColor(r, g, b, a).setUv(0, 1).setLight(0xff00ff);
        vert.addVertex(mat, -size, -size, 0).setColor(r, g, b, a).setUv(1, 1).setLight(0xff00ff);
        vert.addVertex(mat, -size, size, 0).setColor(r, g, b, a).setUv(1, 0).setLight(0xff00ff);
        vert.addVertex(mat, -size, size, 0).setColor(r, g, b, a).setUv(1, 0).setLight(0xff00ff);
        vert.addVertex(mat, -size, -size, 0).setColor(r, g, b, a).setUv(1, 1).setLight(0xff00ff);
        vert.addVertex(mat, size, -size, 0).setColor(r, g, b, a).setUv(0, 1).setLight(0xff00ff);
        vert.addVertex(mat, size, size, 0).setColor(r, g, b, a).setUv(0, 0).setLight(0xff00ff);
        stack.popPose();
    }
}
