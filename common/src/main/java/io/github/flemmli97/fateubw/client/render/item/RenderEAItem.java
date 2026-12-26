package io.github.flemmli97.fateubw.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.client.ClientHandler;
import io.github.flemmli97.fateubw.client.model.EAModel;
import io.github.flemmli97.fateubw.client.render.FateRenderUtils;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.fateubw.common.registry.FateDataComponents;
import io.github.flemmli97.tenshilib.client.render.RenderUtils;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RenderEAItem extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation TEXTURE = Fate.modRes("textures/item/enuma_elish.png");

    private final EAModel model = new EAModel();
    private final RenderUtils.BeamBuilder beam = createBeam();

    public RenderEAItem(BlockEntityRenderDispatcher blockEntityRenderDispatcher, EntityModelSet entityModelSet) {
        super(blockEntityRenderDispatcher, entityModelSet);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
        render(stack, transformType, matrixStack, buffer, combinedLight, combinedOverlay, this.beam, this.model);
    }

    public static RenderUtils.BeamBuilder createBeam() {
        RenderUtils.BeamBuilder beam = new RenderUtils.BeamBuilder();
        beam.setStartColor(0, 0, 0, 200);
        beam.setRenderType(FateRenders.TRANSLUCENTCOLOR);
        return beam;
    }

    public static void render(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, RenderUtils.BeamBuilder beam, EAModel model) {
        poseStack.pushPose();
        // offset of a json based item model and an entity model
        poseStack.translate(8 / 16., 24 / 16., 8 / 16.);
        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, 1.0F);
        VertexConsumer builder = ItemRenderer.getFoilBufferDirect(buffer, model.renderType(TEXTURE), true, stack.hasFoil());
        model.spinBlade(ClientHandler.clientTick, ClientHandler.getPartialTicks());
        model.renderToBuffer(poseStack, builder, combinedLight, combinedOverlay, CommonColors.WHITE);
        poseStack.popPose();

        if (stack.has(FateDataComponents.GLOWING_ITEM.get()) && transformType != ItemDisplayContext.GUI) {
            poseStack.translate(0, -1.3, 0);
            float offset = ClientHandler.clientTick / 20f;
            poseStack.pushPose();
            float r = 80 / 255f;
            float radius = 0.3f;
            float length = 2;
            RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(FateRenderUtils.ANISOTROPIC_45_NOISE), poseStack,
                    r, 0, 0, 0,
                    r, 0, 0, 1,
                    radius, radius, 8, length * 0.15f,
                    LightTexture.FULL_BRIGHT, false,
                    0 - offset, 0 + offset, 1 - offset, 0.15f + offset);
            poseStack.translate(0, length * 0.15f, 0);
            RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(FateRenderUtils.ANISOTROPIC_45_NOISE), poseStack,
                    r, 0, 0, 1,
                    r, 0, 0, 0,
                    radius, radius, 8, length * 0.85f,
                    LightTexture.FULL_BRIGHT, false,
                    0 - offset, 0.15f + offset, 1 - offset, 1 + offset);
            poseStack.popPose();
            offset += 0.4f;
            RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(FateRenderUtils.ANISOTROPIC_45_NOISE), poseStack,
                    0, 0, 0, 0,
                    0, 0, 0, 0.4f,
                    radius, radius, 8, length * 0.15f,
                    LightTexture.FULL_BRIGHT, false,
                    0 - offset, 0 + offset, 1 - offset, 0.15f + offset);
            poseStack.translate(0, length * 0.15f, 0);
            RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(FateRenderUtils.ANISOTROPIC_45_NOISE), poseStack,
                    0, 0, 0, 0.4f,
                    0, 0, 0, 0,
                    radius, radius, 8, length * 0.85f,
                    LightTexture.FULL_BRIGHT, false,
                    0 - offset, 0.15f + offset, 1 - offset, 1 + offset);
        }
        poseStack.popPose();
    }
}
