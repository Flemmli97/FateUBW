package io.github.flemmli97.fateubw.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.tenshilib.client.model.ItemHolderModel;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public abstract class ConditionalServantLayer<T extends BaseServant, M extends EntityModel<T> & ItemHolderModel> extends RenderLayer<T, M> {

    protected final RenderLayerParent<T, M> renderer;
    private final ResourceLocation condition;

    public ConditionalServantLayer(RenderLayerParent<T, M> renderer, ResourceLocation condition) {
        super(renderer);
        this.renderer = renderer;
        this.condition = condition;
    }

    @Override
    public final void render(PoseStack stack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        Object2FloatMap<ResourceLocation> conditions = entity.layerConditions(partialTick);
        float prog;
        if (conditions == null || (prog = conditions.getFloat(this.condition)) == 0)
            return;
        this.renderLayer(stack, buffer, light, entity, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch, prog);
    }

    public abstract void renderLayer(PoseStack stack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, float progress);
}