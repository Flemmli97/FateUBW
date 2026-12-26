package io.github.flemmli97.fateubw.client;

import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.client.model.MedeaModel;
import io.github.flemmli97.fateubw.client.model.NeroModel;
import io.github.flemmli97.fateubw.client.model.ServantModel;
import io.github.flemmli97.fateubw.client.particles.BlockParticle;
import io.github.flemmli97.fateubw.client.particles.LightningParticle;
import io.github.flemmli97.fateubw.client.particles.LightningSparkParticle;
import io.github.flemmli97.fateubw.client.particles.MagicCircleParticle;
import io.github.flemmli97.fateubw.client.particles.RingParticle;
import io.github.flemmli97.fateubw.client.particles.RosePetalParticle;
import io.github.flemmli97.fateubw.client.particles.SphereCloudParticle;
import io.github.flemmli97.fateubw.client.particles.SphereParticle;
import io.github.flemmli97.fateubw.client.particles.StrikeParticle;
import io.github.flemmli97.fateubw.client.particles.SwirlingCylinderParticle;
import io.github.flemmli97.fateubw.client.particles.TrailParticle;
import io.github.flemmli97.fateubw.client.render.RenderEmpty;
import io.github.flemmli97.fateubw.client.render.ServantRenderer;
import io.github.flemmli97.fateubw.client.render.layer.EAAttackLayer;
import io.github.flemmli97.fateubw.client.render.layer.GaeBolgHeartChargeLayer;
import io.github.flemmli97.fateubw.client.render.layer.GaeBolgThrowChargeLayer;
import io.github.flemmli97.fateubw.client.render.layer.PetrificationLayer;
import io.github.flemmli97.fateubw.client.render.misc.EmptyRender;
import io.github.flemmli97.fateubw.client.render.misc.RenderAestusDomusBeam;
import io.github.flemmli97.fateubw.client.render.misc.RenderArcherArrow;
import io.github.flemmli97.fateubw.client.render.misc.RenderBucephalos;
import io.github.flemmli97.fateubw.client.render.misc.RenderCaladbolg;
import io.github.flemmli97.fateubw.client.render.misc.RenderChainDagger;
import io.github.flemmli97.fateubw.client.render.misc.RenderEA;
import io.github.flemmli97.fateubw.client.render.misc.RenderEnkiduChains;
import io.github.flemmli97.fateubw.client.render.misc.RenderExcalibur;
import io.github.flemmli97.fateubw.client.render.misc.RenderGaeBolg;
import io.github.flemmli97.fateubw.client.render.misc.RenderGem;
import io.github.flemmli97.fateubw.client.render.misc.RenderGordius;
import io.github.flemmli97.fateubw.client.render.misc.RenderHassanCopy;
import io.github.flemmli97.fateubw.client.render.misc.RenderHoplite;
import io.github.flemmli97.fateubw.client.render.misc.RenderMagicBeam;
import io.github.flemmli97.fateubw.client.render.misc.RenderPegasus;
import io.github.flemmli97.fateubw.client.render.misc.RenderProjectileBlockingEntity;
import io.github.flemmli97.fateubw.client.render.misc.RenderReturningItem;
import io.github.flemmli97.fateubw.client.render.misc.RenderSpearProjectile;
import io.github.flemmli97.fateubw.client.render.misc.RenderStarfish;
import io.github.flemmli97.fateubw.client.render.misc.RenderTentacle;
import io.github.flemmli97.fateubw.client.render.misc.RenderThrownItem;
import io.github.flemmli97.fateubw.client.render.misc.RenderWeaponProjectile;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.registry.FateBlocks;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import io.github.flemmli97.fateubw.common.registry.FateParticles;
import io.github.flemmli97.tenshilib.client.particles.SpritedParticle;
import io.github.flemmli97.tenshilib.client.particles.TranslucentAddParticle;
import io.github.flemmli97.tenshilib.loader.registry.RegistryEntrySupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.lwjgl.glfw.GLFW;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class ClientRegister {

    public static void registerKeyBinding(Consumer<KeyMapping> consumer) {
        consumer.accept(ClientHandler.gui = new KeyMapping("fateubw.key.gui", GLFW.GLFW_KEY_H, "fateubw.keycategory"));
        consumer.accept(ClientHandler.special = new KeyMapping("fateubw.key.np", GLFW.GLFW_KEY_J, "fateubw.keycategory"));
        consumer.accept(ClientHandler.boost = new KeyMapping("fateubw.key.boost", GLFW.GLFW_KEY_N, "fateubw.keycategory"));
        consumer.accept(ClientHandler.target = new KeyMapping("fateubw.key.target", GLFW.GLFW_KEY_B, "fateubw.keycategory"));
    }

    public static void registerItemProps(ItemModelPropsRegister register) {
        register.register(FateItems.EXCALIBUR.get(), ItemModelProps.ACTIVE_ID, ItemModelProps.ACTIVE_ITEM_PROP);
        register.register(FateItems.MEDUSA_DAGGER.get(), ItemModelProps.THROWN_DAGGER_ID, ItemModelProps.THROWN_DAGGER_PROP);
        register.register(FateItems.EMIYAS_BOW.get(), ItemModelProps.BOW_PULL_ID, ItemModelProps.BOW_PULL_PROP);
        register.register(FateItems.EMIYAS_BOW.get(), ItemModelProps.CALADBOLG_ID, ItemModelProps.CALADBOLG_CHARGE);
        register.register(FateItems.GAEDEARG.get(), ItemModelProps.UNSEALED_ID, ItemModelProps.UNSEALED_PROP);
        register.register(FateItems.GAEBUIDHE.get(), ItemModelProps.UNSEALED_ID, ItemModelProps.UNSEALED_PROP);
    }

    public static void setupRenderLayers(BiConsumer<Block, RenderType> consumer) {
        consumer.accept(FateBlocks.ALTAR.get(), RenderType.cutout());
        consumer.accept(FateBlocks.GEM_ORE.get(), RenderType.cutout());
        consumer.accept(FateBlocks.ARTIFACT_ORE.get(), RenderType.cutout());
        consumer.accept(FateBlocks.DEEP_SLATE_GEM_ORE.get(), RenderType.cutout());
        consumer.accept(FateBlocks.DEEP_SLATE_ARTIFACT_ORE.get(), RenderType.cutout());
        consumer.accept(FateBlocks.CHALK.get(), RenderType.cutout());
    }

    public static void registerRenderers(EntityRendererRegister consumer) {
        registerServant(consumer, FateEntities.ARTORIA_SABER);
        registerServant(consumer, FateEntities.CU_CHULAINN_LANCER);
        consumer.register(FateEntities.CU_CHULAINN_LANCER.get(), manager -> new ServantRenderer<>(manager, new ServantModel<>(servantLocation(FateEntities.CU_CHULAINN_LANCER)),
                servantTexture(FateEntities.CU_CHULAINN_LANCER), 0.5f, GaeBolgThrowChargeLayer::new, GaeBolgHeartChargeLayer::new));
        registerServant(consumer, FateEntities.DIARMUID_LANCER);
        registerServant(consumer, FateEntities.EMIYA_ARCHER);
        registerServant(consumer, FateEntities.GILGAMESH_ARCHER, "Cup");
        consumer.register(FateEntities.GILGAMESH_ARCHER.get(), manager -> new ServantRenderer<>(manager, new ServantModel<>(servantLocation(FateEntities.GILGAMESH_ARCHER), "Cup"),
                servantTexture(FateEntities.GILGAMESH_ARCHER), 0.5f, EAAttackLayer::new));
        consumer.register(FateEntities.MEDEA_CASTER.get(), manager -> new ServantRenderer<>(manager, new MedeaModel<>(), servantTexture(FateEntities.MEDEA_CASTER), 0.5f));
        registerServant(consumer, FateEntities.GILLES_CASTER);
        registerServant(consumer, FateEntities.HERACLES_BERSERKER, 1);
        registerServant(consumer, FateEntities.LANCELOT_BERSERKER, 0.5f);
        registerServant(consumer, FateEntities.ISKANDER_RIDER, 0.5f);
        registerServant(consumer, FateEntities.MEDUSA_RIDER, 0.5f);
        registerServant(consumer, FateEntities.HASSAN_ASSASSIN);
        registerServant(consumer, FateEntities.SASAKI_ASSASSIN);
        registerServant(consumer, FateEntities.NERO_SABER);
        consumer.register(FateEntities.NERO_SABER.get(), manager -> new ServantRenderer<>(manager, new NeroModel<>(), servantTexture(FateEntities.NERO_SABER), 0.5f));

        consumer.register(FateEntities.EXCALIBUR.get(), RenderExcalibur::new);
        consumer.register(FateEntities.GAEBOLG.get(), RenderGaeBolg::new);
        consumer.register(FateEntities.ARCHER_ARROW.get(), RenderArcherArrow::new);
        consumer.register(FateEntities.CALADBOLG.get(), RenderCaladbolg::new);
        consumer.register(FateEntities.BABYLON.get(), RenderWeaponProjectile::new);
        consumer.register(FateEntities.EA.get(), RenderEA::new);
        consumer.register(FateEntities.MAGIC_BEAM.get(), RenderMagicBeam::new);
        consumer.register(FateEntities.MEDEA_CIRCLE.get(), RenderEmpty::new);
        consumer.register(FateEntities.GORDIUS_WHEEL.get(), RenderGordius::new);
        consumer.register(FateEntities.THROWN_ITEM.get(), RenderThrownItem::new);
        consumer.register(FateEntities.GEM.get(), RenderGem::new);
        consumer.register(FateEntities.MAGIC_SHOT.get(), EmptyRender::new);
        consumer.register(FateEntities.TENTACLE.get(), RenderTentacle::new);
        consumer.register(FateEntities.STARFISH_SHOT.get(), EmptyRender::new);
        consumer.register(FateEntities.ENKIDU_CHAINS.get(), RenderEnkiduChains::new);
        consumer.register(FateEntities.AESTUS_DOMUS_BEAM.get(), RenderAestusDomusBeam::new);
        consumer.register(FateEntities.PROJECTILE_BLOCKING_ENTITY.get(), RenderProjectileBlockingEntity::new);
        consumer.register(FateEntities.SPEAR.get(), RenderSpearProjectile::new);
        consumer.register(FateEntities.RETURNING_ITEM.get(), RenderReturningItem::new);
        consumer.register(FateEntities.WEAPON_PROJECTILE_SPAWNER.get(), EmptyRender::new);

        consumer.register(FateEntities.LESSER_MONSTER.get(), RenderStarfish::new);
        consumer.register(FateEntities.HASSAN_COPY.get(), RenderHassanCopy::new);
        consumer.register(FateEntities.PEGASUS.get(), RenderPegasus::new);
        consumer.register(FateEntities.DAGGER_HOOK.get(), RenderChainDagger::new);
        consumer.register(FateEntities.BUCEPHALOS.get(), RenderBucephalos::new);
        consumer.register(FateEntities.HOPLITE.get(), RenderHoplite::new);

        consumer.register(FateEntities.MULTIPART.get(), EmptyRender::new);
        consumer.register(FateEntities.GORDIUS_CHARIOT.get(), EmptyRender::new);
    }

    private static <T extends BaseServant> void registerServant(EntityRendererRegister consumer, RegistryEntrySupplier<EntityType<?>, EntityType<T>> reg, String... hiddenParts) {
        registerServant(consumer, reg, 0.5f, hiddenParts);
    }

    private static <T extends BaseServant> void registerServant(EntityRendererRegister consumer, RegistryEntrySupplier<EntityType<?>, EntityType<T>> reg, float shadow, String... hiddenParts) {
        consumer.register(reg.get(), manager -> new ServantRenderer<>(manager, new ServantModel<>(servantLocation(reg), hiddenParts), servantTexture(reg), shadow));
    }

    public static <T extends Entity> ResourceLocation servantLocation(RegistryEntrySupplier<EntityType<?>, EntityType<T>> reg) {
        return Fate.modRes("servant/" + reg.getID().getPath());
    }

    public static <T extends Entity> ResourceLocation servantTexture(RegistryEntrySupplier<EntityType<?>, EntityType<T>> reg) {
        return Fate.modRes("textures/entity/servant/" + reg.getID().getPath() + ".png");
    }

    public static void registerParticles(PartileRegister consumer) {
        consumer.register(FateParticles.LIGHT.get(), TranslucentAddParticle.Factory::new);
        consumer.register(FateParticles.TRAIL.get(), TrailParticle.Factory::new);
        consumer.register(FateParticles.RING.get(), RingParticle.Factory::new);
        consumer.register(FateParticles.FLASH.get(), TranslucentAddParticle.Factory::new);
        consumer.register(FateParticles.MAGIC_CIRCLE_1.get(), MagicCircleParticle.Factory::new);
        consumer.register(FateParticles.MAGIC_CIRCLE_2.get(), MagicCircleParticle.Factory::new);
        consumer.register(FateParticles.GLOWING_RING.get(), SpritedParticle.Translucent::new);
        consumer.register(FateParticles.ROSE_PETAL.get(), RosePetalParticle.Factory::new);
        consumer.register(FateParticles.SPHERE.get(), SphereParticle.Factory::new);
        consumer.register(FateParticles.SMOKE.get(), SpritedParticle.Opaque::new);
        consumer.register(FateParticles.LIGHTNING.get(), LightningParticle.Factory::new);
        consumer.register(FateParticles.LIGHTNING_SPARK.get(), LightningSparkParticle.Factory::new);
        consumer.register(FateParticles.SPHERE_CLOUD.get(), SphereCloudParticle.Factory::new);
        consumer.register(FateParticles.BLOCK.get(), BlockParticle.Factory::new);
        consumer.register(FateParticles.STRIKE.get(), StrikeParticle.Factory::new);
        consumer.register(FateParticles.SWIRLING_CYLINDER.get(), SwirlingCylinderParticle.Factory::new);
    }

    public static <T extends LivingEntity> void addLayersTo(LivingEntityRenderer<T, ?> renderer, Consumer<RenderLayer<T, ?>> layerConsumer) {
        layerConsumer.accept(new PetrificationLayer<>(renderer));
    }

    public interface EntityRendererRegister {

        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    public interface PartileRegister {

        <T extends ParticleOptions> void register(ParticleType<T> type, Function<SpriteSet, ParticleProvider<T>> provider);
    }

    public interface ItemModelPropsRegister {

        void register(Item item, ResourceLocation res, ClampedItemPropertyFunction function);
    }
}
