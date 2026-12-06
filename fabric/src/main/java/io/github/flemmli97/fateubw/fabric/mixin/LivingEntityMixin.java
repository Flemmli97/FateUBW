package io.github.flemmli97.fateubw.fabric.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import io.github.flemmli97.fateubw.common.event.EventCalls;
import io.github.flemmli97.fateubw.common.items.SwingItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    public abstract ItemStack getItemInHand(InteractionHand hand);

    @Inject(method = "hurt", at = @At(value = "HEAD"), cancellable = true)
    private void onAttacked(DamageSource damageSrc, float damageAmount, CallbackInfoReturnable<Boolean> info, @Share("fate_damage_mod") LocalFloatRef damage) {
        damage.set(damageAmount);
        if (EventCalls.onHurt((LivingEntity) (Object) this, damageSrc, damageAmount, damage::set))
            info.setReturnValue(false);
    }

    @ModifyVariable(method = "hurt", at = @At(value = "HEAD"), argsOnly = true)
    private float onAttackedDamage(float damage, @Share("fate_damage_mod") LocalFloatRef damageRef) {
        return damageRef.get();
    }

    @ModifyVariable(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"), argsOnly = true)
    private float hurt(float origin, DamageSource source) {
        return EventCalls.damageCalculation((LivingEntity) (Object) this, source, origin);
    }

    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;gameEvent(Lnet/minecraft/core/Holder;)V"))
    private void hurtPost(DamageSource source, float amount, CallbackInfo info) {
        EventCalls.damagePost((LivingEntity) (Object) this, source, amount);
    }

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void onHeal(float heal, CallbackInfo info) {
        if (!EventCalls.canHeal((LivingEntity) (Object) this))
            info.cancel();
    }

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"))
    private void onSwing(InteractionHand hand, boolean updateSelf, CallbackInfo info) {
        ItemStack stack = this.getItemInHand(hand);
        if (!stack.isEmpty() && stack.getItem() instanceof SwingItem swing) {
            swing.onEntitySwing(stack, (LivingEntity) (Object) this, hand);
        }
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void onAddEffect(MobEffectInstance effectInstance, Entity entity, CallbackInfoReturnable<Boolean> info) {
        if (EventCalls.preventEffectApply((LivingEntity) (Object) this, effectInstance)) {
            info.setReturnValue(false);
        }
    }
}
