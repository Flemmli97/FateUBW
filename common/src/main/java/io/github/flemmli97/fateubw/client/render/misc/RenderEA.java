package io.github.flemmli97.fateubw.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.flemmli97.fateubw.client.render.FateRenderUtils;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.fateubw.common.entity.misc.EnumaElish;
import io.github.flemmli97.tenshilib.client.render.RenderUtils;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RenderEA extends BeamRendererV2<EnumaElish> {

    public RenderEA(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.setOuterColor(0x667c1900);
    }

    @Override
    protected void renderPlayerViewBeam(EnumaElish entity, float dist, float width, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        super.renderPlayerViewBeam(entity, dist, width, poseStack, buffer, packedLight, partialTick);
        float offset = entity.tickCount / 10f;
        poseStack.pushPose();
        poseStack.translate(0, 0, 0.01);
        this.setColor(140, 0, 0, 160);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.getColorizeTexture(FateRenderUtils.RIDGED_NOISE_2)), dist, width,
                0, offset, packedLight);
        this.setColor(0, 0, 0, 50);
        poseStack.translate(0, 0, 0.005);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.getColorizeTexture(FateRenderUtils.RIDGED_NOISE_2)), dist, width * 0.95f,
                0, offset + 0.6f, packedLight);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0, 0, -0.01);
        this.setColor(140, 0, 0, 160);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.getColorizeTexture(FateRenderUtils.RIDGED_NOISE_2)), dist, width,
                0, offset, packedLight);
        this.setColor(0, 0, 0, 50);
        poseStack.translate(0, 0, -0.005);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.getColorizeTexture(FateRenderUtils.RIDGED_NOISE_2)), dist, width * 0.95f,
                0, offset + 0.6f, packedLight);
        poseStack.popPose();
    }

    @Override
    protected void renderBeam(EnumaElish entity, float dist, float width, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        super.renderBeam(entity, dist, width, poseStack, buffer, packedLight, partialTick);
        float offset = entity.tickCount / 10f;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTick) * 10));
        RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTextureNoCull(FateRenderUtils.RIDGED_NOISE_2), poseStack,
                140 / 255f, 0, 0, 0.7f,
                140 / 255f, 0, 0, 0.7f,
                width, width, this.precision, dist,
                LightTexture.FULL_BRIGHT, false,
                0, 0 + offset, 1, 1 + offset);
        offset += 0.6f;
        RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTextureNoCull(FateRenderUtils.RIDGED_NOISE_2), poseStack,
                0, 0, 0, 0.2F,
                0, 0, 0, 0.2F,
                width * 0.95f, width * 0.95f, this.precision, dist,
                LightTexture.FULL_BRIGHT, false,
                0, 0 + offset, 1, 1 + offset);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EnumaElish enumaElish) {
        return FateRenderUtils.BLANK;
    }
}
