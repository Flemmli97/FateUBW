package io.github.flemmli97.fateubw.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.client.render.vertex.ClippingVertexConsumerWrapper;
import io.github.flemmli97.fateubw.mixin.RenderTypeAccessor;
import io.github.flemmli97.tenshilib.client.render.vertex.VertexUtils;
import io.github.flemmli97.tenshilib.client.shader.ShaderRegister;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;

public class FateRenders extends RenderType {

    private static boolean INIT;

    private static ShaderInstance CORRUPTED_SHADER_INSTANCE;
    private static ShaderInstance CLIPPED_SHADER_INSTANCE;
    private static ShaderInstance FULL_BRIGHT_INSTANCE;
    private static ShaderInstance BABYLON_SHADER_INSTANCE;
    private static ShaderInstance PARTICLE_COLORIZE_SHADER_INSTANCE;
    private static ShaderInstance ENTITY_MASKED;

    private static final ShaderStateShard CORRUPTED_SHADER = new ShaderStateShard(() -> CORRUPTED_SHADER_INSTANCE);
    private static final ShaderStateShard CLIPPED_SHADER = new ShaderStateShard(() -> CLIPPED_SHADER_INSTANCE);
    private static final ShaderStateShard FULL_BRIGHT_SHADER = new ShaderStateShard(() -> FULL_BRIGHT_INSTANCE);
    private static final ShaderStateShard BABYLON_SHADER = new ShaderStateShard(() -> BABYLON_SHADER_INSTANCE);
    private static final ShaderStateShard ENTITY_MASKED_SHADER = new ShaderStateShard(() -> ENTITY_MASKED);
    private static final ShaderStateShard PARTICLE_COLORIZE_SHADER = new ShaderStateShard(() -> PARTICLE_COLORIZE_SHADER_INSTANCE);

    private static final TransparencyStateShard CORRUPTED_OVERLAY_TRANSPARENCY = new TransparencyStateShard("fateubw:corrupted_overlay_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.SRC_COLOR);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    private static final ResourceLocation CORRUPTED_TEXTURE = Fate.modRes("textures/misc/corrupted_overlay.png");

    private static final VertexFormat POSITION_COLOR_TEX_TIME = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("Color", VertexFormatElement.COLOR)
            .add("UV0", VertexFormatElement.UV0)
            .add("Time", VertexUtils.SINGLE_FLOAT.element().get()).build();
    private static final VertexFormat CLIPPING_NEW_ENTITY = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("Color", VertexFormatElement.COLOR)
            .add("UV0", VertexFormatElement.UV0)
            .add("UV1", VertexFormatElement.UV1)
            .add("UV2", VertexFormatElement.UV2)
            .add("Normal", VertexFormatElement.NORMAL)
            .add("ClippingPlane", VertexUtils.VEC4f.element().get())
            .add("ClippingColor", ClippingVertexConsumerWrapper.CLIP_COLOR.element().get())
            .add("ClippingWidth", VertexUtils.SINGLE_FLOAT.element().get())
            .padding(1)
            .build();
    private static final Function<VertexFormat, VertexFormat> CLIPPING_FORMATS = Util.memoize((format) -> {
        VertexFormat.Builder vertexFormat = VertexFormat.builder();
        int size = 0;
        for (VertexFormatElement f : format.getElements()) {
            vertexFormat.add(format.getElementName(f), f);
            size += f.byteSize();
        }
        int padding = format.getVertexSize() - size;
        return vertexFormat.add("ClippingPlane", VertexUtils.VEC4f.element().get())
                .add("ClippingColor", ClippingVertexConsumerWrapper.CLIP_COLOR.element().get())
                .add("ClippingWidth", VertexUtils.SINGLE_FLOAT.element().get())
                .padding(padding)
                .build();
    });

    public static final RenderType BABYLON_RENDER = RenderType.create("fateubw:babylon", POSITION_COLOR_TEX_TIME, VertexFormat.Mode.QUADS, 256, false, false, CompositeState.builder()
            .setShaderState(BABYLON_SHADER)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .createCompositeState(false));
    public static final RenderType TRANSLUCENTCOLOR = RenderType.create("fateubw:translucent_color", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, true, RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
            .setWriteMaskState(COLOR_DEPTH_WRITE)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setOutputState(WEATHER_TARGET).createCompositeState(false));
    public static final RenderType CORRUPTED_OVERLAY = RenderType.create("fateubw:corrupted_overlay", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.builder()
            .setShaderState(CORRUPTED_SHADER)
            .setTextureState(new RenderStateShard.TextureStateShard(CORRUPTED_TEXTURE, true, false))
            .setWriteMaskState(COLOR_WRITE)
            .setCullState(NO_CULL)
            .setTransparencyState(CORRUPTED_OVERLAY_TRANSPARENCY)
            .setDepthTestState(EQUAL_DEPTH_TEST)
            .setTexturingState(GLINT_TEXTURING).createCompositeState(false));
    public static final RenderType TRAIL_TRANSLUCENT = RenderType.create("fateubw:trail_translucent", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true, RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setCullState(NO_CULL).createCompositeState(false));

    private static final BiFunction<ResourceLocation, ResourceLocation, RenderType> MASKED_ENTITY_CUTOUT = Util.memoize((texture, mask) -> RenderType.create("fateubw:masked_entity_cutout", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, CompositeState.builder()
            .setShaderState(ENTITY_MASKED_SHADER)
            .setTextureState(MultiTextureStateShard.builder().add(texture, false, false).add(mask, false, false).build())
            .setTransparencyState(NO_TRANSPARENCY)
            .setLightmapState(LIGHTMAP)
            .createCompositeState(true)));
    private static final Function<RenderType, RenderType> CLIPPED = Util.memoize((wrapped) ->
            wrapped.format().contains(ClippingVertexConsumerWrapper.CLIP_COLOR.element().get()) ? wrapped :
                    new RenderType("fateubw_rendertype_clipped_" + wrapped, CLIPPING_FORMATS.apply(wrapped.format()), wrapped.mode(), wrapped.bufferSize(),
                            wrapped.affectsCrumbling(), ((RenderTypeAccessor) wrapped).fateubw$getSortOnUpload(), () -> {
                        wrapped.setupRenderState();
                        CLIPPED_SHADER.setupRenderState();
                    }, () -> {
                        wrapped.clearRenderState();
                        CLIPPED_SHADER.clearRenderState();
                    }) {
                    });
    private static final Function<ResourceLocation, RenderType> FULL_BRIGHT_TEXT = Util.memoize((location) -> {
        CompositeState compositeState = RenderType.CompositeState.builder().setShaderState(FULL_BRIGHT_SHADER).setTextureState(new RenderStateShard.TextureStateShard(location, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setLightmapState(LIGHTMAP).setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE).createCompositeState(true);
        return RenderType.create("fateubw:texture_full_bright", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 256, true, true, compositeState);
    });
    private static final Function<ResourceLocation, RenderType> ENTITY_TRANSLUCENT_SEPARATE = Util.memoize((location) -> {
        CompositeState rendertype$compositestate = RenderType.CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER).setTextureState(new RenderStateShard.TextureStateShard(location, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true);
        return create("fateubw:entity_translucent_separate", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, rendertype$compositestate);
    });
    private static final Function<ResourceLocation, RenderType> ENTITY_ADDITIVE_TRANSLUCENCY = Util.memoize((location) -> {
        CompositeState rendertype$compositestate = RenderType.CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER).setTextureState(new RenderStateShard.TextureStateShard(location, false, false)).setTransparencyState(ADDITIVE_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true);
        return create("fateubw:entity_translucent_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, rendertype$compositestate);
    });
    private static final Function<ResourceLocation, RenderType> ENTITY_ADDITIVE_TRANSLUCENCY_CULL = Util.memoize((location) -> {
        CompositeState rendertype$compositestate = RenderType.CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER).setTextureState(new RenderStateShard.TextureStateShard(location, false, false)).setTransparencyState(ADDITIVE_TRANSPARENCY).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true);
        return create("fateubw:entity_translucent_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, rendertype$compositestate);
    });
    private static final Function<ResourceLocation, RenderType> PARTICLE_COLORIZE = Util.memoize((location) -> {
        CompositeState rendertype$compositestate = RenderType.CompositeState.builder().setShaderState(PARTICLE_COLORIZE_SHADER).setTextureState(new RenderStateShard.TextureStateShard(location, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(false);
        return create("fateubw:particle_colorize", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 1536, true, true, rendertype$compositestate);
    });
    private static final Function<ResourceLocation, RenderType> PARTICLE_COLORIZE_NO_CULL = Util.memoize((location) -> {
        CompositeState rendertype$compositestate = RenderType.CompositeState.builder().setShaderState(PARTICLE_COLORIZE_SHADER).setTextureState(new RenderStateShard.TextureStateShard(location, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(false);
        return create("fateubw:particle_colorize_no_cull", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 1536, true, true, rendertype$compositestate);
    });

    public static void registerShader() {
        ShaderRegister.INSTANCE.register(Fate.MODID, register -> {
            try {
                register.register(Fate.modRes("rendertype_corrupted"), DefaultVertexFormat.POSITION_TEX,
                        shaderInstance -> FateRenders.CORRUPTED_SHADER_INSTANCE = shaderInstance);
                register.register(Fate.modRes("rendertype_clipped"), CLIPPING_NEW_ENTITY,
                        shaderInstance -> FateRenders.CLIPPED_SHADER_INSTANCE = shaderInstance);
                register.register(Fate.modRes("texture_full_bright"), DefaultVertexFormat.POSITION_TEX_COLOR,
                        shaderInstance -> FateRenders.FULL_BRIGHT_INSTANCE = shaderInstance);
                register.register(Fate.modRes("babylon"), POSITION_COLOR_TEX_TIME,
                        shaderInstance -> FateRenders.BABYLON_SHADER_INSTANCE = shaderInstance);
                register.register(Fate.modRes("particle_colorize"), DefaultVertexFormat.PARTICLE,
                        shaderInstance -> FateRenders.PARTICLE_COLORIZE_SHADER_INSTANCE = shaderInstance);
                register.register(Fate.modRes("rendertype_entity_masked"), DefaultVertexFormat.NEW_ENTITY,
                        shaderInstance -> FateRenders.ENTITY_MASKED = shaderInstance);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void addRendertype(Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder> map) {
        if (INIT)
            return;
        INIT = true;
        map.computeIfAbsent(FateRenders.CORRUPTED_OVERLAY, e -> new ByteBufferBuilder(FateRenders.CORRUPTED_OVERLAY.bufferSize()));
    }

    public static RenderType entityCutoutMasked(ResourceLocation location, ResourceLocation mask) {
        return MASKED_ENTITY_CUTOUT.apply(location, mask);
    }

    public static RenderType getClippedRendertype(RenderType origin) {
        return CLIPPED.apply(origin);
    }

    public static RenderType getFullBrightText(ResourceLocation texture) {
        return FULL_BRIGHT_TEXT.apply(texture);
    }

    /**
     * Equivalent to {@link RenderType#entityTranslucent(ResourceLocation, boolean)} with outline = true
     * But by having this as a new RenderType it will be treated as a new buffer and some translucent issues will be resolved
     */
    public static RenderType entityTranslucentSeparate(ResourceLocation location) {
        return ENTITY_TRANSLUCENT_SEPARATE.apply(location);
    }

    public static RenderType entityTranslucentAdditive(ResourceLocation location) {
        return ENTITY_ADDITIVE_TRANSLUCENCY.apply(location);
    }

    public static RenderType entityTranslucentAdditiveCull(ResourceLocation location) {
        return ENTITY_ADDITIVE_TRANSLUCENCY_CULL.apply(location);
    }

    public static RenderType getColorizeTexture(ResourceLocation texture) {
        return PARTICLE_COLORIZE.apply(texture);
    }

    public static RenderType getColorizeTextureNoCull(ResourceLocation texture) {
        return PARTICLE_COLORIZE_NO_CULL.apply(texture);
    }

    public static Vector4f createClippingPlane(Vector3f normal, Entity from, float offset) {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 viewPos = cam.getPosition();
        viewPos = viewPos.subtract(from.position());
        double dist = (normal.x() * viewPos.x() + normal.y() * viewPos.y() + normal.z() * viewPos.z()) / Math.sqrt(normal.x() * normal.x() + normal.y() * normal.y() + normal.z() * normal.z());
        return new Vector4f(normal.x(), normal.y(), normal.z(), (float) dist + offset);
    }

    public static ShaderInstance getParticleColorizeShaderInstance() {
        return PARTICLE_COLORIZE_SHADER_INSTANCE;
    }

    private FateRenders(String string, VertexFormat vertexFormat, VertexFormat.Mode mode, int i, boolean bl, boolean bl2, Runnable runnable, Runnable runnable2) {
        super(string, vertexFormat, mode, i, bl, bl2, runnable, runnable2);
    }
}
