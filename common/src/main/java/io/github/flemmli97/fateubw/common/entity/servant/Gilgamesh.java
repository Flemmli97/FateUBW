package io.github.flemmli97.fateubw.common.entity.servant;

import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.HeldEquipmentHandler;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.BehaviourUtils;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.OneshotAnimationPlay;
import io.github.flemmli97.fateubw.common.entity.misc.EnkiduChains;
import io.github.flemmli97.fateubw.common.entity.misc.EnumaElish;
import io.github.flemmli97.fateubw.common.entity.misc.WeaponProjectile;
import io.github.flemmli97.fateubw.common.entity.utils.CooldownHolder;
import io.github.flemmli97.fateubw.common.entity.utils.OnProjectileHit;
import io.github.flemmli97.fateubw.common.network.S2CScreenShake;
import io.github.flemmli97.fateubw.common.particles.SwirlingCylinderData;
import io.github.flemmli97.fateubw.common.particles.trail.provider.entity.EntityWeaponTrailProvider;
import io.github.flemmli97.fateubw.common.registry.FateAttributes;
import io.github.flemmli97.fateubw.common.registry.FateDataComponents;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import io.github.flemmli97.fateubw.common.registry.FateParticles;
import io.github.flemmli97.fateubw.common.registry.FateSounds;
import io.github.flemmli97.tenshilib.common.entity.ai.MoveControllerPlus;
import io.github.flemmli97.tenshilib.common.entity.ai.TargetPosition;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.AttackBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.SelectableBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.PlayAnimation;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetAwayFromTarget;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetWithinDist;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationDefinition;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationDefinitionContainer;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationHandler;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationState;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationsBuilder;
import io.github.flemmli97.tenshilib.common.particle.AdvancedParticleContainer;
import io.github.flemmli97.tenshilib.common.particle.data.ColorData;
import io.github.flemmli97.tenshilib.common.particle.data.EntityFollowData;
import io.github.flemmli97.tenshilib.common.particle.data.ParticleMetaData;
import io.github.flemmli97.tenshilib.common.particle.data.ScaleData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tslat.smartbrainlib.api.core.behaviour.ExtendedBehaviour;
import net.tslat.smartbrainlib.api.core.behaviour.custom.misc.Idle;
import net.tslat.smartbrainlib.api.core.behaviour.custom.move.StrafeTarget;
import net.tslat.smartbrainlib.api.core.behaviour.custom.path.SetWalkTargetToAttackTarget;
import net.tslat.smartbrainlib.util.BrainUtils;
import org.joml.Vector4f;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class Gilgamesh extends BaseServant implements OnProjectileHit {

    private static final float ATTACK_MOVE_SPEED = 1.65f;

    public static final AnimationsBuilder BUILDER = new AnimationsBuilder();
    public static final String ONE_HAND_1 = BUILDER.add("one_hand_1", AnimationsBuilder.definition(0.68)
            .marker("attack", 0.52)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.4)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.6));
    public static final String ONE_HAND_2 = BUILDER.add("one_hand_2", AnimationsBuilder.definition(0.68)
            .marker("attack", 0.48)
            .marker(EntityWeaponTrailProvider.TRAIL_START, 0.4)
            .marker(EntityWeaponTrailProvider.TRAIL_END, 0.6));
    public static final String STAB_1 = BUILDER.add("stab_1", AnimationsBuilder.definition(0.84)
            .marker("attack", 0.6, 0.72));
    public static final String GUARD = BUILDER.add("guard", AnimationsBuilder.definition(0.16));
    public static final String BABYLON_1 = BUILDER.add("babylon_1", AnimationsBuilder.definition(1.2)
            .marker("attack", 0.24));
    public static final String BABYLON_2 = BUILDER.add("babylon_2", AnimationsBuilder.definition(1.2)
            .marker("attack", 0.24));
    public static final String BABYLON_3 = BUILDER.add("babylon_3", AnimationsBuilder.definition(1.2)
            .marker("attack", 0.24));
    public static final String BABYLON_4 = BUILDER.add("babylon_4", AnimationsBuilder.definition(1.6)
            .marker("attack", 0.24));
    public static final String LEAP = BUILDER.add("leap", AnimationsBuilder.definition(0.96)
            .marker("leap", 0.32));
    public static final String EA = BUILDER.add("ea", AnimationsBuilder.definition(5)
            .marker("start_attack", 0.32).marker("wind_end", 3.6)
            .marker("charge_above_start", 2.48).marker("charge_above_end", 3.72)
            .marker("attack", 3.72));
    public static final String EA_FULL = BUILDER.add("ea_full", AnimationsBuilder.definition(12.56)
            .marker("start_attack", 0.32).marker("wind_end", 10.52)
            .marker("charge_above_start", 6.76).marker("charge_above_end", 10.72)
            .marker("attack", 10.72));

    public static final String DEATH = BUILDER.add("death", AnimationsBuilder.definition(4.6).infinite());
    public static final String SUMMON = BUILDER.add("summon", AnimationsBuilder.definition(2.));

    public static final String IDLE_BREAK_1 = BUILDER.add("idle_break_1", AnimationsBuilder.definition(2.68)
            .withTransitionTime(0, 5));
    public static final String IDLE_BREAK_2 = BUILDER.add("idle_break_2", AnimationsBuilder.definition(2.76)
            .withTransitionTime(0, 5));
    public static final AnimationDefinitionContainer ANIMS = BUILDER.build();

    private final Vector4f summonColor = new Vector4f(1.0f, 0.85f, 0.3f, 0.7f);

    private final AnimationHandler<Gilgamesh> animationHandler = new AnimationHandler<>(this, ANIMS);

    public final HeldEquipmentHandler heldEquipmentHandler = new HeldEquipmentHandler(this, new ItemStack(FateItems.ENUMAELISH.get()), null);

    private final CooldownHolder chainCooldown, leapCooldown;

    private final Set<EnkiduChains> hitChains = new HashSet<>();

    public Gilgamesh(EntityType<? extends Gilgamesh> entityType, Level level) {
        super(entityType, level);
        this.chainCooldown = this.createCooldown("chains", UniformGenerator.between(250, 400), this.hitChains::isEmpty);
        this.leapCooldown = this.createCooldown("leap", UniformGenerator.between(80, 140));
        this.moveControl = new MoveControllerPlus(this) {
            @Override
            public void strafe(float forward, float strafe) {
                super.strafe(forward * 2, strafe);
            }
        };
        this.revealServant();
    }

    @Override
    public HeldEquipmentHandler getEquipmentHandler() {
        return this.heldEquipmentHandler;
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCombatAI() {
        return AttackBehaviourBuilder.<Gilgamesh>create()
                .start(ONE_HAND_1).play(BehaviourUtils.cooldownedPlay(true, 18, 30))
                .condition(gil -> !gil.useRanged() && BehaviourUtils.ifCloserThan(4).test(gil))
                .end(7)
                .start(ONE_HAND_2).play(BehaviourUtils.cooldownedPlay(true, 18, 30))
                .condition(gil -> !gil.useRanged() && BehaviourUtils.ifCloserThan(4).test(gil))
                .end(7)
                .start(STAB_1).play(BehaviourUtils.cooldownedPlay(true, 18, 30))
                .condition(gil -> !gil.useRanged() && BehaviourUtils.ifCloserThan(4).test(gil))
                .end(7)
                .start(BABYLON_1, BABYLON_2, BABYLON_3).play(BehaviourUtils.cooldownedPlay(BehaviourUtils.ifCloserThan(24),
                        30, 50, entity -> entity.chainCooldown.offCooldown() ? 0 : 20))
                .prepare(new SetWalkTargetWithinDist<Gilgamesh>()
                        .min(8).max(20).speedMod(ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.timedMoveAttack(15, 30))
                .end(11 * 3)
                .start(BABYLON_1, BABYLON_2, BABYLON_3).play((PlayAnimation<Gilgamesh>) BehaviourUtils.<Gilgamesh>cooldownedPlay(BehaviourUtils.ifCloserThan(24),
                                30, 50, entity -> entity.chainCooldown.offCooldown() ? 0 : 20)
                        .startCondition(gil -> gil.chainCooldown.offCooldown() && BehaviourUtils.ifCloserThan(16).test(gil)))
                .condition(gil -> !gil.useRanged())
                .prepare(new SetWalkTargetToAttackTarget<Gilgamesh>().speedMod((owner, target) -> ATTACK_MOVE_SPEED).closeEnoughDist(BehaviourUtils.closeEnough(18)))
                .prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(9 * 3)
                .start(BABYLON_4).play((PlayAnimation<Gilgamesh>) BehaviourUtils.<Gilgamesh>cooldownedPlay(BehaviourUtils.ifCloserThan(24),
                                30, 50, entity -> entity.chainCooldown.offCooldown() ? 0 : 20)
                        .startCondition(gil -> gil.chainCooldown.offCooldown() && BehaviourUtils.ifCloserThan(16).test(gil)))
                .condition(gil -> gil.healthBelow(0.6f))
                .prepare(new SetWalkTargetToAttackTarget<Gilgamesh>().speedMod((owner, target) -> ATTACK_MOVE_SPEED).closeEnoughDist(BehaviourUtils.closeEnough(18)))
                .prepareOptional(BehaviourUtils.timedMoveAttack())
                .end(18)
                .start(EA).play(BehaviourUtils.cooldownedPlay(false, 20, 35))
                .condition(BaseServant::canUseNobelPhantasm)
                .prepare(new SetWalkTargetWithinDist<Gilgamesh>()
                        .min(4).max(8).speedMod(ATTACK_MOVE_SPEED)).prepareOptional(BehaviourUtils.moveAttack())
                .end(50)
                .build();
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCooldownAI() {
        return SelectableBehaviourBuilder.<Gilgamesh>builder()
                .add(3, Gilgamesh::useRanged, new Idle<>())
                .add(12, new StrafeTarget<Gilgamesh>().strafeDistance(15).speedMod(ATTACK_MOVE_SPEED))
                .add(7, new SetWalkTargetAwayFromTarget<Gilgamesh>().radius(11).speedMod(ATTACK_MOVE_SPEED), BehaviourUtils.moveTo())
                .add(4, gil -> gil.leapCooldown.offCooldown() && BehaviourUtils.ifCloserThan(7).test(gil), new OneshotAnimationPlay<Gilgamesh>(LEAP)
                        .whenStarting(e -> {
                            e.leapCooldown.use();
                            BehaviourUtils.modifyExpiringMemory(this, MemoryModuleType.ATTACK_COOLING_DOWN, -15);
                        }), new Idle<>()).build();
    }

    @Override
    protected String[] idleAnimations() {
        return new String[]{IDLE_BREAK_1, IDLE_BREAK_2};
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.heldEquipmentHandler.setInUse(this.getAnimationHandler().isCurrent(EA, EA_FULL) || this.healthBelow(0.5f));
            this.hitChains.removeIf(chains -> !chains.isAlive());
        }
    }

    @Override
    public void setupAttack(AnimationDefinition anim) {
        if (this.getAnimationHandler().isCurrent(BABYLON_1, BABYLON_2, BABYLON_3, BABYLON_4)) {
            BrainUtils.clearMemory(this, MemoryModuleType.LOOK_TARGET);
            this.getNavigation().stop();
            return;
        }
        super.setupAttack(anim);
    }

    @Override
    public void handleAttack(AnimationState anim) {
        if (anim.is(EA, EA_FULL)) {
            if (anim.isAt("start_attack")) {
                this.startUsingItem(InteractionHand.MAIN_HAND);
                this.getMainHandItem().set(FateDataComponents.GLOWING_ITEM.get(), Unit.INSTANCE);
            }
            if (anim.isPast("start_attack") && !anim.isPast("wind_end")) {
                S2CScreenShake.sendAround(this, 32, 2, 0.5f);
            }
            if (!anim.isAt("attack")) {
                this.setTargetPositionFromAttackTarget();
            }
            if (anim.isAt("attack")) {
                this.ea(this.getTargetPosition());
            }
        } else if (anim.is(BABYLON_1, BABYLON_2, BABYLON_3, BABYLON_4)) {
            LivingEntity target = this.getTarget();
            if (!anim.isPast("attack") && target != null) {
                this.getLookControl().setLookAt(target, 60.0F, 30.0F);
            }
            if (anim.isAt("attack")) {
                this.attackWithRangedAttack(target);
            }
        } else if (anim.is(LEAP)) {
            if (anim.isAt("leap")) {
                Vec3 dir = this.getTarget() != null ? this.getTarget().position().subtract(this.position()) : this.getViewVector(1);
                dir = new Vec3(dir.x(), 0, dir.z()).normalize().scale(-2);
                this.setDeltaMovement(dir.x(), 0.3, dir.z());
            }
        } else {
            if (anim.isAt("attack")) {
                this.playSound(FateSounds.SWOOSH_2.get(), 1, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.7f);
            }
            super.handleAttack(anim);
        }
    }

    @Override
    protected float getKnockback(Entity attacker, DamageSource damageSource) {
        if (this.getAnimationHandler().isCurrent(STAB_1))
            return 0;
        return super.getKnockback(attacker, damageSource) + 3;
    }

    @Override
    public AnimationHandler<Gilgamesh> getAnimationHandler() {
        return this.animationHandler;
    }

    @Override
    public AABB attackBB(AnimationState anim) {
        double height = this.getBbHeight();
        double width = this.getBbWidth();
        double length = 1 * this.getScale();
        if (anim.is(ONE_HAND_1)) {
            width += 0.5 * this.getScale();
            length += 0.7 * this.getScale();
        }
        if (anim.is(ONE_HAND_2)) {
            width += 1.2 * this.getScale();
            length += 0.8 * this.getScale();
        }
        if (anim.is(STAB_1)) {
            width += 0.3 * this.getScale();
            length += 0.9 * this.getScale();
        }
        return new AABB(-width * 0.5, -0.03, 0, width * 0.5, height + 0.03, length);
    }


    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.getAnimationHandler().isCurrent(EA, EA_FULL) && this.isNoblePhantasmImmune(source)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float damage) {
        if (!this.isInvulnerableTo(damageSource) && !damageSource.is(DamageTypeTags.BYPASSES_ARMOR)
                && !damageSource.is(DamageTypeTags.IS_PROJECTILE)
                && this.getMainHandItem().is(FateItems.ENUMAELISH.get()) && this.getRandom().nextFloat() < 0.15) {
            this.playSound(FateSounds.GILGAMESH_BLOCK.get(), 1, 1);
            this.getAnimationHandler().setAnimation(GUARD);
            if (damageSource.getEntity() instanceof LivingEntity entity && entity.distanceToSqr(this) < 64) {
                Vec3 dir = entity.position().subtract(this.position());
                dir = new Vec3(dir.x(), 0, dir.z()).normalize().scale(5);
                entity.setDeltaMovement(entity.getDeltaMovement().add(dir).add(0, 0.3, 0));
            }
            AdvancedParticleContainer.make(new SwirlingCylinderData(FateParticles.SWIRLING_CYLINDER.get(),
                            this.getBbWidth() * 1.5f, this.getBbWidth() * 1.5f, this.getBbHeight() * 2,
                            150 / 255f, 0, 0, 0.8f,
                            150 / 255f, 0, 0, 0,
                            15, SwirlingCylinderData.Type.NOISE))
                    .addData(new EntityFollowData(this))
                    .addData(new ColorData(new Vector4f(1, 1, 1, 0), Optional.of(new Vector4f(1)), 4))
                    .add(this.level(), this.getX(), this.getY(), this.getZ());
            AdvancedParticleContainer.make(new SwirlingCylinderData(FateParticles.SWIRLING_CYLINDER.get(),
                            this.getBbWidth() * 1.5f, this.getBbWidth() * 1.5f, this.getBbHeight() * 2,
                            0, 0, 0, 0.2f,
                            0, 0, 0, 0,
                            15, SwirlingCylinderData.Type.NOISE))
                    .addData(new EntityFollowData(this))
                    .addData(new ColorData(new Vector4f(1, 1, 1, 0), Optional.of(new Vector4f(1)), 4))
                    .add(this.level(), this.getX(), this.getY(), this.getZ());
            for (int i = 0; i < 16; i++) {
                float red = (150 + this.getRandom().nextInt(100)) / 255f;
                float col = (10 + this.getRandom().nextInt(200)) / 255f;
                if (col >= red * 0.8) {
                    col = 0.1f;
                    red = 0.1f;
                }
                AdvancedParticleContainer.make(FateParticles.LIGHTNING_SPARK.get())
                        .addData(new ScaleData(0.3f + this.getRandom().nextFloat() * 0.2f))
                        .addData(new ColorData(red, col, col, 0.8f))
                        .addData(new ParticleMetaData(5, false, 0))
                        .add(this.level(), this.getRandomX(8), this.getY(this.getRandom().nextDouble() * 7 - 2), this.getRandomZ(8));
            }
            return false;
        }
        return !this.getAnimationHandler().isCurrent(EA, EA_FULL) && super.hurt(damageSource, damage);
    }

    @Override
    public void onManaLeech(Entity source) {
        if (source != this) {
            double amount = this.getAttributeValue(FateAttributes.MANA_LEECH.asHolder());
            this.regenMana(amount * 0.4);
            return;
        }
        super.onManaLeech(source);
    }

    @Override
    protected boolean ignoreExternalMobInfluence() {
        return this.getAnimationHandler().isCurrent(EA, EA_FULL);
    }

    @Override
    public boolean nobelPhantasmCheck() {
        return this.healthBelow(0.5f) && super.nobelPhantasmCheck();
    }

    public void ea(TargetPosition target) {
        this.getMainHandItem().remove(FateDataComponents.GLOWING_ITEM.get());
        if (!this.attemptUseNobelPhantasm())
            return;
        EnumaElish ea = new EnumaElish(this.level(), this);
        if (target != null) {
            Vec3 pos = target.asVec(ea.position());
            ea.setRotationTo(pos.x(), pos.y(), pos.z(), 0);
        }
        this.level().addFreshEntity(ea);
        this.revealServant();
        this.stopUsingItem();
    }

    public void attackWithRangedAttack(LivingEntity target) {
        double perc = Mth.clamp(1 - this.getHealth() / this.getMaxHealth(), 0.2, 1);
        int randAmount = (int) (16 * perc);
        int base = 6 + (int) (8 * perc);
        int weaponAmount = this.getRandom().nextInt(Math.max(1, randAmount)) + base;
        if (this.getAnimationHandler().getAnimation() == null)
            this.spawnBehind(target, weaponAmount);
        else if (this.getAnimationHandler().isCurrent(BABYLON_1, BABYLON_2, BABYLON_3)) {
            int chainChance = 0;
            if (this.chainCooldown.offCooldown()) {
                if (this.getHealth() < this.getMaxHealth() * 0.3) {
                    chainChance = 3;
                } else if (this.getHealth() < this.getMaxHealth() * 0.5) {
                    chainChance = 5;
                } else if (this.getHealth() < this.getMaxHealth() * 0.8) {
                    chainChance = 7;
                }
            }
            if (chainChance > 0 && this.getRandom().nextInt(chainChance) == 0) {
                this.spawnChains(target, weaponAmount);
            } else if (this.getRandom().nextInt(3) == 0)
                this.spawnAroundTarget(target, weaponAmount);
            else
                this.spawnBehind(target, weaponAmount);
        } else if (this.getAnimationHandler().isCurrent(BABYLON_4)) {
            this.spawnInFront(target);
        }
    }

    private void spawnBehind(LivingEntity target, int amount) {
        WeaponProjectile.spawnWeapons(this, target, amount, 6 + amount / 5, WeaponProjectile.Type.BABYLON);
    }

    private void spawnAroundTarget(LivingEntity target, int amount) {
        WeaponProjectile.spawnWeaponsAround(this, target, amount, 6 + amount / 5, WeaponProjectile.Type.BABYLON);
    }

    private void spawnChains(LivingEntity target, int amount) {
        amount = Math.max(10, Mth.ceil(amount * 0.7));
        EnkiduChains.spawnWeaponsAround(this, target, amount, 7 + amount / 7);
    }

    private void spawnInFront(LivingEntity target) {
        WeaponProjectile.spawnWeaponsInFront(this, target, WeaponProjectile.Type.BABYLON);
    }

    protected boolean useRanged() {
        return this.getMainHandItem().getItem() != FateItems.ENUMAELISH.get();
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
    public Vector4f summonColor() {
        return this.summonColor;
    }

    @Override
    public void onProjectileHit(Entity entity) {
        if (entity instanceof EnkiduChains chains) {
            if (this.hitChains.isEmpty()) {
                BehaviourUtils.modifyExpiringMemory(this, MemoryModuleType.ATTACK_COOLING_DOWN, -20);
                this.chainCooldown.use();
                if (BehaviourUtils.ifCloserThan(6).test(this)) {
                    this.getAnimationHandler().setAnimation(LEAP);
                }
            }
            this.hitChains.add(chains);
        }
    }
}