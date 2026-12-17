package io.github.flemmli97.fateubw.common.config;

import com.google.common.collect.Lists;
import io.github.flemmli97.fateubw.common.config.value.ExpressionConfig;
import io.github.flemmli97.fateubw.common.config.value.PotionEffectsConfig;
import io.github.flemmli97.fateubw.common.config.value.weapons.WeaponListFilterConfig;
import io.github.flemmli97.fateubw.common.registry.FateEntities;
import io.github.flemmli97.fateubw.common.registry.FateItems;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

public class CommonConfig {

    public static int minPlayer = 1;
    public static int maxPlayer = 7;
    public static int grailWarCooldown = 5;
    public static int joinTime = 2400;
    public static boolean allowDuplicateServant;
    public static boolean allowDuplicateClass;
    public static boolean fillMissingSlots = true;
    public static int maxServantCircle = 1;
    public static int servantMinSpawnDelay = 3000;
    public static int servantMaxSpawnDelay = 6000;
    public static double classArtifactMultiplier = 2;
    public static double servantArtifactMultiplier = 2;
    public static List<String> notifyBlacklist = Lists.newArrayList(FateEntities.HASSAN_ASSASSIN.getID().toString());
    public static boolean notificationWhitelist;
    public static boolean notifyAll = true;

    public static double realityMarbleOverride = 1;
    public static double realityMarbleSize = 128;
    public static boolean punishTeleport = true;
    public static PotionEffectsConfig npBoostEffect = new PotionEffectsConfig(
            List.of(new PotionEffectsConfig.EffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 2),
                    new PotionEffectsConfig.EffectInstance(MobEffects.REGENERATION, 6000, 1),
                    new PotionEffectsConfig.EffectInstance(MobEffects.DAMAGE_BOOST, 6000, 2),
                    new PotionEffectsConfig.EffectInstance(MobEffects.MOVEMENT_SPEED, 6000, 2))
    );
    public static boolean npBypassCharge = true;

    public static ExpressionConfig effectiveArmor = new ExpressionConfig("max(armor - damage / (2 + armor_toughness / 4), armor * 0.2)");
    public static ExpressionConfig armorReduction = new ExpressionConfig("effective_armor > 20 ? 1 - exp(-(ln(5)/20) * effective_armor) : effective_armor / 25");
    public static ExpressionConfig projectileReduction = new ExpressionConfig("1 - exp(-0.05 * projectile_protection * 0.33)");
    public static ExpressionConfig magicReduction = new ExpressionConfig("1 - exp(-0.05 * magic_protection)");

    // Misc
    public static float babylonScale = 1.5f;
    public static WeaponListFilterConfig weaponProjectiles = new WeaponListFilterConfig(FateItems.ENUMAELISH.getID().toString(), "runecraftory");
    public static float eaDamage = 15;
    public static float excaliburDamage = 15;
    public static float caladBolgDmg = 20;
    public static float ubwScale = 0.9f;
    public static float magicBeam = 5;
    public static float gaeBolgDmg = 25;
    public static PotionEffectsConfig gaeBolgEffect = new PotionEffectsConfig(
            List.of(new PotionEffectsConfig.EffectInstance(MobEffects.WITHER, 600, 3),
                    new PotionEffectsConfig.EffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 7),
                    new PotionEffectsConfig.EffectInstance(MobEffects.WEAKNESS, 300, 2))
    );
    public static int petrificationDuration = 600;
    public static int ruleBreakerDuration = 2400;
    public static float aestusDomusDamage = 14;

    public static int excaliburMana = 70;
    public static int eaMana = 70;
    public static int archerBowMana = 3;
    public static int caladbolgMana = 40;
    public static int gaeBolgMana = 25;
    public static int grimoireMana = 30;
    public static int chainMana = 0;
    public static int daggerThrowMana = 5;
    public static int staffMana = 10;

    public static boolean debugAttack = false;
}
