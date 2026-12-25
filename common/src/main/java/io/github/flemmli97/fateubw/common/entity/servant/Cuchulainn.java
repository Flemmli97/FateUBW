package io.github.flemmli97.fateubw.common.entity.servant;

import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.api.datapack.ServantExtraData;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.BehaviourUtils;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.OneshotAnimationPlay;
import io.github.flemmli97.fateubw.common.entity.misc.GaeBolg;
import io.github.flemmli97.fateubw.common.entity.utils.ConditionStateTracker;
import io.github.flemmli97.fateubw.common.entity.utils.CooldownHolder;
import io.github.flemmli97.fateubw.common.entity.utils.ServantModelLike;
import io.github.flemmli97.fateubw.common.network.S2CScreenShake;
import io.github.flemmli97.fateubw.common.particles.StaticFacingParticleData;
import io.github.flemmli97.fateubw.common.particles.trail.TrailInfo;
import io.github.flemmli97.fateubw.common.particles.trail.TrailParticleData;
import io.github.flemmli97.fateubw.common.particles.trail.provider.entity.EntityWeaponTrailProvider;
import io.github.flemmli97.fateubw.common.registry.FateAttachments;
import io.github.flemmli97.fateubw.common.registry.FateDamageTypes;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import io.github.flemmli97.fateubw.common.registry.FateMobEffects;
import io.github.flemmli97.fateubw.common.registry.FateParticles;
import io.github.flemmli97.fateubw.common.registry.FateSounds;
import io.github.flemmli97.fateubw.common.utils.CombatUtils;
import io.github.flemmli97.fateubw.common.utils.TeleportUtils;
import io.github.flemmli97.fateubw.common.utils.Utils;
import io.github.flemmli97.fateubw.mixinhelper.InteractableMobExt;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.AttackBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.SelectableBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetAwayFromTarget;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetWithinDist;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.data.AnimationPlayHolder;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationDefinitionContainer;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationHandler;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationState;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationsBuilder;
import io.github.flemmli97.tenshilib.common.entity.data.SyncedDataContainer;
import io.github.flemmli97.tenshilib.common.particle.AdvancedParticleContainer;
import io.github.flemmli97.tenshilib.common.particle.data.ColorData;
import io.github.flemmli97.tenshilib.common.particle.data.ParticleMetaData;
import io.github.flemmli97.tenshilib.common.particle.data.ScaleData;
import io.github.flemmli97.tenshilib.common.registry.TenshilibSyncableEntityDatas;
import io.github.flemmli97.tenshilib.common.utils.TypedResource;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatMaps;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tslat.smartbrainlib.api.core.behaviour.ExtendedBehaviour;
import net.tslat.smartbrainlib.api.core.behaviour.custom.path.SetWalkTargetToAttackTarget;
import net.tslat.smartbrainlib.util.BrainUtils;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

public class Cuchulainn extends BaseServant implements InteractableMobExt {

    public static final ResourceLocation GAE_BOLG_CHARGING = Fate.modRes("gae_bolg_charge");
    public static final ResourceLocation GAE_BOLG_CHARGING_HEART = Fate.modRes("gae_bolg_heart");

    private static final float ATTACK_MOVE_SPEED = 1.8f;

    protected static final EntityDataAccessor<Boolean> BATTLE_CONTINUATION = SynchedEntityData.defineId(Cuchulainn.class, EntityDataSerializers.BOOLEAN);

    public static final AnimationsBuilder BUILDER = new AnimationsBuilder();
    public static final String SPEAR_1_1 = BUILDER.add("spear_1_1", AnimationsBuilder.definition(0.68)
            .marker("attack", 0.56).marker("step", 0.44)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.4)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.6));
    public static final String SPEAR_1_2 = BUILDER.add("spear_1_2", AnimationsBuilder.definition(0.64)
            .marker("attack", 0.48).marker("step", 0.4)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.4)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.56));
    public static final String SPEAR_1_3 = BUILDER.add("spear_1_3", AnimationsBuilder.definition(0.72)
            .marker("attack", 0.6).marker("leap_small", 0.44)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.4)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.64));
    public static final String SPEAR_2_1 = BUILDER.add("spear_2_1", AnimationsBuilder.definition(0.64)
            .marker("stab", 0.52).marker("step_small", 0.36));
    public static final String SPEAR_2_2 = BUILDER.add("spear_2_2", AnimationsBuilder.definition(0.64)
            .marker("stab", 0.52).marker("step_small", 0.36));
    public static final String SPEAR_COMBO = BUILDER.add("spear_stab_combo", AnimationsBuilder.definition(2.68)
            .marker("stab", 0.56, 0.88, 1.16)
            .marker("attack_final_start", 1.8).marker("attack_final_end", 2.4)
            .marker("step", 1.72));
    public static final String LEAP = BUILDER.add("leap", AnimationsBuilder.definition(0.96)
            .marker("leap", 0.32));
    public static final String LEAP_FORWARD = BUILDER.add("leap_forward", AnimationsBuilder.definition(0.96)
            .marker("leap", 0.32));
    private static final String GAE_BOLG = BUILDER.add("gae_bolg", AnimationsBuilder.definition(4.16)
            .marker("throw", 3.16).marker("jump", 0.36)
            .marker("float_start", 0.52)
            .marker("swirl", 0.8).marker("float_end", 3.4));
    private static final String GAE_BOLG_HEART = BUILDER.add("gae_bolg_heart", AnimationsBuilder.definition(3.76)
            .marker("charge_start", 0.44).marker("charge_end", 2.04)
            .marker("teleport", 2.16)
            .marker("attack_start", 2.28).marker("attack_end", 2.96));

    public static final String DEATH = BUILDER.add("death", AnimationsBuilder.definition(7.12)
            .marker("no_revive", 5.6).infinite());
    public static final String DEATH_CONTINUE = BUILDER.add("death_continue", AnimationsBuilder.definition(3.64).withTransitionTime(0, 7));
    public static final String SUMMON = BUILDER.add("summon", AnimationsBuilder.definition(2.));

    public static final String IDLE_BREAK_1 = BUILDER.add("idle_break_1", AnimationsBuilder.definition(2.24)
            .withTransitionTime(0, 5));
    public static final String IDLE_BREAK_2 = BUILDER.add("idle_break_2", AnimationsBuilder.definition(3.52)
            .withTransitionTime(0, 5));
    public static final AnimationDefinitionContainer ANIMS = BUILDER.build();

    public static final String REVIVE = FateEntities.CU_CHULAINN_LANCER.getID() + ".revive";

    public static final TypedResource<Vec3> LOOK_DIRECTION = new TypedResource<>(Fate.modRes("charge_direction"));

    private final CooldownHolder gaeBolgThrowTick, battleContinueDuration, leapCooldown;

    private final AnimationHandler<Cuchulainn> animationHandler = new AnimationHandler<>(this, ANIMS).withChangeListener(anim -> {
        if (!this.level().isClientSide()) {
            if (anim == null) {
                this.getDataContainer().set(LOOK_DIRECTION, null);
                this.hitEntity = null;
            }
            this.stabbedEntity = null;
        }
        if (this.getAnimationHandler().isCurrent(DEATH)) {
            this.deathTime = -1;
        }
        return false;
    });
    private final ConditionStateTracker conditionStateTracker = new ConditionStateTracker()
            .registerState(GAE_BOLG_CHARGING, () -> this.getAnimationHandler().isCurrent(GAE_BOLG)
                    && this.getAnimationHandler().getAnimation().isPast("swirl")
                    && !this.getAnimationHandler().getAnimation().isPast("float_end"), 5)
            .registerState(GAE_BOLG_CHARGING_HEART, () -> this.getAnimationHandler().isCurrent(GAE_BOLG_HEART)
                    && this.getAnimationHandler().getAnimation().isPast("charge_start")
                    && !this.getAnimationHandler().getAnimation().isPast("charge_end"), 2);
    protected List<LivingEntity> hitEntity;
    protected LivingEntity stabbedEntity;

    public Cuchulainn(EntityType<? extends BaseServant> entityType, Level level) {
        super(entityType, level);
        this.gaeBolgThrowTick = this.createCooldown("gae_bolg_tick", ConstantValue.exactly(100)).persist();
        this.battleContinueDuration = this.createCooldown("battle_continue_duration", this.props().getConfig(ServantExtraData.BATTLE_CONTINUE_DURATION)).persist();
        this.leapCooldown = this.createCooldown("leapCooldown", UniformGenerator.between(150, 300));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BATTLE_CONTINUATION, false);
    }

    @Override
    protected void definedAdditionalSyncedData(SyncedDataContainer.Builder<BaseServant> builder) {
        super.definedAdditionalSyncedData(builder);
        builder.define(LOOK_DIRECTION, TenshilibSyncableEntityDatas.VEC_3.get(), null);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(FateItems.GAEBOLG.get()));
    }

    @Override
    public ItemStack getRenderHandStack(InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> {
                ItemStack stack = this.getMainHandItem();
                if (stack.is(FateItems.GAEBOLG.get())) {
                    yield stack;
                }
                yield ServantModelLike.getStack(FateItems.GAEBOLG.get());
            }
            case OFF_HAND -> this.getOffhandItem();
        };
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCombatAI() {
        return AttackBehaviourBuilder.<BaseServant>create()
                .start(BehaviourUtils.of(AnimationPlayHolder.<BaseServant>builder(SPEAR_1_1)
                        .start(SPEAR_1_2, 2, 0.28f, 1)
                        .start(SPEAR_1_2, 1, 0.4f, 3, owner -> owner.healthBelow(0.5f))
                        .chain(SPEAR_1_3, 1, 0.4f)
                        .build())).play(BehaviourUtils.cooldownedPlay(true, 17, 25))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(9)
                .start(BehaviourUtils.of(AnimationPlayHolder.<BaseServant>builder(SPEAR_2_1)
                        .start(SPEAR_2_2, 2, 0.32f, 1)
                        .build())).play(BehaviourUtils.cooldownedPlay(true, 17, 25))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(9)
                .start(BehaviourUtils.of(AnimationPlayHolder.<BaseServant>builder(SPEAR_2_2)
                        .start(SPEAR_2_1, 2, 0.32f, 1)
                        .build())).play(BehaviourUtils.cooldownedPlay(true, 17, 25))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(9)
                .start(SPEAR_COMBO).play(BehaviourUtils.cooldownedPlay(true, 17, 25))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(4)
                .start(SPEAR_COMBO).play(BehaviourUtils.cooldownedPlay(true, 17, 25))
                .condition(owner -> owner.healthBelow(0.5f))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(8)
                .start(GAE_BOLG).play(BehaviourUtils.cooldownedPlay(false, 20, 30))
                .condition(BaseServant::canUseNobelPhantasm)
                .prepare(new SetWalkTargetWithinDist<BaseServant>()
                        .min(8).max(14).speedMod(ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.moveAttack())
                .end(35)
                .start(GAE_BOLG_HEART).play(BehaviourUtils.cooldownedPlay(false, 20, 30))
                .condition(owner -> owner.healthBelow(0.6f) && owner.hasMana(this.props().getConfig(ServantExtraData.GAE_BOL_HEART_PIERCE_MANA)) && this.getTarget() != null && !this.getTarget().hasEffect(FateMobEffects.GAE_BOLG.asHolder()))
                .prepare(new SetWalkTargetWithinDist<BaseServant>()
                        .min(4).max(8).speedMod(ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.moveAttack())
                .end(20)
                .build();
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCooldownAI() {
        return SelectableBehaviourBuilder.<BaseServant>builder()
                .add(12, new SetWalkTargetToAttackTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED), BehaviourUtils.moveTo())
                .add(4, new SetWalkTargetAwayFromTarget<BaseServant>().speedMod((m, e) -> ATTACK_MOVE_SPEED).radius(7), BehaviourUtils.moveTo())
                .add(6, BehaviourUtils.<BaseServant>ifCloserThan(5).and(entity -> this.leapCooldown.offCooldown()), new OneshotAnimationPlay<BaseServant>(LEAP)
                        .whenStarting(e -> BrainUtils.clearMemory(e, MemoryModuleType.ATTACK_COOLING_DOWN)))
                .add(6, BehaviourUtils.<BaseServant>ifFurtherThan(9).and(entity -> this.leapCooldown.offCooldown()), new OneshotAnimationPlay<BaseServant>(LEAP_FORWARD)
                        .whenStarting(e -> BrainUtils.clearMemory(e, MemoryModuleType.ATTACK_COOLING_DOWN))).build();
    }

    @Override
    protected String[] idleAnimations() {
        return new String[]{IDLE_BREAK_1, IDLE_BREAK_2};
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.gaeBolgThrowTick.cooldown() == 1 && this.getMainHandItem().getItem() != FateItems.GAEBOLG.get())
                this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FateItems.GAEBOLG.get()));
            if (this.healthBelow(0.25f)) {
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1, 2, false, false));
            }
            if (this.entityData.get(BATTLE_CONTINUATION) && this.battleContinueDuration.offCooldown()) {
                this.kill();
            }
        } else {
            AnimationState anim = this.getAnimationHandler().getAnimation();
            if (anim != null) {
                if (anim.isAt(EntityWeaponTrailProvider.TRAIL_START)) {
                    this.level().addParticle(new TrailParticleData(FateParticles.TRAIL.get(),
                                    TrailInfo.builder(EntityWeaponTrailProvider.EntityTrailData.create(this, anim.getID(), false))
                                            .setColor(102 / 255f, 3 / 255f, 3 / 255f, 0.8f)
                                            .setColor2(102 / 255f, 3 / 255f, 3 / 255f, 0.1f)
                                            .setType(TrailInfo.Visual.TEXTURE, 1)
                                            .build()),
                            this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                }
                if ((anim.is(SPEAR_2_1) || anim.is(SPEAR_2_2) || anim.is(SPEAR_COMBO)) && (anim.isAt("attack") || anim.isAt("attack_final"))) {
                    Vec3 offset = new Vec3(0, this.getBbHeight() * 0.5, this.getBbWidth() + (anim.isAt("attack_final") ? 2.5 : 1.9) * this.getScale())
                            .yRot(-this.getViewYRot(1) * Mth.DEG_TO_RAD);
                    for (int i = 0; i < 6; i++) {
                        AdvancedParticleContainer.make(ParticleTypes.CRIT)
                                .addData(new ParticleMetaData(10, false, 0))
                                .add(this.level(),
                                        this.getX() + offset.x() + this.getRandom().nextGaussian() * 0.1,
                                        this.getY() + offset.y() + this.getRandom().nextGaussian() * 0.1,
                                        this.getZ() + offset.z() + this.getRandom().nextGaussian() * 0.1);
                    }
                }
            }
        }
        this.conditionStateTracker.tick();
    }

    @Override
    protected Vec3 directionToLookAt() {
        if (this.getAnimationHandler().isCurrent(SPEAR_COMBO)) {
            return this.getDataContainer().get(LOOK_DIRECTION);
        }
        return super.directionToLookAt();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("BattleContinuationUsed", this.entityData.get(BATTLE_CONTINUATION));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(BATTLE_CONTINUATION, tag.getBoolean("BattleContinuationUsed"));
    }

    @Override
    public Map<String, Optional<BooleanSupplier>> specialCommands() {
        return Map.of(REVIVE, Optional.of(this::canBeStillAlive));
    }

    @Override
    public void doSpecialCommand(ServerPlayer sender, String id) {
        if (id.equals(REVIVE) && this.canBeStillAlive()) {
            FateAttachments.PLAYER_DATA.get().get(this.getOwner())
                    .useCommandSeal();
            this.setHealth(this.getMaxHealth() * 0.1f);
            this.entityData.set(BATTLE_CONTINUATION, false);
            this.getAnimationHandler().setAnimation(null);
        }
    }

    @Override
    public void handleAttack(AnimationState anim) {
        if (anim.is(GAE_BOLG)) {
            if (anim.isAt("jump")) {
                this.setTargetPositionFromAttackTarget();
                Vec3 dir = this.getTarget() != null ? this.getTarget().position().subtract(this.position()) : this.position().add(this.getViewVector(1));
                dir = new Vec3(dir.x(), 0, dir.z()).normalize().scale(-1.6).add(0, 2, 0);
                this.setDeltaMovement(dir);
            }
            if (anim.isPast("float_start") && !anim.isPast("float_end")) {
                Vec3 delta = this.getDeltaMovement().scale(0.6);
                this.setDeltaMovement(new Vec3(delta.x(), Math.max(0, delta.y()), delta.z()));
            }
            if (anim.isAt("float_end")) {
                Vec3 delta = this.getDeltaMovement();
                this.setDeltaMovement(new Vec3(delta.x(), -2, delta.z()));
            }
            if (anim.isAt("throw")) {
                this.gaeBolg(this.getTargetPosition().asVec(this.position()));
            }
        } else if (anim.is(GAE_BOLG_HEART)) {
            if (anim.isAt("teleport")) {
                LivingEntity target = this.getTarget();
                if (target == null || !this.useMana(this.props().getConfig(ServantExtraData.GAE_BOL_HEART_PIERCE_MANA))) {
                    this.getAnimationHandler().setAnimation(null);
                    return;
                }
                Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position());
                if (dir.lengthSqr() > 400) {
                    dir = dir.normalize().scale(32);
                } else {
                    Vec3 off = new Vec3(dir.x(), 0, dir.z()).normalize().scale(-0.5);
                    dir = dir.add(off);
                }
                Vec3 targetPos = this.position().add(dir);
                TeleportUtils.teleportTo(this, targetPos.x(), targetPos.y(), targetPos.z(), null, null);
            }
            if (anim.isAt("attack_start")) {
                LivingEntity target = this.getTarget();
                if (target != null && target.getBoundingBox().inflate(3).intersects(this.getBoundingBox())) {
                    this.doHurtTarget(target);
                    this.stabbedEntity = target;
                    Vec3 offset = new Vec3(0, 24 / 16d, 38 / 16d)
                            .xRot(25 * Mth.DEG_TO_RAD)
                            .yRot(-this.getViewYRot(1) * Mth.DEG_TO_RAD);
                    AdvancedParticleContainer.make(new StaticFacingParticleData(FateParticles.RING.get(), this.getViewYRot(1), -25))
                            .addData(new ColorData(120 / 255f, 5 / 255f, 5 / 255f))
                            .addData(new ScaleData(0.1f, 1, 4))
                            .addData(new ParticleMetaData(12, false, 0))
                            .add(this.level(), this.getX() + offset.x() * 0.7, this.getY() + offset.y() * 0.7, this.getZ() + offset.z() * 0.7);
                }
            }
            if (anim.isPast("attack_start") && !anim.isPast("attack_end")) {
                if (this.stabbedEntity != null) {
                    Vec3 offset = new Vec3(0, 22 / 16d - this.stabbedEntity.getBbHeight() * 0.5, 30 / 16d)
                            .yRot(-this.getViewYRot(1) * Mth.DEG_TO_RAD);
                    CombatUtils.fixatePositionAt(this.stabbedEntity, this.position().add(offset));
                }
            }
        } else if (anim.is(SPEAR_COMBO)) {
            if (anim.isAt("stab")) {
                this.playSound(FateSounds.SWOOSH_LIGHT.get(), 2, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.1F);
                this.mobAttack(anim, this.getTarget(), this::doHurtTarget);
            }
            if (anim.isAt("step")) {
                Vec3 dir = this.getTarget() != null ? this.getTarget().position().subtract(this.position()) : this.getViewVector(1);
                dir = new Vec3(dir.x(), 0, dir.z());
                this.setDeltaMovement(dir.normalize().scale(2).add(0, 0.15, 0));
                this.playSound(FateSounds.SWOOSH_LIGHT.get(), 2, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                this.getDataContainer().set(LOOK_DIRECTION, dir);
            }
            if (anim.isPast("attack_final_start") && !anim.isPast("attack_final_end")) {
                if (this.hitEntity == null)
                    this.hitEntity = new ArrayList<>();
                this.mobAttack(anim, this.getTarget(), e -> {
                    if (!this.hitEntity.contains(e)) {
                        this.hitEntity.add(e);
                        this.doHurtTarget(e);
                    }
                });
            }
        } else if (anim.is(LEAP) || anim.is(LEAP_FORWARD)) {
            if (anim.isAt("leap")) {
                Vec3 dir = this.getTarget() != null ? this.getTarget().position().subtract(this.position()) : this.getViewVector(1);
                dir = new Vec3(dir.x(), 0, dir.z()).normalize().scale(anim.is(LEAP_FORWARD) ? 2.4 : -2.4);
                this.setDeltaMovement(dir.x(), 0.3, dir.z());
                this.leapCooldown.use();
            }
        } else {
            if (anim.isAt("leap_small")) {
                Vec3 dir = this.getViewVector(1).scale(0.3);
                this.setDeltaMovement(dir.x(), 0.1, dir.z());
            }
            if (anim.isAt("step_small")) {
                Vec3 dir = Utils.fromRelativeVector(this, new Vec3(0, 0, 1)).scale(0.35);
                this.setDeltaMovement(this.getDeltaMovement().add(dir));
            }
            if (anim.isAt("step")) {
                Vec3 dir = Utils.fromRelativeVector(this, new Vec3(0, 0, 1)).scale(0.5);
                this.setDeltaMovement(this.getDeltaMovement().add(dir));
            }
            if (anim.isAt("attack")) {
                this.playSound(FateSounds.SWOOSH_1.get(), 2, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.1F);
            }
            if (anim.isAt("stab")) {
                this.playSound(FateSounds.SWOOSH_LIGHT.get(), 2, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                this.mobAttack(anim, this.getTarget(), this::doHurtTarget);
            }
            super.handleAttack(anim);
        }
    }

    @Override
    protected DamageSource damageSourceAttack(Entity target) {
        if (this.getAnimationHandler().isCurrent(GAE_BOLG_HEART)) {
            FateDamageTypes.direct(FateDamageTypes.GAE_BOLG_PIERCE, this);
        }
        return super.damageSourceAttack(target);
    }

    @Override
    public float damageModifier(Entity target) {
        AnimationState anim = this.getAnimationHandler().getAnimation();
        if (anim != null) {
            if (anim.isPast("attack_final_start"))
                return 1.5f;
            if (anim.is(GAE_BOLG_HEART)) {
                return 1.75f;
            }
        }
        return super.damageModifier(target);
    }

    @Override
    public void onEntityHit(Entity target, float damage) {
        AnimationState anim = this.getAnimationHandler().getAnimation();
        if (anim != null) {
            if (anim.isAt("attack_final")) {
                this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1, 1);
                if (this.level() instanceof ServerLevel serverLevel)
                    serverLevel.getChunkSource().broadcastAndSend(this, new ClientboundAnimatePacket(target, ClientboundAnimatePacket.CRITICAL_HIT));
            }
            if (anim.is(GAE_BOLG_HEART) && target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(FateMobEffects.GAE_BOLG.asHolder(), 6000));
                this.playSound(FateSounds.GAE_BOLG_PIERCE.get(), 2, 1);
            }
        }
        super.onEntityHit(target, damage);
    }

    @Override
    public AABB attackBB(AnimationState anim) {
        double height = this.getBbHeight();
        double width = this.getBbWidth();
        double length = 1 * this.getScale();
        if (anim.is(SPEAR_1_1)) {
            width += 3.5 * this.getScale();
            length += 2.1 * this.getScale();
            return new AABB(-width * 0.65, -0.03, 0, width * 0.35, height + 0.03, length);
        }
        if (anim.is(SPEAR_1_2)) {
            width += 3.5 * this.getScale();
            length += 2.1 * this.getScale();
            return new AABB(-width * 0.4, -0.03, 0, width * 0.6, height + 0.03, length);
        }
        if (anim.is(SPEAR_1_3)) {
            width += 0.3 * this.getScale();
            length += 2.2 * this.getScale();
            height += 1.8 * this.getScale();
            return new AABB(-width * 0.3, -0.03, 0, width * 0.7, height + 0.03, length);
        }
        if (anim.is(SPEAR_2_1, SPEAR_2_2)) {
            width += 0.3 * this.getScale();
            length += 2.3 * this.getScale();
            height += 0.3 * this.getScale();
        }
        if (anim.is(SPEAR_COMBO)) {
            width += 0.3 * this.getScale();
            length += 2.3 * this.getScale();
        }
        return new AABB(-width * 0.5, -0.03, 0, width * 0.5, height + 0.03, length);
    }

    @Override
    public AnimationHandler<Cuchulainn> getAnimationHandler() {
        return this.animationHandler;
    }

    protected boolean canBeStillAlive() {
        Player owner = this.getOwner();
        if (owner == null)
            return false;
        if (!owner.hasInfiniteMaterials() && FateAttachments.PLAYER_DATA.get().get(owner).getCommandSeals() <= 0)
            return false;
        AnimationState anim = this.getAnimationHandler().getAnimation();
        return this.entityData.get(BATTLE_CONTINUATION)
                && anim != null && anim.is(DEATH)
                && !anim.isPast("no_revive");
    }

    @Override
    public boolean canStillInteract(Player player) {
        return player == this.getOwner() && this.canBeStillAlive();
    }

    @Override
    public boolean isValidParticipant() {
        return super.isValidParticipant() || this.getAnimationHandler().isCurrent(DEATH_CONTINUE) || (this.canBeStillAlive());
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isAlive() {
        return super.isAlive() && (this.getAnimationHandler() == null || !this.getAnimationHandler().isCurrent(DEATH_CONTINUE));
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.getAnimationHandler().isCurrent(DEATH_CONTINUE);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.getAnimationHandler().isCurrent(DEATH_CONTINUE)) {
            return true;
        }
        if (this.stabbedEntity != null && source.getEntity() == this.stabbedEntity) {
            return true;
        }
        if (this.getAnimationHandler().isCurrent(GAE_BOLG) && this.isNoblePhantasmImmune(source)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {
        super.actuallyHurt(damageSource, damageAmount);
        if (this.battleContinueDuration.active()) {
            this.setHealth(0.0001f);
        } else if (this.getHealth() <= 0 && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !this.entityData.get(BATTLE_CONTINUATION)) {
            this.getAnimationHandler().setAnimation(DEATH_CONTINUE);
            this.setHealth(0.0001f);
            this.entityData.set(BATTLE_CONTINUATION, true);
            this.battleContinueDuration.use();
        }
    }

    @Override
    public void heal(float healAmount) {
        if (this.battleContinueDuration.active()) {
            return;
        }
        super.heal(healAmount);
    }

    @Override
    protected boolean ignoreExternalMobInfluence() {
        return this.getAnimationHandler().isCurrent(SPEAR_COMBO, GAE_BOLG_HEART, DEATH_CONTINUE) && this.getAnimationHandler().getAnimation().isPast("attack_final_start");
    }

    @Override
    public boolean nobelPhantasmCheck() {
        return this.healthBelow(0.6f) && super.nobelPhantasmCheck();
    }

    public void gaeBolg(Vec3 pos) {
        if (!this.attemptUseNobelPhantasm())
            return;
        GaeBolg gaeBolg = new GaeBolg(this.level(), this);
        if (this.getTarget() != null)
            gaeBolg.setTarget(this.getTarget());
        gaeBolg.shootAtPosition(pos.x(), pos.y(), pos.z(), 2, 0);
        this.level().addFreshEntity(gaeBolg);
        S2CScreenShake.sendAround(this, 20, 4, 1);
        this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        this.gaeBolgThrowTick.use();
        this.revealServant();
    }

    public void retrieveGaeBolg() {
        this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FateItems.GAEBOLG.get()));
        this.gaeBolgThrowTick.reset();
    }

    @Override
    public String getDeathAnimation() {
        return DEATH;
    }

    @Override
    protected String getSummonAnimation() {
        return SUMMON;
    }

    @Override
    public WeaponTrail weaponTrailEdge(boolean left) {
        return new WeaponTrail(new Vector3f(0, 0, -1.4f), new Vector3f(0, 0, -2.4f));
    }

    @Override
    public Object2FloatMap<ResourceLocation> layerConditions(float partialTick) {
        float prog = this.conditionStateTracker.getProgress(GAE_BOLG_CHARGING, partialTick);
        if (prog != 0)
            return Object2FloatMaps.singleton(GAE_BOLG_CHARGING, prog);
        prog = this.conditionStateTracker.getProgress(GAE_BOLG_CHARGING_HEART, partialTick);
        if (prog != 0)
            return Object2FloatMaps.singleton(GAE_BOLG_CHARGING_HEART, prog);
        return null;
    }
}
