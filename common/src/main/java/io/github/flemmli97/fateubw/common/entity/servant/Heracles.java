package io.github.flemmli97.fateubw.common.entity.servant;

import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.api.datapack.ServantExtraData;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.BehaviourUtils;
import io.github.flemmli97.fateubw.common.entity.utils.ServantModelLike;
import io.github.flemmli97.fateubw.common.network.S2CAttackDebug;
import io.github.flemmli97.fateubw.common.network.S2CScreenShake;
import io.github.flemmli97.fateubw.common.particles.StaticFacingParticleData;
import io.github.flemmli97.fateubw.common.particles.trail.TrailInfo;
import io.github.flemmli97.fateubw.common.particles.trail.TrailParticleData;
import io.github.flemmli97.fateubw.common.particles.trail.provider.entity.EntityWeaponTrailProvider;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import io.github.flemmli97.fateubw.common.registry.FateMobEffects;
import io.github.flemmli97.fateubw.common.registry.FateParticles;
import io.github.flemmli97.fateubw.common.registry.FateSounds;
import io.github.flemmli97.fateubw.common.utils.Utils;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.AttackBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.SelectableBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetAwayFromTarget;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.data.AnimationPlayHolder;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationDefinitionContainer;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationHandler;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationState;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationsBuilder;
import io.github.flemmli97.tenshilib.common.particle.AdvancedParticleContainer;
import io.github.flemmli97.tenshilib.common.particle.data.ColorData;
import io.github.flemmli97.tenshilib.common.particle.data.ParticleMetaData;
import io.github.flemmli97.tenshilib.common.particle.data.ScaleData;
import io.github.flemmli97.tenshilib.common.utils.math.OrientedBoundingBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tslat.smartbrainlib.api.core.behaviour.ExtendedBehaviour;
import net.tslat.smartbrainlib.api.core.behaviour.custom.path.SetWalkTargetToAttackTarget;
import net.tslat.smartbrainlib.util.BrainUtils;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

public class Heracles extends BaseServant {

    protected static final EntityDataAccessor<Integer> DEATH_COUNT = SynchedEntityData.defineId(Heracles.class, EntityDataSerializers.INT);

    private static final ResourceLocation DEATH_MOD = Fate.modRes("heracles_death_modifier");

    public static final AnimationsBuilder BUILDER = new AnimationsBuilder();
    private static final String ONE_HAND_HEAVY_1 = BUILDER.add("one_hand_heavy_1", AnimationsBuilder.definition(0.84)
            .marker("attack", 0.72).marker("step", 0.48)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.56)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.76));
    private static final String ONE_HAND_HEAVY_2 = BUILDER.add("one_hand_heavy_2", AnimationsBuilder.definition(0.84)
            .marker("attack", 0.68).marker("step", 0.48)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.56)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.76));
    private static final String ONE_HAND_HEAVY_3 = BUILDER.add("one_hand_heavy_3", AnimationsBuilder.definition(0.84)
            .marker("attack", 0.68).marker("step", 0.48)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.56)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.76));
    private static final String TWO_HAND_HEAVY_1 = BUILDER.add("two_hand_heavy_1", AnimationsBuilder.definition(0.84)
            .marker("attack", 0.72)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.56)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.76));
    private static final String TWO_HAND_HEAVY_2 = BUILDER.add("two_hand_heavy_2", AnimationsBuilder.definition(0.84)
            .marker("attack", 0.68)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.56)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.76));
    private static final String UPPER_CUT = BUILDER.add("upper_cut", AnimationsBuilder.definition(1.04)
            .marker("attack", 0.64)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.48)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.72));
    private static final String JUMP = BUILDER.add("jump", AnimationsBuilder.definition(0.8)
            .marker("jump", 0.12).marker("attempt", 0.24).infinite());
    private static final String JUMP_HIT = BUILDER.add("jump_hit", AnimationsBuilder.definition(0.6)
            .marker("attack", 0.2).infinite());
    private static final String LAND = BUILDER.add("land", AnimationsBuilder.definition(0.44));
    private static final String LEAP = BUILDER.add("leap", AnimationsBuilder.definition(1.6)
            .marker("leap", 0.64));
    private static final String LEAP_SLASH = BUILDER.add("leap_slash", AnimationsBuilder.definition(0.64)
            .marker("attack", 0.16)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.05)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.28));
    private static final String DEATH = BUILDER.add("death", AnimationsBuilder.definition(0.68).infinite());
    private static final String FAKE_DEATH = BUILDER.add("fake_death", AnimationsBuilder.definition(5.92)
            .marker("roar", 5.).marker("revive", 5.5));
    private static final String SUMMON = BUILDER.add("summon", AnimationsBuilder.definition(2)
            .marker("roar", 0.84));
    public static final AnimationDefinitionContainer ANIMS = BUILDER.build();

    private final AnimationHandler<Heracles> animationHandler = new AnimationHandler<>(this, ANIMS).withChangeListener(anim -> {
        if (anim == null && this.getAnimationHandler().isCurrent(UPPER_CUT)) {
            if (this.upperCutTarget != null) {
                this.upperCutTarget = null;
                this.getAnimationHandler().setAnimation(JUMP);
                return true;
            }
        } else if (anim != null) {
            if (anim.is(UPPER_CUT)) {
                this.upperCutTarget = null;
            }
            if (anim.is(LEAP)) {
                this.hitEntity = null;
            }
        }
        return false;
    });

    private boolean voidDeath;

    private LivingEntity upperCutTarget;
    private List<LivingEntity> hits;
    private int lastHitTick;

    private final Vector4f summonColor = new Vector4f(50 / 255f, 44 / 255f, 38 / 255f, 0.8f);
    private int jumpCooldown;
    protected List<LivingEntity> hitEntity;

    public Heracles(EntityType<? extends BaseServant> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DEATH_COUNT, 0);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(FateItems.HERACLES_AXE.get()));
    }

    @Override
    public ItemStack getRenderHandStack(InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> {
                ItemStack stack = this.getMainHandItem();
                if (stack.is(FateItems.HERACLES_AXE.get())) {
                    yield stack;
                }
                yield ServantModelLike.getStack(FateItems.HERACLES_AXE.get());
            }
            case OFF_HAND -> this.getOffhandItem();
        };
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCombatAI() {
        return AttackBehaviourBuilder.<BaseServant>create()
                .start(BehaviourUtils.of(AnimationPlayHolder.<BaseServant>builder(ONE_HAND_HEAVY_1)
                        .start(ONE_HAND_HEAVY_2, 2, 0.48f, 1)
                        .start(ONE_HAND_HEAVY_3, 2, 0.48f, 1)
                        .chainChance(0.5f).build())).play(BehaviourUtils.cooldownedPlay(true, 20, 35))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((e, t) -> 1.1f)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(12)
                .start(BehaviourUtils.of(AnimationPlayHolder.<BaseServant>builder(ONE_HAND_HEAVY_2)
                        .start(ONE_HAND_HEAVY_1, 2, 0.48f, 1)
                        .start(TWO_HAND_HEAVY_1, 2, 0.48f, 1)
                        .start(TWO_HAND_HEAVY_2, 2, 0.48f, 1)
                        .chain(ONE_HAND_HEAVY_3, 2, 0.48f)
                        .chainChance(0.5f).build())).play(BehaviourUtils.cooldownedPlay(true, 20, 35))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((e, t) -> 1.1f)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(12)
                .start(BehaviourUtils.of(AnimationPlayHolder.<BaseServant>builder(TWO_HAND_HEAVY_1)
                        .start(TWO_HAND_HEAVY_2, 2, 0.48f, 1)
                        .start(TWO_HAND_HEAVY_2, 2, 0.48f, 1)
                        .chain(ONE_HAND_HEAVY_2, 2, 0.48f)
                        .chainChance(0.5f).build())).play(BehaviourUtils.cooldownedPlay(true, 20, 35))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().speedMod((e, t) -> 1.1f)).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(12)
                .start(JUMP).play(BehaviourUtils.cooldownedPlay(false, 40, 60))
                .condition(entity -> {
                    LivingEntity target = BrainUtils.getTargetOfEntity(entity);
                    if (this.jumpCooldown <= 0 && target != null && target.getY() - entity.getY() > 4) {
                        Vec3 pos = entity.position();
                        Vec3 targetPos = target.position();
                        Vec3 dir = targetPos.subtract(pos);
                        HitResult hit = ProjectileUtil.getEntityHitResult(entity.level(), entity, pos, targetPos, entity.getBoundingBox().expandTowards(dir),
                                e -> e == target);
                        if (hit != null) {
                            this.jumpCooldown = 80 + entity.getRandom().nextInt(40);
                            return true;
                        }
                    }
                    return false;
                })
                .end(11)
                .start(UPPER_CUT).play(BehaviourUtils.cooldownedPlay(true, 20, 35))
                .prepare(new SetWalkTargetToAttackTarget<>()).prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(6)
                .start(LEAP).play(BehaviourUtils.cooldownedPlay(false, 20, 35))
                .condition(BehaviourUtils.ifFurtherThan(6, 2))
                .prepare(new SetWalkTargetToAttackTarget<BaseServant>().closeEnoughDist(BehaviourUtils.closeEnough(16)))
                .prepareOptional(BehaviourUtils.moveAttack())
                .end(13)
                .build();
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCooldownAI() {
        return SelectableBehaviourBuilder.<BaseServant>builder()
                .add(12, new SetWalkTargetToAttackTarget<>(), BehaviourUtils.moveTo())
                .add(4, new SetWalkTargetAwayFromTarget<>(), BehaviourUtils.moveTo()).build();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        AnimationState anim = this.getAnimationHandler().getAnimation();
        if (!this.level().isClientSide) {
            if (anim != null) {
                if (anim.isAt("roar")) {
                    this.playSound(FateSounds.HERACLES_ROAR.get(), 1, 1);
                    S2CScreenShake.sendAround(this, 24, 16, 2);
                }
                if (anim.is(FAKE_DEATH) && anim.isAt("revive")) {
                    int maxDeaths = this.props().getConfig(ServantExtraData.LIVES);
                    double mod = ((double) this.getDeaths() / maxDeaths) * 0.7;
                    this.applyDeathMod(mod);
                    this.setHealth(this.getMaxHealth());
                    this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 2, false, false));
                    this.revealServant();
                }
            }
        } else {
            if (anim != null) {
                if (anim.isAt(EntityWeaponTrailProvider.TRAIL_START)) {
                    this.level().addParticle(new TrailParticleData(FateParticles.TRAIL.get(),
                                    TrailInfo.builder(EntityWeaponTrailProvider.EntityTrailData.create(this, anim.getID(), false))
                                            .setColor(60 / 255f, 62 / 255f, 49 / 255f, 1)
                                            .setColor2(60 / 255f, 62 / 255f, 49 / 255f, 0.1f)
                                            .setType(TrailInfo.Visual.TEXTURE, 0)
                                            .build()),
                            this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Deaths", this.getDeaths());
        tag.putBoolean("DeathType", this.voidDeath);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDeathNumber(tag.getInt("Deaths"));
        this.voidDeath = tag.getBoolean("DeathType");
    }

    public void setDeathNumber(int death) {
        this.entityData.set(DEATH_COUNT, Mth.clamp(death, 0, this.props().getConfig(ServantExtraData.LIVES)));
    }

    public int getDeaths() {
        return this.entityData.get(DEATH_COUNT);
    }

    @Override
    public boolean isAlive() {
        return super.isAlive() && (this.getAnimationHandler() == null || !this.getAnimationHandler().isCurrent(FAKE_DEATH));
    }

    @Override
    protected boolean isImmobile() {
        return this.isDeadOrDying() || this.getAnimationHandler().isCurrent(FAKE_DEATH);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float damage) {
        if (!damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (damage -= 4) < 0)
            return false;
        return !this.getAnimationHandler().isCurrent(FAKE_DEATH) && super.hurt(damageSource, damage);
    }

    @Override
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {
        super.actuallyHurt(damageSource, damageAmount);
        if (this.getHealth() <= 0 && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            int maxDeaths = this.props().getConfig(ServantExtraData.LIVES);
            if (this.getDeaths() < maxDeaths) {
                this.getAnimationHandler().setAnimation(FAKE_DEATH);
                this.setHealth(0.0001f);
                this.setDeathNumber(this.getDeaths() + 1);
            }
        }
    }

    private void applyDeathMod(double mod) {
        AttributeInstance att = this.getAttribute(Attributes.MAX_HEALTH);
        att.removeModifier(DEATH_MOD);
        AttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
        dmg.removeModifier(DEATH_MOD);
        if (mod != 0) {
            att.addPermanentModifier(new AttributeModifier(DEATH_MOD, -mod, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            dmg.addPermanentModifier(new AttributeModifier(DEATH_MOD, mod * 0.35, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public void handleAttack(AnimationState anim) {
        if (anim.is(UPPER_CUT)) {
            if (anim.isAt("attack")) {
                Vec3 dir = Vec3.directionFromRotation(0, this.getViewYRot(1)).scale(2);
                this.setTargetPosition(null);
                this.mobAttack(anim, this.getTarget(), e -> {
                    if (this.doHurtTarget(e)) {
                        e.setDeltaMovement(dir.x(), 2, dir.z());
                        e.hurtMarked = true;
                        if (e instanceof ServerPlayer player)
                            player.connection.send(new ClientboundSetEntityMotionPacket(player));
                        if (this.upperCutTarget == null || e == this.getTarget())
                            this.upperCutTarget = e;
                    }
                });
            }
        } else if (anim.is(JUMP)) {
            if (anim.isAt("jump")) {
                LivingEntity target = this.upperCutTarget != null ? this.upperCutTarget : this.getTarget();
                if (target != null) {
                    Vec3 diff = target.position().add(target.getDeltaMovement().scale(20))
                            .subtract(this.position());
                    Vec3 dir = diff.add(0, diff.y() > 0 ? -diff.y() * 0.5 : 0, 0).normalize().scale(3.5);
                    this.setDeltaMovement(dir.x(), Mth.clamp(dir.y(), 1.5, 2.5), dir.z());
                } else {
                    Vec3 dir = Vec3.directionFromRotation(0, this.getViewYRot(1)).scale(2);
                    this.setDeltaMovement(dir.x(), 2, dir.z());
                }
            }
            if (anim.isPast("attempt") && !anim.done(0)) {
                OrientedBoundingBox obb = this.calculateAttackAABB(anim, null, 0);
                S2CAttackDebug.sendDebugPacket(obb, S2CAttackDebug.EnumAABBType.ATTEMPT, this);
                List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, obb.getEncompassingBox(),
                        entity -> this.targetPred.test(entity) && obb.intersects(entity.getBoundingBox()));
                if (!hits.isEmpty()) {
                    S2CAttackDebug.sendDebugPacket(obb, S2CAttackDebug.EnumAABBType.ATTACK, this);
                    this.getAnimationHandler().setAnimation(JUMP_HIT);
                    this.setDeltaMovement(Vec3.ZERO);
                    this.hits = hits;
                    return;
                }
            }
            if (anim.done(0)) {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
                this.handleAirFall(anim);
            }
        } else if (anim.is(JUMP_HIT)) {
            if (anim.isAt("attack") && this.hits != null) {
                this.playSound(FateSounds.SLASH_IMPACT.get(), 1, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.5f);
                Vec3 dir = Vec3.directionFromRotation(0, this.getViewYRot(1));
                this.hits.forEach(e -> {
                    if (this.doHurtTarget(e)) {
                        e.setDeltaMovement(dir.x(), -4, dir.z());
                        e.hurtMarked = true;
                        e.addEffect(new MobEffectInstance(FateMobEffects.GRAVITY.asHolder(), 200, 3));
                        if (e instanceof ServerPlayer player)
                            player.connection.send(new ClientboundSetEntityMotionPacket(player));
                    }
                });
                if (!this.hits.isEmpty()) {
                    AdvancedParticleContainer.make(new StaticFacingParticleData(FateParticles.RING.get(), this.getViewYRot(1), 40))
                            .addData(new ColorData(0.9f, 0.9f, 0.9f))
                            .addData(new ScaleData(1, 4, 3))
                            .addData(new ParticleMetaData(8, false, 0))
                            .add(this.level(), this.getX(), this.getEyeY(), this.getZ());
                }
                this.hits = null;
                this.setDeltaMovement(this.getDeltaMovement().add(0, -0.1, 0));
            }
            if (anim.isPast("attack")) {
                this.handleAirFall(anim);
            } else {
                this.setDeltaMovement(Vec3.ZERO);
                if (this.hits != null) {
                    this.hits.forEach(e -> {
                        e.setDeltaMovement(Vec3.ZERO);
                        if (e instanceof ServerPlayer player)
                            player.connection.send(new ClientboundSetEntityMotionPacket(player));
                    });
                }
            }
        } else if (anim.is(LEAP)) {
            if (anim.isAt("leap")) {
                Vec3 dir = this.getTarget() != null ? this.getTarget().position().subtract(this.position()) : this.getViewVector(1);
                dir = new Vec3(dir.x(), 0, dir.z());
                this.setDeltaMovement(dir.normalize().scale(4.5).add(0, 0.25, 0));
            }
            if (anim.isPast("leap")) {
                if (this.hitEntity == null)
                    this.hitEntity = new ArrayList<>();
                this.mobAttack(anim, this.getTarget(), e -> {
                    if (!this.hitEntity.contains(e)) {
                        this.hitEntity.add(e);
                        this.doHurtTarget(e);
                    }
                });
                if (!this.hitEntity.isEmpty()) {
                    S2CScreenShake.sendAround(this, 12, 8, 2);
                    this.setDeltaMovement(this.getDeltaMovement().scale(0.05));
                    this.getAnimationHandler().setAnimation(LEAP_SLASH);
                }
            }
        } else {
            if (anim.isAt("step")) {
                Vec3 dir = Utils.fromRelativeVector(this, new Vec3(0, 0, 1)).scale(0.3);
                this.setDeltaMovement(this.getDeltaMovement().add(dir));
            }
            if (anim.isAt("attack")) {
                this.playSound(FateSounds.SWOOSH_1.get(), 1, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.4f);
            }
            super.handleAttack(anim);
        }
    }

    private void handleAirFall(AnimationState anim) {
        this.fallDistance = 0;
        if (anim.done(0)) {
            if (this.onGround()) {
                this.getAnimationHandler().setAnimation(LAND);
            }
        }
        // Stuck check. Or e.g. if in water
        if (anim.isPast(6.0) && (!this.getInBlockState().is(Blocks.AIR) || !this.getBlockStateOn().is(Blocks.AIR))) {
            this.getAnimationHandler().setAnimation(LAND);
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hurt = super.doHurtTarget(entity);
        if (hurt) {
            if (this.lastHitTick != this.tickCount) {
                S2CScreenShake.sendAround(this, 12, 8, 2);
                this.playSound(FateSounds.HERACLES_HIT.get(), 1, this.getRandom().nextFloat() * 0.2f + 0.9f);
            }
            this.lastHitTick = this.tickCount;
        }
        return hurt;
    }

    @Override
    public AABB attackBB(AnimationState anim) {
        if (anim.is(JUMP)) {
            double widthH = this.getBbWidth() * 0.5 + 1.3;
            double length = this.getBbWidth() + 2.5;
            return new AABB(-widthH, -1, -1 * 0.5, widthH, this.getBbHeight() + 1.5, length);
        }
        double height = this.getBbHeight();
        double width = this.getBbWidth();
        double length = 1 * this.getScale();
        if (anim.is(ONE_HAND_HEAVY_1, TWO_HAND_HEAVY_1)) {
            width += 0.6 * this.getScale();
            length += 1.7 * this.getScale();
        }
        if (anim.is(ONE_HAND_HEAVY_2, ONE_HAND_HEAVY_3, TWO_HAND_HEAVY_2)) {
            width += 2.2 * this.getScale();
            length += 1.3 * this.getScale();
        }
        if (anim.is(UPPER_CUT)) {
            width += 0.6 * this.getScale();
            length += 1.7 * this.getScale();
        }
        return new AABB(-width * 0.5, -0.03, 0, width * 0.5, height + 0.03, length);
    }

    @Override
    public AnimationHandler<Heracles> getAnimationHandler() {
        return this.animationHandler;
    }

    @Override
    public boolean isValidParticipant() {
        return super.isValidParticipant() || this.getAnimationHandler().isCurrent(FAKE_DEATH);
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
    public double getSummonProgress(float partialTick) {
        double prog = super.getSummonProgress(partialTick);
        return prog >= 0 ? Mth.clamp(prog * 2, 0, 1) : prog;
    }

    @Override
    public Vector4f summonColor() {
        return this.summonColor;
    }

    @Override
    public WeaponTrail weaponTrailEdge(boolean left) {
        return new WeaponTrail(new Vector3f(0, 0, -0.8f), new Vector3f(0, 0, -3f));
    }
}
