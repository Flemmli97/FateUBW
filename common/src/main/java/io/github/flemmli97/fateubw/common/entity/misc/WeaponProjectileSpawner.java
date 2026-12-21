package io.github.flemmli97.fateubw.common.entity.misc;

import com.mojang.datafixers.util.Pair;
import io.github.flemmli97.fateubw.common.config.value.weapons.WeaponList;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class WeaponProjectileSpawner extends Entity implements OwnableEntity {

    @Nullable
    private UUID ownerUUID;
    private LivingEntity caster, target;
    protected float damageMultiplier = 1;
    protected int ticksExisted;
    protected int maxLivingTicks = 40;

    // Since this is a shortlived entity these values are not serialized.
    // Does mean that a reload will stop this entity from working
    private boolean fixedPosition;
    private WeaponProjectile.Type projectileType = WeaponProjectile.Type.BABYLON;
    private PositionRotationProvider provider;
    private int batch = 4, batchDelay = 2;
    protected Vec3 offset;
    protected float lockedYaw, lockedPitch;

    private final Map<WeaponProjectile, Pair<Vec3, Supplier<Vec3>>> spawnTracker = new HashMap<>();

    public WeaponProjectileSpawner(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public WeaponProjectileSpawner(Level level, LivingEntity caster) {
        super(FateEntities.WEAPON_PROJECTILE_SPAWNER.get(), level);
        this.setPos(caster.getX(), caster.getY(), caster.getZ());
        this.caster = caster;
        this.ownerUUID = caster.getUUID();

    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public WeaponProjectileSpawner fixedPosition() {
        this.fixedPosition = true;
        return this;
    }

    public WeaponProjectileSpawner setProjectileType(WeaponProjectile.Type projectileType) {
        this.projectileType = projectileType;
        return this;
    }

    public WeaponProjectileSpawner maxTicks(int maxLivingTicks) {
        this.maxLivingTicks = maxLivingTicks;
        return this;
    }

    public WeaponProjectileSpawner batch(int batch, int delay) {
        this.batch = batch;
        this.batchDelay = delay;
        return this;
    }

    public WeaponProjectileSpawner positions(List<Pair<Vec3, Supplier<Vec3>>> positions, boolean reuse) {
        this.provider = new PositionRotationProvider(new ArrayList<>(positions), reuse);
        return this;
    }

    public WeaponProjectileSpawner setTarget(LivingEntity target) {
        this.target = target;
        return this;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    public int getMaxLivingTicks() {
        return this.maxLivingTicks;
    }

    @Override
    public void tick() {
        super.tick();
        this.ticksExisted++;
        if (this.getOwner() != null && !this.fixedPosition) {
            if (this.offset == null) {
                this.offset = this.getOwner().position().subtract(this.position());
                this.lockedPitch = this.getXRot();
                this.lockedYaw = this.getYRot();
            }
            this.setPos(this.getOwner().position().add(this.offset));
            this.setXRot(this.lockedPitch);
            this.setYRot(this.lockedYaw);
        }
        if (!this.level().isClientSide) {
            if (this.ticksExisted >= this.getMaxLivingTicks() || this.provider == null || (!this.provider.reuse() && this.provider.positions().isEmpty())) {
                this.discard();
                return;
            }
            if (this.getOwner() != null && this.getOwner().isAlive()) {
                this.summonProjectiles();
            }
            List<WeaponProjectile> toRemove = new ArrayList<>();
            this.spawnTracker.forEach((weapon, val) -> {
                if (!weapon.preparing()) {
                    toRemove.add(weapon);
                    this.provider.markAsFree(val);
                }
            });
            toRemove.forEach(this.spawnTracker::remove);
        }
    }

    protected void summonProjectiles() {
        if (this.provider == null || this.ticksExisted % this.batchDelay != 0)
            return;
        Pair<Vec3, Supplier<Vec3>> val;
        int amount = 0;
        while ((val = this.provider.getRelative(this.getRandom())) != null) {
            amount++;
            WeaponProjectile weapon = new WeaponProjectile(this.level(), this.getOwner(), this.target != null ? WeaponProjectile.forTarget(this.target) : null);
            if (this.provider.reuse() && this.batchDelay <= 6) {
                weapon.shootIn(12);
            }
            weapon.setType(this.projectileType);
            // Initial rotation is based of the delta. don't want to dig into where its exactly handled so this will do
            Vec3 offset = val.getFirst();
            weapon.setPos(this.position().x() + offset.x(), this.position().y() + offset.y(), this.position().z() + offset.z());
            Vec3 dir = val.getSecond().get();
            weapon.shoot(dir.x(), dir.y(), dir.z(), 0.02F, 0);
            weapon.setWeapon(WeaponList.getRandomWeapon(this.getOwner()));
            weapon.level().addFreshEntity(weapon);
            this.spawnTracker.put(weapon, val);
            if (amount > this.batch) {
                return;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        this.caster = this.getOwner();
        this.damageMultiplier = compound.getFloat("DamageMultiplier");
        this.ticksExisted = compound.getInt("TicksExisted");
        this.maxLivingTicks = compound.getInt("MaxLivingTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        compound.putFloat("DamageMultiplier", this.damageMultiplier);
        compound.putInt("TicksExisted", this.ticksExisted);
        compound.putInt("MaxLivingTicks", this.maxLivingTicks);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        Entity owner = this.getOwner();
        return new ClientboundAddEntityPacket(this, entity, owner == null ? 0 : owner.getId());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        Entity entity = this.level().getEntity(packet.getData());
        if (entity instanceof LivingEntity livingEntity) {
            this.setOwner(livingEntity);
        }
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Nullable
    @Override
    public LivingEntity getOwner() {
        if (this.caster != null && !this.caster.isRemoved()) {
            return this.caster;
        } else if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            Entity e = serverLevel.getEntity(this.ownerUUID);
            if (e instanceof LivingEntity livingEntity) {
                this.caster = livingEntity;
            }
            return this.caster;
        } else {
            return null;
        }
    }

    public void setOwner(@Nullable LivingEntity entity) {
        if (entity != null) {
            this.ownerUUID = entity.getUUID();
            this.caster = entity;
        }
    }

    public record PositionRotationProvider(List<Pair<Vec3, Supplier<Vec3>>> positions, boolean reuse) {

        public Pair<Vec3, Supplier<Vec3>> getRelative(RandomSource random) {
            if (this.positions().isEmpty())
                return null;
            int rand = random.nextInt(this.positions().size());
            return this.positions().remove(rand);
        }

        public void markAsFree(Pair<Vec3, Supplier<Vec3>> vec) {
            if (this.reuse()) {
                this.positions().add(vec);
            }
        }
    }
}
