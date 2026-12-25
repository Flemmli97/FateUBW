package io.github.flemmli97.fateubw.common.registry;

import io.github.flemmli97.fateubw.Fate;
import io.github.flemmli97.fateubw.api.datapack.AttributeHolderProperties;
import io.github.flemmli97.fateubw.api.datapack.ServantExtraData;
import io.github.flemmli97.fateubw.api.datapack.ServantProperties;
import io.github.flemmli97.fateubw.common.entity.BaseServant;
import io.github.flemmli97.fateubw.common.entity.misc.AestusDomusBeam;
import io.github.flemmli97.fateubw.common.entity.misc.ArcherArrow;
import io.github.flemmli97.fateubw.common.entity.misc.CaladBolg;
import io.github.flemmli97.fateubw.common.entity.misc.ChainDagger;
import io.github.flemmli97.fateubw.common.entity.misc.EnkiduChains;
import io.github.flemmli97.fateubw.common.entity.misc.EnumaElish;
import io.github.flemmli97.fateubw.common.entity.misc.Excalibur;
import io.github.flemmli97.fateubw.common.entity.misc.GaeBolg;
import io.github.flemmli97.fateubw.common.entity.misc.MagicBeam;
import io.github.flemmli97.fateubw.common.entity.misc.MagicBufCircle;
import io.github.flemmli97.fateubw.common.entity.misc.MagicShot;
import io.github.flemmli97.fateubw.common.entity.misc.ProjectileBlockingItemEntity;
import io.github.flemmli97.fateubw.common.entity.misc.ReturningItemProjectile;
import io.github.flemmli97.fateubw.common.entity.misc.SpearProjectile;
import io.github.flemmli97.fateubw.common.entity.misc.StarfishShot;
import io.github.flemmli97.fateubw.common.entity.misc.ThrownGem;
import io.github.flemmli97.fateubw.common.entity.misc.ThrownItemEntity;
import io.github.flemmli97.fateubw.common.entity.misc.WeaponProjectile;
import io.github.flemmli97.fateubw.common.entity.misc.WeaponProjectileSpawner;
import io.github.flemmli97.fateubw.common.entity.servant.Artoria;
import io.github.flemmli97.fateubw.common.entity.servant.Cuchulainn;
import io.github.flemmli97.fateubw.common.entity.servant.Diarmuid;
import io.github.flemmli97.fateubw.common.entity.servant.Emiya;
import io.github.flemmli97.fateubw.common.entity.servant.Gilgamesh;
import io.github.flemmli97.fateubw.common.entity.servant.Gilles;
import io.github.flemmli97.fateubw.common.entity.servant.Hassan;
import io.github.flemmli97.fateubw.common.entity.servant.Heracles;
import io.github.flemmli97.fateubw.common.entity.servant.Iskander;
import io.github.flemmli97.fateubw.common.entity.servant.Medea;
import io.github.flemmli97.fateubw.common.entity.servant.Medusa;
import io.github.flemmli97.fateubw.common.entity.servant.Nero;
import io.github.flemmli97.fateubw.common.entity.servant.Sasaki;
import io.github.flemmli97.fateubw.common.entity.servant.lancelot.Lancelot;
import io.github.flemmli97.fateubw.common.entity.summons.Bucephalos;
import io.github.flemmli97.fateubw.common.entity.summons.GordiusChariot;
import io.github.flemmli97.fateubw.common.entity.summons.GordiusWheel;
import io.github.flemmli97.fateubw.common.entity.summons.HassanClone;
import io.github.flemmli97.fateubw.common.entity.summons.Hoplite;
import io.github.flemmli97.fateubw.common.entity.summons.LesserMonster;
import io.github.flemmli97.fateubw.common.entity.summons.Pegasus;
import io.github.flemmli97.fateubw.common.entity.summons.Tentacle;
import io.github.flemmli97.fateubw.common.items.FateEgg;
import io.github.flemmli97.fateubw.common.lib.BuiltinServantClasses;
import io.github.flemmli97.tenshilib.common.entity.MultiPartEntity;
import io.github.flemmli97.tenshilib.common.item.SpawnEgg;
import io.github.flemmli97.tenshilib.loader.LoaderRegistryAccess;
import io.github.flemmli97.tenshilib.loader.TenshiLibCrossPlat;
import io.github.flemmli97.tenshilib.loader.registry.LoaderRegister;
import io.github.flemmli97.tenshilib.loader.registry.RegistryEntrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FateEntities {

    public static final LoaderRegister<EntityType<?>> ENTITIES = LoaderRegistryAccess.INSTANCE.of(Registries.ENTITY_TYPE, Fate.MODID);

    // Datagen stuff only
    public static final Map<ResourceLocation, ServantProperties.Builder> DEFAULT_SERVANT_PROPERTIES = new HashMap<>();
    public static final Map<ResourceLocation, String> SERVANT_NOBEL_PHANTASM = new HashMap<>();
    public static final Map<ResourceLocation, AttributeHolderProperties.Builder> DEFAULT_ENTITY_PROPERTIES = new HashMap<>();
    public static final List<RegistryEntrySupplier<EntityType<?>, EntityType<?>>> SERVANTS = new ArrayList<>();

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Artoria>> ARTORIA_SABER = regServant("artoria_pendragon_saber", "Excalibur", EntityType.Builder.of(Artoria::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x2b6496, 0xfddb8b,
            new ServantProperties.Builder(BuiltinServantClasses.SABER)
                    .putAttributes(Attributes.MAX_HEALTH, 500).putAttributes(Attributes.ATTACK_DAMAGE, 12)
                    .putAttributes(Attributes.ARMOR, 18).putAttributes(Attributes.ARMOR_TOUGHNESS, 10)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.1f).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 15)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 10).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 10)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.27)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(80)
                    .withConfigData(ServantExtraData.BLOCK_CHANCE));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Nero>> NERO_SABER = regServant("nero_claudius_saber", "Aestus Domus Aurea", EntityType.Builder.of(Nero::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0xc7220a, 0xf3c071,
            new ServantProperties.Builder(BuiltinServantClasses.SABER)
                    .putAttributes(Attributes.MAX_HEALTH, 475).putAttributes(Attributes.ATTACK_DAMAGE, 14)
                    .putAttributes(Attributes.ARMOR, 16).putAttributes(Attributes.ARMOR_TOUGHNESS, 6)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.15f).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 12)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 10).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 8)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.28)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(75));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Cuchulainn>> CU_CHULAINN_LANCER = regServant("cu_chulainn_lancer", "Gae Bolg", EntityType.Builder.of(Cuchulainn::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x143877, 0xa2abad,
            new ServantProperties.Builder(BuiltinServantClasses.LANCER)
                    .putAttributes(Attributes.MAX_HEALTH, 440).putAttributes(Attributes.ATTACK_DAMAGE, 12)
                    .putAttributes(Attributes.ARMOR, 14).putAttributes(Attributes.ARMOR_TOUGHNESS, 5)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.2f).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 17)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 13).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 10)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.26)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .withConfigData(ServantExtraData.BATTLE_CONTINUE_DURATION)
                    .withConfigData(ServantExtraData.GAE_BOL_HEART_PIERCE_MANA)
                    .npCost(50));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Diarmuid>> DIARMUID_LANCER = regServant("diarmuid_ua_duibhne_lancer", "Gae Dearg/Buidhe", EntityType.Builder.of(Diarmuid::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x22494b, 0x37383a,
            new ServantProperties.Builder(BuiltinServantClasses.LANCER)
                    .putAttributes(Attributes.MAX_HEALTH, 480).putAttributes(Attributes.ATTACK_DAMAGE, 10)
                    .putAttributes(Attributes.ARMOR, 16).putAttributes(Attributes.ARMOR_TOUGHNESS, 6)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.2f).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 18)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 10).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 9)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.26)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .withConfigData(ServantExtraData.DIARMUID_UNSEALED_DURATION)
                    .npCost(65));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Emiya>> EMIYA_ARCHER = regServant("emiya_archer", "Unlimited Blade Works", EntityType.Builder.of(Emiya::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x78121e, 0x1f1e1e,
            new ServantProperties.Builder(BuiltinServantClasses.ARCHER)
                    .putAttributes(Attributes.MAX_HEALTH, 450).putAttributes(Attributes.ATTACK_DAMAGE, 9)
                    .putAttributes(Attributes.ARMOR, 16).putAttributes(Attributes.ARMOR_TOUGHNESS, 7)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 17)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 10).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 9)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.27)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .putAttributes(FateAttributes.MANA_LEECH.asHolder(), 0.5f)
                    .npCost(100)
                    .withConfigData(ServantExtraData.CALADBOLG_COOLDOWN)
                    .withConfigData(ServantExtraData.REALITY_MARBLE_DURATION));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Gilgamesh>> GILGAMESH_ARCHER = regServant("gilgamesh_archer", "Gate of Babylon/EA", EntityType.Builder.of(Gilgamesh::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0xf3d47c, 0x554c80,
            new ServantProperties.Builder(BuiltinServantClasses.ARCHER)
                    .putAttributes(Attributes.MAX_HEALTH, 530).putAttributes(Attributes.ATTACK_DAMAGE, 10)
                    .putAttributes(Attributes.ARMOR, 17).putAttributes(Attributes.ARMOR_TOUGHNESS, 10)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 14)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 10).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 15)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.25)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(100));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Medea>> MEDEA_CASTER = regServant("medea_caster", "Rule Breaker", EntityType.Builder.of(Medea::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x6f086b, 0x4a8be5,
            new ServantProperties.Builder(BuiltinServantClasses.CASTER)
                    .putAttributes(Attributes.MAX_HEALTH, 400).putAttributes(Attributes.ATTACK_DAMAGE, 8)
                    .putAttributes(Attributes.ARMOR, 13).putAttributes(Attributes.ARMOR_TOUGHNESS, 7)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 10)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 20).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 18)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.31)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(70)
                    .withConfigData(ServantExtraData.MAGIC_CIRCLE_DURATION)
                    .withConfigData(ServantExtraData.MAGIC_CIRCLE_RANGE));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Gilles>> GILLES_CASTER = regServant("gilles_de_rais_caster", "Prelati's Spellbook", EntityType.Builder.of(Gilles::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x100460, 0x600453,
            new ServantProperties.Builder(BuiltinServantClasses.CASTER)
                    .putAttributes(Attributes.MAX_HEALTH, 444).putAttributes(Attributes.ATTACK_DAMAGE, 5)
                    .putAttributes(Attributes.ARMOR, 17).putAttributes(Attributes.ARMOR_TOUGHNESS, 9)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 12)
                    .putAttributes(FateAttributes.MAGIC_ATTACK.asHolder(), 15).putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 14)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.32)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(80)
                    .withConfigData(ServantExtraData.SUMMONED_MONSTER_DURATION)
                    .withConfigData(ServantExtraData.SUMMONED_MONSTER_MAX)
                    .withConfigData(ServantExtraData.TENTACLE_DAMAGE));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Heracles>> HERACLES_BERSERKER = regServant("heracles_berserker", "God Hand", EntityType.Builder.of(Heracles::new, MobCategory.MISC)
                    .sized(1.4f, 2.6f),
            0x3c1d06, 0x5e3c22,
            new ServantProperties.Builder(BuiltinServantClasses.BERSERKER)
                    .putAttributes(Attributes.MAX_HEALTH, 275).putAttributes(Attributes.ATTACK_DAMAGE, 15)
                    .putAttributes(Attributes.ARMOR, 14).putAttributes(Attributes.ARMOR_TOUGHNESS, 12)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.1).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 8)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 5)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.3)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 0.5).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(0)
                    .withConfigData(ServantExtraData.LIVES));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Lancelot>> LANCELOT_BERSERKER = regServant("lancelot_berserker", "Knight of Owner", EntityType.Builder.of(Lancelot::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x071a33, 0x1d4f94,
            new ServantProperties.Builder(BuiltinServantClasses.BERSERKER)
                    .putAttributes(Attributes.MAX_HEALTH, 550).putAttributes(Attributes.ATTACK_DAMAGE, 15)
                    .putAttributes(Attributes.ARMOR, 12).putAttributes(Attributes.ARMOR_TOUGHNESS, 10)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.1f).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 10)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 7)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.3)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(0)
                    .withConfigData(ServantExtraData.PROJECTILE_REFLECT_CHANCE));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Iskander>> ISKANDER_RIDER = regServant("iskander_rider", "Gordius Bulls", EntityType.Builder.of(Iskander::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 14 / 16d, 0)).sized(0.7f, 2.2f),
            0x8f1b11, 0xefab5a,
            new ServantProperties.Builder(BuiltinServantClasses.RIDER)
                    .putAttributes(Attributes.MAX_HEALTH, 480).putAttributes(Attributes.ATTACK_DAMAGE, 10)
                    .putAttributes(Attributes.ARMOR, 16).putAttributes(Attributes.ARMOR_TOUGHNESS, 10)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 4)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 8)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.28)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .putAttributes(FateAttributes.MANA_LEECH.asHolder(), 0.5f)
                    .npCost(70)
                    .withConfigData(ServantExtraData.MOUNT_SUMMON_COOLDOWN)
                    .withConfigData(ServantExtraData.ARMY_SUMMON_COOLDOWN)
                    .withConfigData(ServantExtraData.MAX_NEARBY_ARMY)
                    .withConfigData(ServantExtraData.STRONG_HOPLITE_CHANCE)
                    .withConfigData(ServantExtraData.REALITY_MARBLE_DURATION));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Medusa>> MEDUSA_RIDER = regServant("medusa_rider", "Bellerophon", EntityType.Builder.of(Medusa::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x000000, 0xf234ea,
            new ServantProperties.Builder(BuiltinServantClasses.RIDER)
                    .putAttributes(Attributes.MAX_HEALTH, 450).putAttributes(Attributes.ATTACK_DAMAGE, 12)
                    .putAttributes(Attributes.ARMOR, 12).putAttributes(Attributes.ARMOR_TOUGHNESS, 6)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 12)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 8)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.36)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(70));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Hassan>> HASSAN_ASSASSIN = regServant("hassan-i-sabbah_assassin", "Delusional Illusion", EntityType.Builder.of(Hassan::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x000000, 0x3a393a,
            new ServantProperties.Builder(BuiltinServantClasses.ASSASSIN)
                    .putAttributes(Attributes.MAX_HEALTH, 430).putAttributes(Attributes.ATTACK_DAMAGE, 13)
                    .putAttributes(Attributes.ARMOR, 12).putAttributes(Attributes.ARMOR_TOUGHNESS, 5)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 14)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 8)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.36)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(40)
                    .withConfigData(ServantExtraData.HASSAN_COPIES));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Sasaki>> SASAKI_ASSASSIN = regServant("sasaki_kojiro_assassin", "Tsubame Gaeshi", EntityType.Builder.of(Sasaki::new, MobCategory.MISC)
                    .vehicleAttachment(new Vec3(0, 12 / 16d, 0)),
            0x4e04c3, 0xa77cec,
            new ServantProperties.Builder(BuiltinServantClasses.ASSASSIN)
                    .putAttributes(Attributes.MAX_HEALTH, 415).putAttributes(Attributes.ATTACK_DAMAGE, 12)
                    .putAttributes(Attributes.ARMOR, 15).putAttributes(Attributes.ARMOR_TOUGHNESS, 7)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 12)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 13)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.33)
                    .putAttributes(FateAttributes.COMBAT_REGEN.asHolder(), 1).putAttributes(FateAttributes.PASSIVE_REGEN.asHolder(), 10)
                    .npCost(30));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Excalibur>> EXCALIBUR = reg("excalibur", EntityType.Builder.<Excalibur>of(Excalibur::new, MobCategory.MISC).sized(0.05F, 0.05F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<GaeBolg>> GAEBOLG = reg("gae_bolg", EntityType.Builder.<GaeBolg>of(GaeBolg::new, MobCategory.MISC).sized(0.25F, 0.25F).updateInterval(1));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<ArcherArrow>> ARCHER_ARROW = reg("archer_arrow", EntityType.Builder.<ArcherArrow>of(ArcherArrow::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<CaladBolg>> CALADBOLG = reg("caladbolg", EntityType.Builder.<CaladBolg>of(CaladBolg::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<WeaponProjectile>> BABYLON = reg("babylon", EntityType.Builder.<WeaponProjectile>of(WeaponProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<EnumaElish>> EA = reg("ea", EntityType.Builder.<EnumaElish>of(EnumaElish::new, MobCategory.MISC).sized(0.05F, 0.05F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<MagicBeam>> MAGIC_BEAM = reg("magic_beam", EntityType.Builder.<MagicBeam>of(MagicBeam::new, MobCategory.MISC).sized(0.05F, 0.05F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<MagicBufCircle>> MEDEA_CIRCLE = reg("medeas_circle", EntityType.Builder.of(MagicBufCircle::new, MobCategory.MISC));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<ThrownItemEntity>> THROWN_ITEM = reg("thrown_item", EntityType.Builder.<ThrownItemEntity>of(ThrownItemEntity::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<ChainDagger>> DAGGER_HOOK = reg("medusas_dagger", EntityType.Builder.<ChainDagger>of(ChainDagger::new, MobCategory.MISC).updateInterval(5).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<ThrownGem>> GEM = reg("thrown_gem", EntityType.Builder.<ThrownGem>of(ThrownGem::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<MagicShot>> MAGIC_SHOT = reg("magic_shot", EntityType.Builder.<MagicShot>of(MagicShot::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Tentacle>> TENTACLE = reg("tentacle", EntityType.Builder.of(Tentacle::new, MobCategory.MISC).sized(0.05F, 0.05F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<StarfishShot>> STARFISH_SHOT = reg("starfish_shot", EntityType.Builder.<StarfishShot>of(StarfishShot::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<EnkiduChains>> ENKIDU_CHAINS = reg("enkidu_chains", EntityType.Builder.<EnkiduChains>of(EnkiduChains::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<AestusDomusBeam>> AESTUS_DOMUS_BEAM = reg("aestus_domus_beam", EntityType.Builder.<AestusDomusBeam>of(AestusDomusBeam::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<ProjectileBlockingItemEntity>> PROJECTILE_BLOCKING_ENTITY = reg("projectile_blocking_entity", EntityType.Builder.<ProjectileBlockingItemEntity>of(ProjectileBlockingItemEntity::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<SpearProjectile>> SPEAR = reg("spear", EntityType.Builder.<SpearProjectile>of(SpearProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<ReturningItemProjectile>> RETURNING_ITEM = reg("returning_item", EntityType.Builder.<ReturningItemProjectile>of(ReturningItemProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<WeaponProjectileSpawner>> WEAPON_PROJECTILE_SPAWNER = reg("weapon_projectile_spawner", EntityType.Builder.<WeaponProjectileSpawner>of(WeaponProjectileSpawner::new, MobCategory.MISC).sized(0.01f, 0.01f).noSummon().clientTrackingRange(4));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<LesserMonster>> LESSER_MONSTER = regWithEgg("starfish_monster", EntityType.Builder.of(LesserMonster::new, MobCategory.MONSTER)
                    .clientTrackingRange(8).sized(0.6f, 1.5f),
            0x171c3f, 0x00ff00,
            new AttributeHolderProperties.Builder()
                    .putAttributes(Attributes.MAX_HEALTH, 40).putAttributes(Attributes.ATTACK_DAMAGE, 11)
                    .putAttributes(Attributes.ARMOR, 10).putAttributes(Attributes.ARMOR_TOUGHNESS, 4)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.27)
                    .putAttributes(Attributes.KNOCKBACK_RESISTANCE, 1));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Bucephalos>> BUCEPHALOS = regWithEgg("bucephalos", EntityType.Builder.of(Bucephalos::new, MobCategory.CREATURE).sized(1.4f, 1.55f),
            0x0a0a0a, 0x951a15,
            new AttributeHolderProperties.Builder()
                    .putAttributes(Attributes.MAX_HEALTH, 60).putAttributes(Attributes.ATTACK_DAMAGE, 15)
                    .putAttributes(Attributes.ARMOR, 8).putAttributes(Attributes.ARMOR_TOUGHNESS, 5)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 8)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 4)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.29));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Hoplite>> HOPLITE = regWithEgg("hoplite", EntityType.Builder.of(Hoplite::new, MobCategory.CREATURE).clientTrackingRange(8),
            0xa26c1d, 0xa51c13,
            new AttributeHolderProperties.Builder()
                    .putAttributes(Attributes.MAX_HEALTH, 50).putAttributes(Attributes.ATTACK_DAMAGE, 10)
                    .putAttributes(Attributes.ARMOR, 8).putAttributes(Attributes.ARMOR_TOUGHNESS, 4)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 5)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 2)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.26)
                    .putAttributes(Attributes.KNOCKBACK_RESISTANCE, 1));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<GordiusWheel>> GORDIUS_WHEEL = regWithEgg("gordius_wheel", EntityType.Builder.of(GordiusWheel::new, MobCategory.CREATURE).sized(2, 1.5f),
            0x28211f, 0x8f1b11,
            new AttributeHolderProperties.Builder()
                    .putAttributes(Attributes.MAX_HEALTH, 100).putAttributes(Attributes.ATTACK_DAMAGE, 15)
                    .putAttributes(Attributes.ARMOR, 12).putAttributes(Attributes.ARMOR_TOUGHNESS, 8)
                    .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 7)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 5)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.27)
                    .putAttributes(Attributes.KNOCKBACK_RESISTANCE, 1));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<HassanClone>> HASSAN_COPY = hassanClone(new AttributeHolderProperties.Builder()
            .putAttributes(Attributes.MAX_HEALTH, 75).putAttributes(Attributes.ATTACK_DAMAGE, 12)
            .putAttributes(Attributes.ARMOR, 11).putAttributes(Attributes.ARMOR_TOUGHNESS, 5)
            .putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 12)
            .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 8)
            .putAttributes(Attributes.MOVEMENT_SPEED, 0.35));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<Pegasus>> PEGASUS = regWithEgg("pegasus", EntityType.Builder.of(Pegasus::new, MobCategory.CREATURE).sized(1.35f, 1.65f),
            0xffffff, 0xdde0e1,
            new AttributeHolderProperties.Builder()
                    .putAttributes(Attributes.MAX_HEALTH, 80).putAttributes(Attributes.ATTACK_DAMAGE, 17)
                    .putAttributes(Attributes.ARMOR, 14).putAttributes(Attributes.ARMOR_TOUGHNESS, 6)
                    .putAttributes(FateAttributes.PROJECTILE_BLOCK_CHANCE.asHolder(), 0.2).putAttributes(FateAttributes.PROJECTILE_RESISTANCE.asHolder(), 13)
                    .putAttributes(FateAttributes.MAGIC_RESISTANCE.asHolder(), 12)
                    .putAttributes(Attributes.MOVEMENT_SPEED, 0.34)
                    .putAttributes(Attributes.FLYING_SPEED, 0.85));

    public static final RegistryEntrySupplier<EntityType<?>, EntityType<MultiPartEntity>> MULTIPART = reg("multi_part", EntityType.Builder.<MultiPartEntity>of(MultiPartEntity::new, MobCategory.MISC)
            .noSave().noSummon().sized(0.25F, 0.25F));
    public static final RegistryEntrySupplier<EntityType<?>, EntityType<GordiusChariot>> GORDIUS_CHARIOT = reg("gordius_chariot", EntityType.Builder.<GordiusChariot>of(GordiusChariot::new, MobCategory.MISC)
            .noSave().noSummon().sized(0.25F, 0.25F));

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <V extends BaseServant> RegistryEntrySupplier<EntityType<?>, EntityType<V>> regServant(String name, String hogou, EntityType.Builder<V> entity, int primary, int secondary, ServantProperties.Builder props) {
        RegistryEntrySupplier<EntityType<?>, EntityType<V>> reg = reg(name, entity.clientTrackingRange(10));
        FateCreativeTab.addToTab(FateItems.ITEMS.register(name + "_spawn_egg", () -> new FateEgg(reg, primary, secondary, new Item.Properties())));
        if (TenshiLibCrossPlat.INSTANCE.isDatagen()) {
            DEFAULT_SERVANT_PROPERTIES.put(reg.getID(), props);
            SERVANTS.add((RegistryEntrySupplier) reg);
            SERVANT_NOBEL_PHANTASM.put(reg.getID(), hogou);
        }
        return reg;
    }

    private static <V extends Mob> RegistryEntrySupplier<EntityType<?>, EntityType<V>> regWithEgg(String name, EntityType.Builder<V> entity, int primary, int secondary, AttributeHolderProperties.Builder props) {
        RegistryEntrySupplier<EntityType<?>, EntityType<V>> reg = reg(name, entity.clientTrackingRange(10));
        FateCreativeTab.addToTab(FateItems.ITEMS.register(name + "_spawn_egg",
                () -> new SpawnEgg(new SpawnEgg.EntityTypeHolder<>(Mob.class, reg), primary, secondary, new Item.Properties())));
        if (TenshiLibCrossPlat.INSTANCE.isDatagen()) {
            DEFAULT_ENTITY_PROPERTIES.put(reg.getID(), props);
        }
        return reg;
    }

    private static RegistryEntrySupplier<EntityType<?>, EntityType<HassanClone>> hassanClone(AttributeHolderProperties.Builder props) {
        RegistryEntrySupplier<EntityType<?>, EntityType<HassanClone>> reg = reg("hassan_copy", EntityType.Builder.of(HassanClone::new, MobCategory.MISC));
        if (TenshiLibCrossPlat.INSTANCE.isDatagen()) {
            DEFAULT_ENTITY_PROPERTIES.put(reg.getID(), props);
        }
        return reg;
    }

    private static <V extends Entity> RegistryEntrySupplier<EntityType<?>, EntityType<V>> reg(String name, EntityType.Builder<V> v) {
        return ENTITIES.register(name, () -> v.build(name));
    }

    public static Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> registeredAttributes() {
        Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> map = new HashMap<>();
        map.put(FateEntities.ARTORIA_SABER.get(), BaseServant.createAttributes());
        map.put(FateEntities.NERO_SABER.get(), BaseServant.createAttributes());

        map.put(FateEntities.CU_CHULAINN_LANCER.get(), BaseServant.createAttributes());
        map.put(FateEntities.DIARMUID_LANCER.get(), BaseServant.createAttributes());

        map.put(FateEntities.EMIYA_ARCHER.get(), BaseServant.createAttributes());
        map.put(FateEntities.GILGAMESH_ARCHER.get(), BaseServant.createAttributes());

        map.put(FateEntities.GILLES_CASTER.get(), BaseServant.createAttributes());
        map.put(FateEntities.MEDEA_CASTER.get(), BaseServant.createAttributes());

        map.put(FateEntities.HERACLES_BERSERKER.get(), BaseServant.createAttributes());
        map.put(FateEntities.LANCELOT_BERSERKER.get(), BaseServant.createAttributes());

        map.put(FateEntities.MEDUSA_RIDER.get(), BaseServant.createAttributes());
        map.put(FateEntities.ISKANDER_RIDER.get(), BaseServant.createAttributes());

        map.put(FateEntities.HASSAN_ASSASSIN.get(), BaseServant.createAttributes());
        map.put(FateEntities.SASAKI_ASSASSIN.get(), BaseServant.createAttributes());

        map.put(FateEntities.LESSER_MONSTER.get(), BaseServant.createAttributes());
        map.put(FateEntities.GORDIUS_WHEEL.get(), BaseServant.createAttributes().add(Attributes.STEP_HEIGHT, 1.6));
        map.put(FateEntities.PEGASUS.get(), BaseServant.createAttributes().add(Attributes.FLYING_SPEED, 0.85));
        map.put(FateEntities.HASSAN_COPY.get(), BaseServant.createAttributes());
        map.put(FateEntities.BUCEPHALOS.get(), BaseServant.createAttributes());
        map.put(FateEntities.HOPLITE.get(), BaseServant.createAttributes());
        return map;
    }
}
