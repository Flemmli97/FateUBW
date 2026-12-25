package io.github.flemmli97.fateubw.common.entity.servant;

import io.github.flemmli97.fateubw.api.datapack.ServantExtraData;
import io.github.flemmli97.fateubw.common.config.CommonConfig;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.HeldEquipmentHandler;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.BehaviourUtils;
import io.github.flemmli97.fateubw.common.entity.ai.behaviour.TeleportBehaviour;
import io.github.flemmli97.fateubw.common.entity.misc.MagicBeam;
import io.github.flemmli97.fateubw.common.entity.misc.MagicBufCircle;
import io.github.flemmli97.fateubw.common.entity.utils.ServantModelLike;
import io.github.flemmli97.fateubw.common.registry.FateAttributes;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import io.github.flemmli97.fateubw.common.registry.FateMobEffects;
import io.github.flemmli97.fateubw.common.registry.FateSounds;
import io.github.flemmli97.fateubw.common.utils.TeleportUtils;
import io.github.flemmli97.fateubw.common.utils.Utils;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.AttackBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.SelectableBehaviourBuilder;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.LeapInDirection;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetAwayFromTarget;
import io.github.flemmli97.tenshilib.common.entity.ai.brain.behaviour.SetWalkTargetWithinDist;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationDefinitionContainer;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationHandler;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationState;
import io.github.flemmli97.tenshilib.common.entity.animated.AnimationsBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tslat.smartbrainlib.api.core.behaviour.ExtendedBehaviour;
import net.tslat.smartbrainlib.api.core.behaviour.custom.misc.Idle;
import org.joml.Vector4f;

import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

public class Medea extends BaseServant {

    public static final AnimationsBuilder BUILDER = new AnimationsBuilder();
    public static final String CAST_1 = BUILDER.add("cast_1", AnimationsBuilder.definition(0.8).marker("attack", 0.6));
    public static final String CAST_2 = BUILDER.add("cast_2", AnimationsBuilder.definition(0.92).marker("attack", 0.72));
    public static final String CAST_3 = BUILDER.add("cast_3", AnimationsBuilder.definition(1.36).marker("attack", 1.2));
    public static final String CAST_4 = BUILDER.add("cast_4", AnimationsBuilder.definition(3.04)
            .marker("attack_start", 0.72).marker("attack_end", 2.6)
            .marker("teleport_start", 0.28).marker("teleport_end", 2.8));
    public static final String MAGIC_CIRCLE = BUILDER.add("magic_circle", AnimationsBuilder.definition(2.2)
            .marker("attack", 1.04).marker("push", 0.52));
    public static final String RULE_BREAKER = BUILDER.add("rule_breaker", AnimationsBuilder.definition(2.72)
            .marker("attack", 1.84).marker("teleport_start", 0.8).marker("teleport_end", 2.44));
    public static final String SUMMON = BUILDER.add("summon", AnimationsBuilder.definition(2.));
    public static final AnimationDefinitionContainer ANIMS = BUILDER.build();

    public static final String CIRCLE_COMMAND = FateEntities.MEDEA_CASTER.getID() + ".circle";

    private final AnimationHandler<Medea> animationHandler = new AnimationHandler<>(this, ANIMS).withChangeListener(anim -> {
        if (!this.level().isClientSide()) {
            if (this.teleportPre != null) {
                this.teleportPre = null;
                this.teleportPos = null;
                this.setNoGravity(this.gravityPre);
            }
        }
        return false;
    });

    public final HeldEquipmentHandler heldEquipmentHandler = new HeldEquipmentHandler(this, new ItemStack(FateItems.RULE_BREAKER.get()), null);

    private boolean gravityPre;
    private Vec3 teleportPre, teleportPos;

    private int circleDelay, aiCircledelay;
    private Vec3 circlePos;

    private final Vector4f summonColor = new Vector4f(59 / 255f, 14 / 255f, 76 / 255f, 0.7f);

    public Medea(EntityType<? extends BaseServant> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(FateItems.STAFF.get()));
    }

    @Override
    public ItemStack getRenderHandStack(InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> {
                ItemStack stack = this.getMainHandItem();
                if (stack.is(FateItems.STAFF.get()) || stack.is(FateItems.RULE_BREAKER.get())) {
                    yield stack;
                }
                yield ServantModelLike.getStack(FateItems.STAFF.get());
            }
            case OFF_HAND -> this.getOffhandItem();
        };
    }

    @Override
    public HeldEquipmentHandler getEquipmentHandler() {
        return this.heldEquipmentHandler;
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCombatAI() {
        return AttackBehaviourBuilder.<Medea>create()
                .start(CAST_1).play(BehaviourUtils.cooldownedPlay(BehaviourUtils.ifCloserThan(15), 20, 40))
                .prepare(new SetWalkTargetWithinDist<Medea>()
                        .min(6).max(15).speedMod(1.1f)).prepareOptional(BehaviourUtils.moveAttack())
                .end(11)
                .start(CAST_1).play(BehaviourUtils.cooldownedPlay(BehaviourUtils.ifCloserThan(15), 20, 40))
                .condition(BehaviourUtils.ifCloserThan(6))
                .prepare(new LeapInDirection<Medea>()
                        .horizontalDirection((owner, target) -> LeapInDirection.createBackwardsVec(owner.position(), target.position()).scale(1.2f)))
                .end(15)
                .start(CAST_2).play(BehaviourUtils.cooldownedPlay(BehaviourUtils.ifCloserThan(15), 20, 40))
                .prepare(new SetWalkTargetWithinDist<Medea>()
                        .min(6).max(15).speedMod(1.1f)).prepareOptional(BehaviourUtils.moveAttack())
                .end(11)
                .start(CAST_3).play(BehaviourUtils.cooldownedPlay(BehaviourUtils.ifCloserThan(15), 20, 40))
                .prepare(new SetWalkTargetWithinDist<Medea>()
                        .min(6).max(15).speedMod(1.1f)).prepareOptional(BehaviourUtils.moveAttack())
                .end(9)
                .start(CAST_3).play(BehaviourUtils.cooldownedPlay(BehaviourUtils.ifCloserThan(15), 20, 40))
                .condition(BehaviourUtils.ifCloserThan(6))
                .prepare(new LeapInDirection<Medea>()
                        .horizontalDirection((owner, target) -> LeapInDirection.createBackwardsVec(owner.position(), target.position()).scale(1.2f)))
                .end(13)
                .start(CAST_4).play(BehaviourUtils.cooldownedPlay(false, 20, 40))
                .condition(BehaviourUtils.ifCloserThan(18))
                .end(6)
                .start(MAGIC_CIRCLE).play(BehaviourUtils.cooldownedPlay(false, 30, 60))
                .condition(medea -> medea.aiCircledelay < 0)
                .end(8)
                .start(RULE_BREAKER).play(BehaviourUtils.cooldownedPlay(false, 20, 40))
                .condition(BaseServant::canUseNobelPhantasm)
                .prepare(new SetWalkTargetWithinDist<Medea>()
                        .min(7).max(12).speedMod(1.2f)).prepareOptional(BehaviourUtils.moveAttack())
                .end(50)
                .build();
    }

    @Override
    public ExtendedBehaviour<? extends BaseServant> getCooldownAI() {
        return SelectableBehaviourBuilder.<BaseServant>builder()
                .add(4, new TeleportBehaviour<BaseServant>()
                        .min(2).max(12)
                        .teleportMin(6)
                        .teleportMax(13), new Idle<>())
                .add(7, BehaviourUtils.ifCloserThan(5), new TeleportBehaviour<BaseServant>()
                        .min(2).max(12)
                        .teleportMin(8)
                        .teleportMax(14), new Idle<>())
                .add(15, new SetWalkTargetAwayFromTarget<BaseServant>()
                        .radius(8).speedMod(1.1f), BehaviourUtils.moveTo()).build();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        --this.circleDelay;
        --this.aiCircledelay;
        if (this.level().isClientSide) {
            if (this.getAnimationHandler().isCurrent(MAGIC_CIRCLE) && this.getAnimationHandler().getAnimation().isAt("attack")) {
                this.sphereParticles();
            }
        } else {
            if (this.tickCount % 10 == 0 && this.circlePos != null) {
                if (this.level().getEntities(EntityTypeTest.forClass(MagicBufCircle.class), new AABB(this.circlePos.add(-2, -2, -2),
                        this.circlePos.add(2, 2, 2)), e -> e.getOwner() == this).isEmpty()) {
                    this.circlePos = null;
                }
            }
            this.heldEquipmentHandler.setInUse(this.getAnimationHandler().isCurrent(RULE_BREAKER));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CircleDelay", this.circleDelay);
        tag.putInt("CircleDelayAI", this.aiCircledelay);
        if (this.circlePos != null) {
            tag.putDouble("CircleX", this.circlePos.x());
            tag.putDouble("CircleY", this.circlePos.y());
            tag.putDouble("CircleZ", this.circlePos.z());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.circleDelay = tag.getInt("CircleDelay");
        this.aiCircledelay = tag.getInt("CircleDelayAI");
        if (tag.contains("CircleX")) {
            this.circlePos = new Vec3(tag.getDouble("CircleX"), tag.getDouble("CircleY"), tag.getDouble("CircleZ"));
        }
    }

    @Override
    public boolean hasRestriction() {
        return super.hasRestriction() || this.circlePos != null;
    }

    @Override
    public BlockPos getRestrictCenter() {
        return this.circlePos != null ? BlockPos.containing(this.circlePos) : super.getRestrictCenter();
    }

    @Override
    public boolean isWithinRestriction(BlockPos pos) {
        if (this.circlePos != null) {
            float range = this.props().getConfig(ServantExtraData.MAGIC_CIRCLE_RANGE);
            if (this.circlePos.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) > range * range)
                return false;
        }
        return super.isWithinRestriction(pos);
    }

    @Override
    public Map<String, Optional<BooleanSupplier>> specialCommands() {
        return Map.of(CIRCLE_COMMAND, Optional.empty());
    }

    @Override
    public void doSpecialCommand(ServerPlayer sender, String id) {
        if (id.equals(CIRCLE_COMMAND) && this.circleDelay <= 0) {
            this.getNavigation().stop();
            this.getAnimationHandler().setAnimation(MAGIC_CIRCLE);
        }
    }

    @Override
    public void handleAttack(AnimationState anim) {
        if (anim.is(CAST_1, CAST_2, CAST_3)) {
            LivingEntity target = this.getTarget();
            if (target != null) {
                this.lookAt(target, 60, 30);
            }
            if (anim.isAt("attack")) {
                this.singleShot(target);
            }
        } else if (anim.is(CAST_4)) {
            LivingEntity target = this.getTarget();
            if (target != null) {
                this.lookAt(target, 60, 30);
            }
            if (anim.isAt("teleport_start")) {
                this.teleportPre = this.position();
                this.gravityPre = this.isNoGravity();
                this.teleportTo(this.getX(), this.getY() + 8, this.getZ());
                this.teleportPos = this.position();
            }
            if (this.teleportPos != null) {
                this.setPos(this.teleportPos);
            }
            if (anim.isAt("teleport_end")) {
                this.fallDistance = 0;
                this.teleportTo(this.teleportPre.x(), this.teleportPre.y(), this.teleportPre.z());
                this.teleportPre = null;
                this.teleportPos = null;
                this.setNoGravity(this.gravityPre);
            }
            if (anim.isAt("attack_start")) {
                this.applyManaLeechDebuff(60, 0.3);
            }
            if (anim.isPast("attack_start") && !anim.isPast("attack_end") && this.tickCount % 3 == 0) {
                this.attackWithRangedAttack(target);
            }
        } else if (anim.is(MAGIC_CIRCLE)) {
            if (anim.isAt("attack")) {
                this.makeCircle();
            }
            if (anim.isAt("push")) {
                this.level().getEntities(EntityTypeTest.forClass(LivingEntity.class),
                                this.getBoundingBox().inflate(12, 8, 12),
                                this.targetPred)
                        .forEach(e -> {
                            Vec3 dir = e.position().subtract(this.position());
                            boolean none = dir.x() == 0 && dir.z() == 0;
                            dir = new Vec3(none ? 1 : dir.x(), 0, dir.z()).normalize().scale(2.5);
                            e.setDeltaMovement(e.getDeltaMovement().add(dir));
                            e.hurtMarked = true;
                        });
            }
        } else if (anim.is(RULE_BREAKER)) {
            LivingEntity target = this.getTarget();
            if (target != null) {
                this.lookAt(target, 60, 30);
            }
            if (anim.isAt("teleport_start")) {
                Vec3 dir;
                if (this.getTarget() != null) {
                    dir = this.getTarget().position().subtract(this.position());
                } else {
                    Vec3 look = Vec3.directionFromRotation(0, this.getYHeadRot()).scale(11);
                    HitResult res = this.level().clip(new ClipContext(this.getEyePosition(), this.getEyePosition().add(look), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                    dir = res.getLocation().subtract(this.getEyePosition());
                }
                Vec3 off = dir.normalize();
                dir = dir.subtract(off);
                this.teleportPre = this.position();
                this.gravityPre = this.isNoGravity();
                TeleportUtils.teleportTo(this, this.getX() + dir.x(), this.getY() + dir.y(), this.getZ() + dir.z(),
                        FateSounds.TELEPORT.get(), ParticleTypes.WITCH);
                this.teleportPos = this.position();
            }
            if (anim.isAt("teleport_end") && this.teleportPre != null) {
                this.teleportTo(this.teleportPre.x(), this.teleportPre.y(), this.teleportPre.z());
                this.teleportPre = null;
                this.teleportPos = null;
                this.setNoGravity(this.gravityPre);
            }
            if (anim.isAt("attack")) {
                this.ruleBreaker();
            }
        }
    }

    @Override
    public AABB attackBB(AnimationState anim) {
        double height = this.getBbHeight();
        double width = this.getBbWidth();
        double length = 1 * this.getScale();
        if (anim.is(RULE_BREAKER)) {
            width += 0.2 * this.getScale();
            length += 0.7 * this.getScale();
        }
        return new AABB(-width * 0.5, -0.03, 0, width * 0.5, height + 0.03, length);
    }

    @Override
    public AnimationHandler<Medea> getAnimationHandler() {
        return this.animationHandler;
    }


    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.getAnimationHandler().isCurrent(RULE_BREAKER) && this.isNoblePhantasmImmune(source)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public void onManaLeech(Entity source) {
        if (source != this) {
            double amount = this.getAttributeValue(FateAttributes.MANA_LEECH.asHolder());
            this.regenMana(amount * 0.5);
            return;
        }
        super.onManaLeech(source);
    }

    private boolean transit(boolean teleportOnly) {
        AnimationState anim = this.getAnimationHandler().getAnimation();
        if (anim == null)
            return false;
        if (anim.is(CAST_4)) {
            if (!teleportOnly)
                return anim.isPast("teleport_start", 0.56);
            return anim.isPast("teleport_start", 0.56) || anim.isPast("teleport_end");
        }
        return anim.is(RULE_BREAKER) && (anim.isPast("teleport_start", 1.32) || anim.isPast("teleport_end", 2.6));
    }

    @Override
    public boolean isInvisible() {
        if (this.transit(true)) {
            return true;
        }
        return super.isInvisible();
    }

    @Override
    public boolean nobelPhantasmCheck() {
        return this.healthBelow(0.6f) && super.nobelPhantasmCheck();
    }

    public void ruleBreaker() {
        if (!this.attemptUseNobelPhantasm())
            return;
        boolean[] success = {false};
        this.mobAttack(this.getAnimationHandler().getAnimation(), this.getTarget(), entity -> {
            if (this.doHurtTarget(entity)) {
                entity.addEffect(new MobEffectInstance(FateMobEffects.RULE_BREAKER.asHolder(), CommonConfig.ruleBreakerDuration));
                if (entity instanceof BaseServant servant) {
                    servant.useMana(servant.getMana());
                }
                entity.getActiveEffects().removeIf(inst -> inst.getEffect().value().getCategory() != MobEffectCategory.HARMFUL);
                success[0] = true;
            }
        });
        if (success[0]) {
            this.playSound(FateSounds.RULE_BREAKER.get(), 2, 1);
        }
        this.revealServant();
    }

    public void singleShot(LivingEntity target) {
        int strength = 0;
        MobEffectInstance eff = this.getEffect(MobEffects.DAMAGE_BOOST);
        if (eff != null)
            strength = eff.getAmplifier();
        MagicBeam beam = new MagicBeam(this.level(), this, target);
        Vec3 look = this.getViewVector(1);
        beam.setPos(this.getEyePosition().add(look.x(), 2, look.z()));
        beam.setDamageMultiplier(1 + strength * 0.15f);
        if (target != null)
            beam.setRotationTo(target, 0);
        else {
            beam.setRotationToDir(look.x(), look.y(), look.z(), 0);
        }
        this.playSound(FateSounds.MAGIC_SPAWN.get(), 2, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        this.level().addFreshEntity(beam);
        this.revealServant();
    }

    public void attackWithRangedAttack(LivingEntity target) {
        int strength = 0;
        MobEffectInstance eff = this.getEffect(MobEffects.DAMAGE_BOOST);
        if (eff != null)
            strength = eff.getAmplifier();
        int amount = this.getRandom().nextInt(2) + 1;
        for (Vec3 offset : Utils.randomSidedPositions(this, amount, 7, false)) {
            MagicBeam beam = new MagicBeam(this.level(), this, target);
            beam.setDamageMultiplier(0.9f + strength * 0.15f);
            beam.setPos(offset.x, offset.y, offset.z);
            if (target != null)
                beam.setRotationTo(target, 0);
            else {
                Vec3 dir = this.getViewVector(1);
                beam.setRotationToDir(dir.x(), dir.y(), dir.z(), 0);
            }
            this.playSound(FateSounds.MAGIC_SPAWN.get(), 2, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.level().addFreshEntity(beam);
        }
        this.revealServant();
    }

    public void makeCircle() {
        if (!this.level().isClientSide) {
            MagicBufCircle circle = new MagicBufCircle(this.level(), this, this.props().getConfig(ServantExtraData.MAGIC_CIRCLE_RANGE));
            this.level().addFreshEntity(circle);
            int duration = this.props().getConfig(ServantExtraData.MAGIC_CIRCLE_DURATION);
            this.circleDelay = duration + this.random.nextInt(100);
            this.aiCircledelay = duration + this.random.nextInt(400);
            this.circlePos = circle.position();
            if (this.getOwner() != null)
                this.getOwner().sendSystemMessage(Component.translatable("fateubw.chat.medea.circle.spawn"));
            this.playSound(FateSounds.MEDEA_CIRCLE.get(), 1, 1);
        }
    }

    private void sphereParticles() {
        double goldenAngle = Math.PI * (Math.sqrt(5) - 1);
        for (int i = 0; i < 40; i++) {
            double phi = Math.acos(1 - 2. * i / 50);
            double theta = goldenAngle * i;
            double x = Math.cos(theta) * Math.sin(phi);
            double y = Math.sin(theta) * Math.sin(phi);
            double z = Math.cos(phi);
            this.level().addParticle(ParticleTypes.WITCH, this.getX() + x, this.getY(0.5) + y, this.getZ() + z, x * 0.15, y * 0.15, z * 0.15);
        }
    }

    @Override
    protected String getSummonAnimation() {
        return SUMMON;
    }

    @Override
    public Vector4f summonColor() {
        return this.summonColor;
    }
}
