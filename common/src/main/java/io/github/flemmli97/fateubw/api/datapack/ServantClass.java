package io.github.flemmli97.fateubw.api.datapack;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.flemmli97.fateubw.api.entity.ServantLike;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

public record ServantClass(Map<ResourceLocation, Double> damageBonus) {

    public static final Codec<ServantClass> CODEC = RecordCodecBuilder.create((instance) ->
            instance.group(Codec.unboundedMap(ResourceLocation.CODEC, Codec.DOUBLE).fieldOf("damage_bonus").forGetter(ServantClass::damageBonus)
            ).apply(instance, ServantClass::new));

    public static final ServantClass DEFAULT = new ServantClass(Map.of());

    public static ServantClass from(Set<ResourceLocation> strong, Set<ResourceLocation> weak) {
        ImmutableMap.Builder<ResourceLocation, Double> damageBonus = ImmutableMap.builder();
        for (ResourceLocation res : strong) {
            damageBonus.put(res, 1.25);
        }
        for (ResourceLocation res : weak) {
            damageBonus.put(res, 0.75);
        }
        return new ServantClass(damageBonus.build());
    }

    public double damageBonusAgainst(ServantLike<?> target) {
        return this.damageBonus().getOrDefault(target.props().servantClass(), 0d);
    }
}
