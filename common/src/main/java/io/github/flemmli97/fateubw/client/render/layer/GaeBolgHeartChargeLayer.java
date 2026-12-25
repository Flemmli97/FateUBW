package io.github.flemmli97.fateubw.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.servant.Cuchulainn;
import io.github.flemmli97.tenshilib.client.model.ItemHolderModel;
import io.github.flemmli97.tenshilib.client.render.RenderUtils;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

public class GaeBolgHeartChargeLayer<T extends BaseServant, M extends EntityModel<T> & ItemHolderModel> extends ConditionalServantLayer<T, M> {

    public static final ResourceLocation TEXTURE = Fate.modRes("textures/misc/ridged_noise.png");

    public GaeBolgHeartChargeLayer(RenderLayerParent<T, M> renderer) {
        super(renderer, Cuchulainn.GAE_BOLG_CHARGING_HEART);
    }

    @Override
    public void renderLayer(PoseStack stack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, float progress) {
        stack.pushPose();
        stack.translate(0, 1.5, 0);
        stack.scale(1, -1, 1);
        stack.translate(0, entity.getBbHeight() * 0.5, -entity.getBbWidth() * 2.5);
        stack.mulPose(Axis.XP.rotationDegrees(90));
        float r = 146 / 255f, g = 0, b = 0, a = 1 * progress;
        float offset = (entity.tickCount + partialTick) / 50;
        float firstWidth = entity.getBbHeight() * 0.55f; // Note because its rotated its BBHeight
        float firstHeight = entity.getBbWidth() * 0.75f;
        RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(TEXTURE), stack,
                r, g, b, a,
                r, g, b, a * 0.6f,
                0, firstWidth, 20, firstHeight,
                LightTexture.FULL_BRIGHT, false,
                0, 0 + offset, 1, 0.25f + offset);
        stack.translate(0, firstHeight, 0);
        RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(TEXTURE), stack,
                r, g, b, a * 0.6f,
                r, g, b, 0,
                firstWidth, entity.getBbHeight() * 1, 20, entity.getBbWidth() * 3,
                LightTexture.FULL_BRIGHT, false,
                0, 0.25f + offset, 1, 0.25f + 1 + offset);
        stack.popPose();
    }
}
