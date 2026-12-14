package io.github.flemmli97.fateubw.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.flemmli97.fateubw.client.model.TranslucentPartModel;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.tenshilib.client.model.ExtendedEntityModel;
import io.github.flemmli97.tenshilib.client.model.ModelPartsContainer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.Entity;

public class TranslucentPartsRender<T extends Entity, M extends ExtendedEntityModel<T> & TranslucentPartModel> extends RenderLayer<T, M> {

    private final ResourceLocation texture;

    public TranslucentPartsRender(RenderLayerParent<T, M> renderer, ResourceLocation texture) {
        super(renderer);
        this.texture = texture;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible())
            return;
        M parent = this.getParentModel();
        ModelPartsContainer.ModelPartExtended[] parts = parent.translucentParts();
        if (parts == null)
            return;
        for (ModelPartsContainer.ModelPartExtended part : parts) {
            boolean visible = part.visible;
            poseStack.pushPose();
            part.setAllVisible(true);
            part.setupPoseStackParents(poseStack);
            part.renderForced(poseStack, buffer.getBuffer(FateRenders.entityTranslucentSeparate(this.texture)), packedLight, OverlayTexture.NO_OVERLAY, CommonColors.WHITE);
            poseStack.popPose();
            part.setAllVisible(visible);
        }
    }
}
