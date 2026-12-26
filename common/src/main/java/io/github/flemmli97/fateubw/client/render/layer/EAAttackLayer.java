package io.github.flemmli97.fateubw.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.client.render.FateRenderUtils;
import io.github.flemmli97.fateubw.client.render.FateRenders;
import io.github.flemmli97.fateubw.common.entity.servant.Gilgamesh;
import io.github.flemmli97.tenshilib.client.data.GeoModelManager;
import io.github.flemmli97.tenshilib.client.data.ReloadableCache;
import io.github.flemmli97.tenshilib.client.model.ItemHolderModel;
import io.github.flemmli97.tenshilib.client.model.ModelPartsContainer;
import io.github.flemmli97.tenshilib.client.render.RenderUtils;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class EAAttackLayer<M extends EntityModel<Gilgamesh> & ItemHolderModel> extends RenderLayer<Gilgamesh, M> {

    private static final ResourceLocation CUBE_TEXTURE = Fate.modRes("textures/entity/cube.png");

    protected final ReloadableCache<ModelPartsContainer> glowCube;
    private final RenderUtils.BeamBuilder beam = createBeam();

    public EAAttackLayer(RenderLayerParent<Gilgamesh, M> renderer) {
        super(renderer);
        this.glowCube = GeoModelManager.getInstance().getModel(Fate.modRes("cube"));
    }

    public static RenderUtils.BeamBuilder createBeam() {
        RenderUtils.BeamBuilder beam = new RenderUtils.BeamBuilder();
        beam.setStartColor(255, 162, 162, 210);
        beam.setEndColor(255, 162, 162, 0);
        return beam;
    }

    @Override
    public final void render(PoseStack stack, MultiBufferSource buffer, int light, Gilgamesh entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        AnimationState anim = entity.getAnimationHandler().getAnimation();
        if (anim == null || !anim.is(Gilgamesh.EA, Gilgamesh.EA_FULL)) {
            return;
        }
        if (anim.isPast("start_attack") && !anim.isPast("wind_end")) {
            stack.pushPose();
            float offset = entity.tickCount / 20f;
            stack.translate(0, 2, 0);
            stack.scale(1, -1, 1);
            RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(FateRenderUtils.ANISOTROPIC_45_NOISE), stack,
                    180 / 255f, 0, 0, 1,
                    180 / 255f, 0, 0, 0,
                    entity.getBbWidth() * 4.5f, entity.getBbWidth() * 4.5f, 20, entity.getBbHeight() * 6,
                    LightTexture.FULL_BRIGHT, false,
                    0 - offset, 0 + offset, 1 - offset, 1 + offset);
            offset += 0.3f;
            RenderUtils.renderCylinder(buffer, FateRenders.getColorizeTexture(FateRenderUtils.ANISOTROPIC_45_NOISE), stack,
                    1, 1, 1, 0.3f,
                    1, 1, 1, 0,
                    entity.getBbWidth() * 4.25f, entity.getBbWidth() * 4.25f, 20, entity.getBbHeight() * 7,
                    LightTexture.FULL_BRIGHT, false,
                    0 - offset, 0 + offset, 1 - offset, 1 + offset);
            stack.popPose();
        }
        if (anim.isPast("charge_above_start") && !anim.isPast("charge_above_end")) {
            stack.pushPose();
            this.getParentModel().transform(HumanoidArm.RIGHT, stack);
            stack.scale(0.2f, 0.2f, 0.2f);
            stack.translate(0, -1, -6);
            ModelPartsContainer.ModelPartExtended root = this.glowCube.get().getPart("center");
            root.resetAll();
            root.zRot = (entity.tickCount + partialTick) * 20 * Mth.DEG_TO_RAD;
            root.render(stack, buffer.getBuffer(FateRenders.getColorizeTextureNoCull(CUBE_TEXTURE)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    0xffff5151);
            stack.translate(0, 1, 0);
            RenderUtils.renderGradientBeams3d(stack, buffer, 12, 3, entity.tickCount, partialTick, 90 / 200f, 32, this.beam);
            stack.popPose();
        }
    }
}
