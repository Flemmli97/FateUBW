package io.github.flemmli97.fateubw.common.effects;

import io.github.flemmli97.fateubw.Fate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class GaeBolgCurse extends MobEffect {

    public static final ResourceLocation MODIFIER = Fate.modRes("gae_bolg_curse");

    public GaeBolgCurse() {
        super(MobEffectCategory.HARMFUL, 0x910606);
        this.addAttributeModifier(Attributes.MAX_HEALTH, MODIFIER, -0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, MODIFIER, -1, AttributeModifier.Operation.ADD_VALUE);
    }
}
