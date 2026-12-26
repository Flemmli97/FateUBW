package io.github.flemmli97.fateubw.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.flemmli97.fateubw.client.render.FateRenderUtils;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.tenshilib.client.render.RenderUtils;
import io.github.flemmli97.tenshilib.common.entity.BeamEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public abstract class BeamRendererV2<T extends BeamEntity> extends EntityRenderer<T> {

    protected final int precision;

    private int red = 255;
    private int green = 255;
    private int blue = 255;
    protected int alpha = 255;

    private int innerR = 255, innerG = 255, innerB = 255, innerA = 255;
    private int outerR = 255, outerG = 255, outerB = 255, outerA = 255;

    public BeamRendererV2(EntityRendererProvider.Context ctx) {
        this(ctx, 8);
    }

    public BeamRendererV2(EntityRendererProvider.Context ctx, int precision) {
        super(ctx);
        this.precision = precision;
    }

    public void setInnerColor(int hexColor) {
        this.innerR = hexColor >> 16 & 255;
        this.innerG = hexColor >> 8 & 255;
        this.innerB = hexColor & 255;
        this.innerA = hexColor >> 24 & 255;
    }

    public void setOuterColor(int hexColor) {
        this.outerR = hexColor >> 16 & 255;
        this.outerG = hexColor >> 8 & 255;
        this.outerB = hexColor & 255;
        this.outerA = hexColor >> 24 & 255;
    }

    public void setColor(int hexColor) {
        this.setColor(hexColor >> 16 & 255, hexColor >> 8 & 255, hexColor & 255, hexColor >> 24 & 255);
    }

    public void setColor(int red, int green, int blue) {
        this.setColor(red, green, blue, this.alpha);
    }

    public void setColor(int red, int green, int blue, int alpha) {
        this.red = red;
        this.blue = blue;
        this.green = green;
        this.alpha = alpha;
    }

    public void setAlpha(int alpha) {
        this.alpha = alpha;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        entity.updateYawPitch();
        float dist = (float) entity.hitVec().distanceTo(entity.startVec());
        float width = this.widthFunc(entity, partialTick);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YN.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) + 90));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        boolean playerView = !entity.shouldRender3d(Minecraft.getInstance().cameraEntity, Minecraft.getInstance().options.getCameraType().ordinal());
        if (playerView) {
            poseStack.translate(0, -0.5, 0);
            poseStack.mulPose(Axis.XP.rotationDegrees(30));
            poseStack.translate(0, -0.1, 0);
            poseStack.mulPose(Axis.XP.rotationDegrees(60));
        } else {
            poseStack.mulPose(Axis.ZP.rotationDegrees(-90));
        }
        if (playerView) {
            this.renderPlayerViewBeam(entity, dist, width, poseStack, buffer, packedLight, partialTick);
        } else {
            width *= 0.5f;
            this.renderBeam(entity, dist, width, poseStack, buffer, packedLight, partialTick);
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    protected void renderPlayerViewBeam(T entity, float dist, float width, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        this.setColor(this.innerR, this.innerG, this.innerB, this.innerA);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.getColorizeTexture(FateRenderUtils.BLANK)), dist, width * 0.6f,
                0, 0, packedLight);
        this.setColor(this.outerR, this.outerG, this.outerB, this.outerA);
        poseStack.translate(0, 0, 0.005);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.entityTranslucentAdditiveCull(FateRenderUtils.BLANK)), dist, width * 0.9f,
                0, 0, packedLight);
        poseStack.translate(0, 0, -0.01);
        this.renderBeam(poseStack, buffer.getBuffer(FateRenders.entityTranslucentAdditiveCull(FateRenderUtils.BLANK)), dist, width * 0.9f,
                0, 0, packedLight);
        poseStack.translate(0, 0, 0.005);
    }

    protected void renderBeam(T entity, float dist, float width, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTextureNoCull(FateRenderUtils.BLANK), poseStack,
                this.innerR / 255f, this.innerG / 255f, this.innerB / 255f, this.innerA / 255f,
                this.innerR / 255f, this.innerG / 255f, this.innerB / 255f, this.innerA / 255f,
                width * 0.6f, width * 0.6f, this.precision, dist,
                LightTexture.FULL_BRIGHT, false,
                0, 0, 1, 1);
        RenderUtils.renderCylinder(buffer, FateRenders.entityTranslucentAdditive(FateRenderUtils.BLANK), poseStack,
                this.outerR / 255f, this.outerG / 255f, this.outerB / 255f, this.outerA / 255f,
                this.outerR / 255f, this.outerG / 255f, this.outerB / 255f, this.outerA / 255f,
                width * 0.9f, width * 0.9f, this.precision, dist,
                LightTexture.FULL_BRIGHT, false,
                0, 0, 1, 1);
    }

    protected void renderBeam(PoseStack stack, VertexConsumer build, float length, float width, float uOffset, float vOffset, int light) {
        Matrix4f matrix4f = stack.last().pose();
        this.buildQuad(matrix4f, stack.last(), build, length, width, -width,
                uOffset, vOffset, uOffset + 1, vOffset + 1, light, true);
    }

    protected void buildQuad(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer build, float length, float minY, float maxY,
                             float u0, float v0, float u1, float v1, int light, boolean bothSided) {
        this.buildVertex(matrix4f, pose, build, 0, minY, 0, u0, v0, 0, 0, 1, light);
        this.buildVertex(matrix4f, pose, build, 0 + length, minY, 0, u1, v0, 0, 0, 1, light);
        this.buildVertex(matrix4f, pose, build, 0 + length, maxY, 0, u1, v1, 0, 0, 1, light);
        this.buildVertex(matrix4f, pose, build, 0, maxY, 0, u0, v1, 0, 0, 1, light);
        if (bothSided) {
            this.buildVertex(matrix4f, pose, build, 0, maxY, 0, u0, v0, 0, 0, 1, light);
            this.buildVertex(matrix4f, pose, build, 0 + length, maxY, 0, u1, v0, 0, 0, 1, light);
            this.buildVertex(matrix4f, pose, build, 0 + length, minY, 0, u1, v1, 0, 0, 1, light);
            this.buildVertex(matrix4f, pose, build, 0, minY, 0, u0, v1, 0, 0, 1, light);
        }
    }

    protected void buildVertex(Matrix4f matrix4f, PoseStack.Pose pose, VertexConsumer builder, float x, float y, float z, float u, float v, float nX, float nY, float nZ, int light) {
        builder.addVertex(matrix4f, x, y, z).setColor(this.red, this.green, this.blue, this.alpha)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nX, nY, nZ);
    }

    public float widthFunc(T entity, float partialTick) {
        float prog = Math.clamp((entity.livingTicks() + partialTick) / (float) entity.livingTickMax(), 0, 1);
        return (float) (entity.radius() * 2 * (Math.sin(Math.sqrt(prog) * Math.PI)));
    }
}
