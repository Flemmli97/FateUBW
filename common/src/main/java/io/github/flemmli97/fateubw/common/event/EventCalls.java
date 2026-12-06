package io.github.flemmli97.fateubw.common.event;

import io.github.flemmli97.fateubw.api.entity.ServantLike;
import io.github.flemmli97.fateubw.common.attachment.RealityMarbleConstraint;
import io.github.flemmli97.fateubw.common.config.CommonConfig;
import io.github.flemmli97.fateubw.common.datapack.DatapackHandler;
import io.github.flemmli97.fateubw.common.effects.PetrificationEffect;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.lib.FateTags;
import io.github.flemmli97.fateubw.common.network.S2CPlayerCap;
import io.github.flemmli97.fateubw.common.registry.FateAttachments;
import io.github.flemmli97.fateubw.common.registry.FateAttributes;
import io.github.flemmli97.fateubw.common.registry.FateMobEffects;
import io.github.flemmli97.fateubw.common.utils.ExtendedCombatRules;
import io.github.flemmli97.fateubw.common.world.GrailTeam;
import io.github.flemmli97.fateubw.common.world.TeamHandler;
import io.github.flemmli97.fateubw.common.world.realitymarble.RealityMarbleGroup;
import io.github.flemmli97.fateubw.common.world.realitymarble.RealityMarbleHandler;
import io.github.flemmli97.fateubw.mixin.CombatTrackerAccessor;
import io.github.flemmli97.tenshilib.loader.LoaderNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

public class EventCalls {

    public static void joinWorld(ServerPlayer player) {
        LoaderNetwork.INSTANCE.sendToPlayer(new S2CPlayerCap(FateAttachments.PLAYER_DATA.get().get(player)), player);
        TeamHandler teamHandler = TeamHandler.get(player.getServer());
        List<GrailTeam.ShortTeamInfo> invites = teamHandler.fetchInvitesFor(player);
        if (!invites.isEmpty()) {
            player.sendSystemMessage(Component.translatable("fateubw.chat.team.invite.pending",
                    String.join(",", invites.stream().map(GrailTeam.ShortTeamInfo::name).toList())).withStyle(ChatFormatting.GOLD));
        }
        List<GrailTeam.ShortTeamInfo> requests = teamHandler.fetchRequestsFor(player, teamHandler.getTeamFor(player));
        if (!requests.isEmpty()) {
            player.sendSystemMessage(Component.translatable("fateubw.chat.team.alliance.pending",
                    String.join(",", requests.stream().map(GrailTeam.ShortTeamInfo::name).toList())).withStyle(ChatFormatting.GOLD));
        }
    }

    public static void onLoad(Entity entity) {
        if (entity.level().isClientSide)
            return;
        RealityMarbleHandler.get(entity.getServer()).onEntityLoad(entity);
    }

    public static void tick(Entity entity) {
        if (entity.getServer() != null) {
            RealityMarbleGroup group = RealityMarbleHandler.get(entity.getServer()).getGroupOf(entity);
            if (group != null) {
                RealityMarbleConstraint constraint = FateAttachments.REALITY_MARBLE_CONSTRAINT.get().get(entity);
                constraint.setConstraint(group.targetPosition(), CommonConfig.realityMarbleSize);
                if (!(entity instanceof Player) && !constraint.inside()) {
                    Vec3 towards = entity.position().subtract(group.targetPosition().getX() + 0.5, entity.position().y(), group.targetPosition().getZ() + 0.5).normalize().scale(-1);
                    entity.fallDistance = 0;
                    entity.setDeltaMovement(new Vec3(towards.x(), entity.getDeltaMovement().y(), towards.z()));
                }
            }
        }
    }

    public static void tickLiving(LivingEntity entity) {
        if (entity instanceof ServerPlayer player)
            FateAttachments.PLAYER_DATA.get().get(player).tick();
        if (!entity.level().isClientSide) {
            if (entity.isAlive() && entity.tickCount % 20 == 0) {
                boolean target = entity instanceof Mob mob && mob.getTarget() != null;
                AttributeInstance att = entity.getAttribute(target || ((CombatTrackerAccessor) entity.getCombatTracker()).fateubw$getInCombat() ?
                        FateAttributes.COMBAT_REGEN.asHolder() : FateAttributes.PASSIVE_REGEN.asHolder());
                if (att != null) {
                    entity.heal((float) att.getValue());
                }
                FateAttachments.DAMAGE_CONTAINER.get().get(entity).tick();
            }
        }
    }

    public static boolean canHeal(LivingEntity entity) {
        return !entity.hasEffect(FateMobEffects.GAE_BUIDHE.asHolder());
    }

    public static boolean onHurt(LivingEntity entity, DamageSource damageSource, float damage, Consumer<Float> setDamage) {
        if (damageSource.getEntity() instanceof LivingEntity) {
            MobEffectInstance eff = entity.getEffect(FateMobEffects.PETRIFICATION.asHolder());
            if (eff != null && eff.getAmplifier() >= PetrificationEffect.MAX_PROGRESS) {
                entity.removeEffect(eff.getEffect());
                entity.hurt(damageSource, damage * 2);
                return true;
            }
        }
        if (damageSource.getEntity() instanceof ServantLike<?> servant && entity instanceof ServantLike<?> target) {
            setDamage.accept((float) (damage * DatapackHandler.getServantClasses().get(servant.props().servantClass())
                    .damageBonusAgainst(target)));
        }
        if (damageSource.is(DamageTypeTags.IS_PROJECTILE) && !damageSource.is(DamageTypeTags.BYPASSES_ARMOR)) {
            AttributeInstance att = entity.getAttribute(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder());
            if (att != null && entity.getRandom().nextFloat() < att.getValue()) {
                entity.level().playSound(null, entity.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 1, 1);
                if (damageSource.getDirectEntity() != null)
                    damageSource.getDirectEntity().remove(Entity.RemovalReason.KILLED);
                return true;
            }
        }
        return false;
    }

    public static float damageCalculation(LivingEntity livingEntity, DamageSource damageSrc, float damageAmount) {
        if (damageSrc.is(DamageTypeTags.IS_PROJECTILE))
            damageAmount = ExtendedCombatRules.projectileReduce(livingEntity, damageAmount);
        if (damageSrc.is(FateTags.DamageTypes.IS_MAGIC))
            damageAmount = ExtendedCombatRules.getDamageAfterMagicProtection(livingEntity, damageAmount);
        return damageAmount;
    }

    public static void damagePost(LivingEntity livingEntity, DamageSource damageSrc, float damageAmount) {
        if (damageAmount > 0) {
            if (damageSrc.getEntity() instanceof BaseServant servant && damageSrc.getDirectEntity() != null) {
                if (damageSrc.getEntity() == damageSrc.getDirectEntity() || damageSrc.getDirectEntity().getType().is(FateTags.EntityTypes.MANA_LEECHING_PROJECTILE)) {
                    servant.onManaLeech(damageSrc.getDirectEntity());
                }
            }
            if (damageSrc.getEntity() != null && damageSrc.getEntity() instanceof OwnableEntity ownable
                    && damageSrc.getEntity().getType().is(FateTags.EntityTypes.MANA_LEECHING_SUMMONS)) {
                if (ownable.getOwner() instanceof BaseServant servant) {
                    servant.onManaLeech(damageSrc.getDirectEntity());
                }
            }
        }
    }

    public static boolean preventEffectApply(LivingEntity entity, MobEffectInstance instance) {
        return instance.getEffect().value().getCategory() != MobEffectCategory.HARMFUL && entity.hasEffect(FateMobEffects.RULE_BREAKER.asHolder());
    }
}