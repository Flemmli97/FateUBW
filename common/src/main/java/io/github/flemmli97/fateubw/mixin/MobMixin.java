package io.github.flemmli97.fateubw.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.flemmli97.fateubw.mixinhelper.InteractableMobExt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public class MobMixin {

    @WrapOperation(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;isAlive()Z"))
    private boolean onCheckAlive(Mob instance, Operation<Boolean> original, Player player) {
        if (instance instanceof InteractableMobExt ext && ext.canStillInteract(player)) {
            return true;
        }
        return original.call(instance);
    }
}
