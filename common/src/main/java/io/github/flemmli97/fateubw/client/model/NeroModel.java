package io.github.flemmli97.fateubw.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.flemmli97.fateubw.client.ClientRegister;
import io.github.flemmli97.fateubw.common.entity.servant.Nero;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.tenshilib.client.model.ModelPartsContainer;
import io.github.flemmli97.tenshilib.client.model.PoseExtended;
import net.minecraft.resources.ResourceLocation;

public class NeroModel<T extends Nero> extends ServantModel<T> {

    public static final ResourceLocation LOCATION = ClientRegister.servantLocation(FateEntities.NERO_SABER);

    private ModelPartsContainer.ModelPartExtended dress;

    public NeroModel() {
        super(LOCATION);
    }

    @Override
    protected void onModelReload(ModelPartsContainer model) {
        super.onModelReload(model);
        this.dress = model.getPart("TranslucentDress");
        model.getOptionalPart("Rose").ifPresent(part -> part.updateDefaultPose(PoseExtended.ZERO));
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.dress.visible = false;
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPartsContainer.ModelPartExtended[] translucentParts() {
        return new ModelPartsContainer.ModelPartExtended[]{this.dress};
    }
}
