package io.github.flemmli97.fateubw.common.entity.misc;

import com.mojang.datafixers.util.Pair;
import io.github.flemmli97.fateubw.common.config.CommonConfig;
import io.github.flemmli97.fateubw.common.entity.utils.EntityTrailHandler;
import io.github.flemmli97.fateubw.common.particles.trail.TrailInfo;
import io.github.flemmli97.fateubw.common.particles.trail.provider.ParticlePositionProvider;
import io.github.flemmli97.fateubw.common.registry.FateDamageTypes;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.fateubw.common.registry.FateParticles;
import io.github.flemmli97.fateubw.common.registry.FateSounds;
import io.github.flemmli97.fateubw.common.utils.Utils;
import io.github.flemmli97.tenshilib.common.entity.EntityUtils;
import io.github.flemmli97.tenshilib.common.entity.ai.TargetPosition;
import io.github.flemmli97.tenshilib.common.particle.AdvancedParticleContainer;
import io.github.flemmli97.tenshilib.common.particle.data.ColorData;
import io.github.flemmli97.tenshilib.common.particle.data.MotionData;
import io.github.flemmli97.tenshilib.common.particle.data.ParticleMetaData;
import io.github.flemmli97.tenshilib.common.particle.data.ScaleData;
import io.github.flemmli97.tenshilib.common.utils.HitResultUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class WeaponProjectile extends BaseProjectile {

    protected static final EntityDataAccessor<ItemStack> WEAPON_TYPE = SynchedEntityData.defineId(WeaponProjectile.class, EntityDataSerializers.ITEM_STACK);
    protected static final EntityDataAccessor<Integer> SHOOT_TIME = SynchedEntityData.defineId(WeaponProjectile.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> PREPARING = SynchedEntityData.defineId(WeaponProjectile.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> DESPAWN = SynchedEntityData.defineId(WeaponProjectile.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<BlockPos> GROUND = SynchedEntityData.defineId(WeaponProjectile.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> TYPE_DATA = SynchedEntityData.defineId(WeaponProjectile.class, EntityDataSerializers.INT);

    private static final float SPEED = 1.5f;

    private Function<WeaponProjectile, TargetPosition> target;

    public final int renderRand = this.random.nextInt(1000);

    private final BlockState particleState = Blocks.GOLD_BLOCK.defaultBlockState();
    private int preparationTick, despawnTimer;

    private Type type = Type.BABYLON;
    private final EntityTrailHandler trailHandler = new EntityTrailHandler(this, 12).setInfo(this.getWeaponType().trail);

    public WeaponProjectile(EntityType<? extends WeaponProjectile> type, Level level) {
        super(type, level);
    }

    public WeaponProjectile(Level level, LivingEntity shootingEntity) {
        super(FateEntities.BABYLON.get(), level, shootingEntity);
        this.entityData.set(SHOOT_TIME, 15 + this.random.nextInt(15));
    }

    public WeaponProjectile(Level level, LivingEntity shootingEntity, Function<WeaponProjectile, TargetPosition> target) {
        this(level, shootingEntity);
        this.target = target;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WEAPON_TYPE, ItemStack.EMPTY);
        builder.define(PREPARING, true);
        builder.define(SHOOT_TIME, 20);
        builder.define(DESPAWN, false);
        builder.define(GROUND, BlockPos.ZERO);
        builder.define(TYPE_DATA, 0);
    }

    public void shootIn(int delay) {
        this.entityData.set(SHOOT_TIME, delay);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == GROUND) {
            this.setInGround(this.entityData.get(GROUND));
        }
        if (key == TYPE_DATA) {
            int id = this.entityData.get(TYPE_DATA);
            if (id >= 0 && id < Type.values().length)
                this.setType(Type.values()[id]);
        }
    }

    public void setType(Type type) {
        this.setDamageMultiplier(type == Type.BABYLON ? CommonConfig.babylonScale : CommonConfig.ubwScale);
        this.type = type;
        this.entityData.set(TYPE_DATA, this.type.ordinal());
        this.trailHandler.setInfo(this.getWeaponType().trail);
    }

    public Type getWeaponType() {
        return this.type;
    }

    public boolean preparing() {
        return this.entityData.get(PREPARING);
    }

    @Override
    public int livingTickMax() {
        return this.inGround ? Integer.MAX_VALUE : 250;
    }

    @Override
    public void tick() {
        if (this.preparing()) {
            this.updatePreparation();
        } else {
            if (!this.level().isClientSide) {
                Entity thrower = this.getOwner();
                if (thrower == null || !thrower.isAlive()) {
                    this.discard();
                    return;
                }
            }
            if (this.level().isClientSide && !this.inGround && this.type == Type.BABYLON)
                this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, this.particleState), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            super.tick();
        }
        if (this.despawning()) {
            ++this.despawnTimer;
            if (!this.level().isClientSide) {
                if (this.despawnTimer >= 40)
                    this.discard();
            } else if (this.random.nextBoolean()) {
                AdvancedParticleContainer.make(FateParticles.LIGHT.get())
                        .addData(new ColorData(this.getWeaponType().particleColor, Optional.empty(), 0))
                        .addData(new ScaleData(0.15f))
                        .addData(new MotionData(this.random.nextGaussian() * 0.01, this.random.nextGaussian() * 0.01, this.random.nextGaussian() * 0.01))
                        .addData(new ParticleMetaData(20, false, 0))
                        .add(this.level(), this.getX(this.random.nextGaussian()), this.getY(this.random.nextGaussian()), this.getZ(this.random.nextGaussian()));
            }
        }
    }

    @Override
    protected void tickInGround() {
        super.tickInGround();
        if (!this.level().isClientSide() && this.ticksInGround > 40) {
            if (!this.despawning())
                this.entityData.set(DESPAWN, true);
        }
    }

    @Override
    protected void resetInGround() {
        this.entityData.set(DESPAWN, true);
    }

    @Override
    public void moveEntity() {
        if (this.inGround)
            return;
        super.moveEntity();
    }

    public boolean despawning() {
        return this.entityData.get(DESPAWN);
    }

    public float despawnProgress() {
        return Math.min(1, this.despawnTimer / 40f);
    }

    public float preparationState(float partialTick) {
        if (!this.preparing())
            return 1;
        return Mth.clamp((this.preparationTick + partialTick) / this.entityData.get(SHOOT_TIME), 0, 1);
    }

    private void updatePreparation() {
        this.preparationTick++;
        Vec3 motion = this.getDeltaMovement();
        double f = Math.sqrt(horizontalMag(motion));
        this.setYRot(this.updateRotation(this.yRotO, (float) (Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG)));
        this.setXRot(this.updateRotation(this.xRotO, (float) (Mth.atan2(motion.y, f) * Mth.RAD_TO_DEG)));

        if (this.level().isClientSide) {
            AdvancedParticleContainer.make(FateParticles.LIGHT.get())
                    .addData(new ColorData(this.getWeaponType().particleColor, Optional.empty(), 0))
                    .addData(new ScaleData(0.15f))
                    .addData(new MotionData(this.random.nextGaussian() * 0.01, this.random.nextGaussian() * 0.01, this.random.nextGaussian() * 0.01))
                    .addData(new ParticleMetaData(20, false, 0))
                    .add(this.level(), this.getX(), this.getY(), this.getZ());
        } else {
            if (this.tickCount == 1)
                this.playSound(FateSounds.BABYLON_SPAWN.get(), 0.7f, (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 0.9f);
            if (this.preparing() && this.preparationTick >= this.entityData.get(SHOOT_TIME)) {
                this.entityData.set(PREPARING, false);
                Entity thrower = this.getOwner();
                if (thrower instanceof Player) {
                    HitResult hit = HitResultUtils.entityRayTrace(thrower, 64, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, false, false, null);
                    this.shootAtPosition(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, SPEED, 3);
                } else if (this.target != null) {
                    Vec3 target = this.target.apply(this).asVec(this.position());
                    this.shootAtPosition(target.x(), target.y(), target.z(), SPEED, 2);
                } else if (this.getOwner() instanceof LivingEntity living) {
                    Vec3 dir = living.calculateViewVector(15, living.getViewYRot(1));
                    this.shoot(dir.x(), dir.y(), dir.z(), SPEED, 2);
                } else {
                    this.discard();
                }
                this.playSound(FateSounds.WEAPON_FIRE.get(), 0.8f, (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.5f);
            }
        }
    }

    @Override
    public void shootAtEntity(Entity target, float velocity, float inaccuracy, boolean ignoreGravity) {
        Vec3 targetPos = EntityUtils.getStraightProjectileTarget(this.position(), target).add(target.getDeltaMovement().scale(2));
        this.shootAtPosition(targetPos.x(), targetPos.y(), targetPos.z(), velocity, inaccuracy, ignoreGravity);
    }

    private float updateRotation(float prev, float current) {
        while (current - prev < -180.0F)
            prev -= 360.0F;
        while (current - prev >= 180.0F)
            prev += 360.0F;
        return Mth.lerp(0.2F, prev, current);
    }

    @Override
    protected float getGravityVelocity() {
        return 0;
    }

    @Override
    protected float motionReduction(boolean inWater) {
        return 1;
    }

    @Override
    protected boolean entityRayTraceHit(EntityHitResult result) {
        DamageSource source = FateDamageTypes.indirect(FateDamageTypes.WEAPON_PROJECTILE, this, this.getOwner());
        float damage = Utils.itemBasedProjectileDamage(this.getOwner(), this, source, this.getWeapon(), result.getEntity(), 0.5f);
        boolean res = Utils.runWithInvulTimer(this.getOwner(), result.getEntity(),
                e -> e.hurt(source, damage * this.damageMultiplier), 2);
        if (res) {
            if (result.getEntity() instanceof LivingEntity entity) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40));
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, result.getEntity(), source);
            }
        }
        this.discard();
        return true;
    }

    @Override
    protected void onBlockHit(BlockHitResult result) {
        Vec3 vec3 = result.getLocation().subtract(this.getX(), this.getY(), this.getZ());
        this.setDeltaMovement(vec3);
        Vec3 vec32 = vec3.normalize().scale(0.2);
        this.setPosRaw(result.getLocation().x() - vec32.x, result.getLocation().y() - vec32.y, result.getLocation().z() - vec32.z);
        this.setInGround(result.getBlockPos());
    }

    @Override
    public void setInGround(BlockPos pos) {
        super.setInGround(pos);
        this.inGround = true;
        if (!this.level().isClientSide) {
            this.entityData.set(GROUND, this.inGround ? pos : BlockPos.ZERO);
        }
    }

    public ItemStack getWeapon() {
        return this.entityData.get(WEAPON_TYPE);
    }

    public void setWeapon(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.entityData.set(WEAPON_TYPE, stack);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.put("Weapon", ItemStack.CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), this.getWeapon()).getOrThrow());
        compound.putBoolean("Preparing", this.preparing());
        compound.putInt("ProjectileType", this.type.ordinal());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setWeapon(ItemStack.CODEC.parse(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), compound.get("Weapon")).getOrThrow());
        this.entityData.set(PREPARING, compound.getBoolean("Preparing"));
        this.setType(Type.values()[compound.getInt("ProjectileType")]);
    }

    public static void spawnWeapons(LivingEntity thrower, @Nullable LivingEntity target, int amount, int range, Type type) {
        WeaponProjectileSpawner spawner = new WeaponProjectileSpawner(thrower.level(), thrower)
                .batch(3, 2)
                .positions(Utils.randomSidedPositions(thrower, amount, range, false)
                        .stream().map(p -> Pair.<Vec3, Supplier<Vec3>>of(p.add(0, thrower.getBbHeight() * 0.5, 0),
                                () -> Vec3.directionFromRotation(0, thrower.getViewYRot(1)))).toList(), false)
                .setProjectileType(type)
                .setTarget(target);
        thrower.level().addFreshEntity(spawner);
    }

    public static void spawnWeaponsInFront(LivingEntity thrower, @Nullable LivingEntity target, Type type) {
        Vec3 hor = thrower.calculateViewVector(0, thrower.getViewYRot(1) - 90);
        List<Vec3> pos = new ArrayList<>();
        for (double x = -4; x < 4; x += 0.5) {
            for (double y = 0; y < 3; y += 0.5) {
                pos.add(hor.scale(x).add(0, y, 0));
            }
        }
        Vec3 look = thrower.calculateViewVector(0, thrower.getViewYRot(1));
        WeaponProjectileSpawner spawner = new WeaponProjectileSpawner(thrower.level(), thrower)
                .batch(3, 2)
                .positions(pos
                        .stream().map(p -> Pair.<Vec3, Supplier<Vec3>>of(p.add(look.x(), thrower.getBbHeight() * 0.5, look.z()),
                                () -> Vec3.directionFromRotation(0, thrower.getViewYRot(1)))).toList(), true)
                .setProjectileType(type)
                .setTarget(target)
                .maxTicks(20);
        thrower.level().addFreshEntity(spawner);
    }

    public static void spawnWeaponsAround(LivingEntity thrower, @Nullable LivingEntity target, int amount, int range, Type type) {
        Vec3 targetPos = target == null ? thrower.position().add(thrower.calculateViewVector(0, thrower.getViewYRot(1)).scale(9)) : target.position();
        int targetSize = target == null ? 3 : Math.max(Mth.ceil(target.getBbHeight()), Mth.ceil(target.getBbWidth()));
        range = Math.max(targetSize + 3, range);
        List<Pair<Float, Float>> angles = new ArrayList<>(amount);
        for (int i = 0; i < amount; i++) {
            float yRot = thrower.getRandom().nextFloat() * 360;
            float xRot = thrower.getRandom().nextFloat() * 70 + 20;
            int retry = 0;
            while (true) {
                float greatDist = Float.MAX_VALUE;
                for (Pair<Float, Float> p : angles) {
                    if (p != null) {
                        float d = greatCircDist(yRot, xRot, p.getFirst(), p.getSecond());
                        if (d < greatDist) {
                            greatDist = d;
                        }
                    }
                }
                if (greatDist * range > 2) {
                    angles.add(Pair.of(yRot, xRot));
                    break;
                }
                if (++retry > 10)
                    break;
            }
        }
        int spawnRange = range;
        WeaponProjectileSpawner spawner = new WeaponProjectileSpawner(thrower.level(), thrower)
                .batch(3, 2)
                .positions(angles
                        .stream().map(p -> {
                            Vec3 dir = Vec3.directionFromRotation(-p.getSecond(), p.getFirst());
                            return Pair.<Vec3, Supplier<Vec3>>of(
                                    dir.scale(spawnRange),
                                    () -> dir.scale(-1));
                        }).toList(), false)
                .setProjectileType(type)
                .setTarget(target)
                .fixedPosition();
        spawner.setPos(targetPos);
        thrower.level().addFreshEntity(spawner);
    }

    public static Function<WeaponProjectile, TargetPosition> forTarget(LivingEntity target) {
        return projectile -> {
            // Roughly predict position
            double distSqr = target.position().subtract(projectile.position()).length();
            double time = distSqr / SPEED;
            Vec3 pos = target.position().add(target.getDeltaMovement().scale(time));
            return new TargetPosition(pos, pos.y(), pos.y() + target.getBbHeight());
        };
    }

    private static float greatCircDist(float yRot1, float xRot1, float yRot2, float xRot2) {
        return (float) Math.acos(Mth.sin(xRot1) * Mth.sin(xRot2) + Mth.cos(xRot1) * Mth.cos(xRot2) * Mth.cos(Mth.abs(yRot1 - yRot2)));
    }

    public enum Type {

        BABYLON(new Vector4f(235 / 255F, 235 / 255F, 0 / 255F, 1),
                new Vector4f(234 / 255f, 165 / 255f, 37 / 255f, 0.7f), TrailInfo.builder(new ParticlePositionProvider.ParticlePositionData(0))
                .setColor(228 / 255f, 195 / 255f, 60 / 255f, 0.7f)
                .setColor2(246 / 255f, 220 / 255f, 116 / 255f, 0.3f)
                .setWidth(0.07f)
                .setWidth2(0.005f)
                .setInterpolation(1)
                .build()),
        UBW(new Vector4f(45 / 255F, 88 / 255F, 190 / 255F, 1),
                new Vector4f(22 / 255f, 39 / 255f, 139 / 255f, 0.7f), TrailInfo.builder(new ParticlePositionProvider.ParticlePositionData(0))
                .setColor(20 / 255f, 41 / 255f, 168 / 255f, 0.7f)
                .setColor2(42 / 255f, 63 / 255f, 185 / 255f, 0.3f)
                .setWidth(0.07f)
                .setWidth2(0.005f)
                .setInterpolation(1)
                .build());

        public final Vector4f particleColor, mainColor;

        public final TrailInfo trail;

        Type(Vector4f particleColor, Vector4f mainColor, TrailInfo trail) {
            this.particleColor = particleColor;
            this.mainColor = mainColor;
            this.trail = trail;
        }
    }
}
