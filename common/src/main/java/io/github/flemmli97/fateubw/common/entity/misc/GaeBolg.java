package io.github.flemmli97.fateubw.common.entity.misc;

import io.github.flemmli97.fateubw.common.config.CommonConfig;
import io.github.flemmli97.fateubw.common.entity.servant.Cuchulainn;
import io.github.flemmli97.fateubw.common.entity.utils.EntityTrailHandler;
import io.github.flemmli97.fateubw.common.network.S2CScreenShake;
import io.github.flemmli97.fateubw.common.particles.StaticFacingParticleData;
import io.github.flemmli97.fateubw.common.particles.trail.TrailInfo;
import io.github.flemmli97.fateubw.common.particles.trail.provider.ParticlePositionProvider;
import io.github.flemmli97.fateubw.common.registry.FateDamageTypes;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import io.github.flemmli97.fateubw.common.registry.FateParticles;
import io.github.flemmli97.fateubw.common.registry.FateSounds;
import io.github.flemmli97.fateubw.common.utils.Utils;
import io.github.flemmli97.tenshilib.common.particle.AdvancedParticleContainer;
import io.github.flemmli97.tenshilib.common.particle.data.ColorData;
import io.github.flemmli97.tenshilib.common.particle.data.ParticleMetaData;
import io.github.flemmli97.tenshilib.common.particle.data.ScaleData;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GaeBolg extends BaseProjectile {

    public static final double RADIUS = 7;

    private static final TrailInfo INFO = TrailInfo.builder(new ParticlePositionProvider.ParticlePositionData(0))
            .setColor(121 / 255f, 15 / 255f, 15 / 255f, 0.5f)
            .setColor2(121 / 255f, 15 / 255f, 15 / 255f, 0.3f)
            .setWidth(0.15f)
            .setWidth2(0.005f)
            .setInterpolation(1)
            .build();

    private Entity target;
    private final EntityTrailHandler trailHandler = new EntityTrailHandler(this, 8).setInfo(INFO);

    public GaeBolg(EntityType<? extends GaeBolg> type, Level level) {
        super(type, level);
    }

    public GaeBolg(Level level, LivingEntity shooter) {
        super(FateEntities.GAEBOLG.get(), level, shooter);
    }

    @Override
    public int livingTickMax() {
        return 80;
    }

    public void setTarget(Entity target) {
        this.target = target;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.target != null) {
                Vec3 dist = this.target.position().add(0, this.target.getBbHeight() * 0.5, 0).subtract(this.position());
                int changeFreq = dist.lengthSqr() > 36 ? 6 : dist.lengthSqr() > 9 ? 4 : 2;
                if (this.tickCount % changeFreq == 0) {
                    this.homeTarget(dist);
                }
            }
            if (this.tickCount < 10 && this.tickCount % 3 == 1) {
                AdvancedParticleContainer.make(new StaticFacingParticleData(FateParticles.RING.get(), -this.getViewYRot(1), -this.getViewXRot(1)))
                        .addData(new ColorData(120 / 255f, 5 / 255f, 5 / 255f))
                        .addData(new ScaleData(0.1f, 1.5f, 4))
                        .addData(new ParticleMetaData(10, false, 0))
                        .add(this.level(), this.getX(), this.getEyeY(), this.getZ());
            }
        }
    }

    protected void homeTarget(Vec3 dist) {
        Vec3 delta = this.getDeltaMovement();
        Vec3 motion = dist.normalize().scale(delta.length());
        this.setDeltaMovement(motion);
        double f = Math.sqrt(horizontalMag(motion));
        this.setYRot((float) (Mth.atan2(motion.x, motion.z) * (double) (180F / (float) Math.PI)));
        this.setXRot((float) (Mth.atan2(motion.y, f) * (double) (180F / (float) Math.PI)));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    @Override
    protected float motionReduction(boolean inWater) {
        return 1;
    }

    @Override
    public void moveEntity() {
        if (this.level().isClientSide) {
            // Do client side detection too for block bounce
            this.doCollision();
        }
        super.moveEntity();
    }

    @Override
    protected boolean entityRayTraceHit(EntityHitResult res) {
        if (this.target != null && res.getEntity() != this.target)
            return false;
        this.doHit(res.getLocation().x, res.getLocation().y, res.getLocation().z, res.getEntity());
        return true;
    }

    @Override
    protected void onBlockHit(BlockHitResult hit) {
        if (this.tickCount < 40) {
            Vec3 newMot;
            Vec3 mot = this.getDeltaMovement();
            Direction dir = hit.getDirection();
            switch (dir) {
                case DOWN, UP -> newMot = new Vec3(mot.x(), -mot.y(), mot.z());
                case WEST, EAST -> newMot = new Vec3(-mot.x(), mot.y(), mot.z());
                default -> newMot = new Vec3(mot.x(), mot.y(), -mot.z());
            }
            this.setPos(hit.getLocation().add(dir.getStepX() * 0.5, dir.getStepY() * 0.5, dir.getStepZ() * 0.5));
            this.setDeltaMovement(newMot);
            return;
        }
        if (!this.level().isClientSide)
            this.doHit(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, null);
    }

    private void doHit(double x, double y, double z, @Nullable Entity hit) {
        this.doHitTarget(hit);
        this.level().playSound(null, x, y, z, FateSounds.GAE_BOLG_IMPACT.get(), this.getSoundSource(), 2, 1);
        this.discard();
        S2CScreenShake.sendAround(this, 20, 30, 1.5f);
    }

    protected void doHitTarget(@Nullable Entity hit) {
        float dmg = Utils.magicDamage(this.getOwner()) + CommonConfig.gaeBolgDmg;
        if (hit != null) {
            float health = hit instanceof LivingEntity living ? living.getMaxHealth() : 0;
            hit.hurt(FateDamageTypes.indirect(FateDamageTypes.GAE_BOLG, this, this.getOwner()),
                    Utils.randomizeDamage(this.getRandom(), dmg + health * 0.15f));
            if (hit instanceof LivingEntity living && (!(hit instanceof Player player) || !player.getAbilities().invulnerable)) {
                for (MobEffectInstance effect : CommonConfig.gaeBolgEffect.potions()) {
                    living.addEffect(effect);
                }
            }
        }
        Vec3 pos = hit != null ? hit.position() : this.position();
        List<Entity> list = this.level().getEntities(this, new AABB(-RADIUS, -RADIUS, -RADIUS, RADIUS, RADIUS, RADIUS).move(pos));
        final double RAD_SQR = RADIUS * RADIUS;
        for (Entity e : list) {
            double dist;
            if ((dist = e.distanceToSqr(this)) > RAD_SQR || (e != hit && !this.canHit(e)))
                continue;
            float health = hit instanceof LivingEntity living ? living.getMaxHealth() : 0;
            float dmgPerc = (float) Mth.clamp(1 - (dist / RAD_SQR * 0.8), 0.3f, 1);
            e.hurt(FateDamageTypes.indirect(FateDamageTypes.CALADBOLG, this, this.getOwner()),
                    Utils.randomizeDamage(this.getRandom(), (dmg + health * 0.15f) * dmgPerc));
        }
        if (this.level() instanceof ServerLevel) {
            AdvancedParticleContainer.make(FateParticles.SPHERE_CLOUD.get())
                    .addData(new ScaleData(0, (float) RADIUS, 4))
                    .addData(new ColorData(111 / 255f, 3 / 255f, 3 / 255f, 0.7f))
                    .addData(new ParticleMetaData(30, false, 0))
                    .add(this.level(), null, this.getX(), this.getY(0.5), this.getZ(), true);
        }
    }

    @Override
    public void remove(RemovalReason removalReason) {
        if (!this.level().isClientSide) {
            if (this.getOwner() instanceof Player player) {
                if (!player.isCreative()) {
                    ItemEntity gaeBolg = new ItemEntity(this.level(), this.getOwner().getX(), this.getOwner().getY(), this.getOwner().getZ(), new ItemStack(FateItems.GAEBOLG.get()));
                    gaeBolg.setPickUpDelay(0);
                    player.level().addFreshEntity(gaeBolg);
                    player.playSound(SoundEvents.ITEM_PICKUP, 0.8f, 1);
                }
            } else if (this.getOwner() instanceof Cuchulainn) {
                ((Cuchulainn) this.getOwner()).retrieveGaeBolg();
            }
        }
        super.remove(removalReason);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.01F;
    }
}