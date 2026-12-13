package thaumcraft.registry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
import thaumcraft.Thaumcraft;
import thaumcraft.device.ArcaneKeyItem;
import thaumcraft.device.OwnedBlockEntity;
import thaumcraft.essentia.PhialItem;
import thaumcraft.item.AspectContainerItem;
import thaumcraft.item.AlumentumItem;
import thaumcraft.item.BathSaltsItem;
import thaumcraft.item.BottledTaintItem;
import thaumcraft.item.CrystalEssenceItem;
import thaumcraft.item.GogglesItem;
import thaumcraft.item.KnowledgeFragmentItem;
import thaumcraft.item.LootBagItem;
import thaumcraft.item.PrimalCharmItem;
import thaumcraft.item.ResearchNotesItem;
import thaumcraft.item.ScribingToolsItem;
import thaumcraft.item.SanitizingSoapItem;
import thaumcraft.item.ThaumometerItem;
import thaumcraft.item.ThaumonomiconItem;
import thaumcraft.item.ZombieBrainItem;
import thaumcraft.item.armor.CultistBootsItem;
import thaumcraft.item.armor.CultistLeaderArmorItem;
import thaumcraft.item.armor.CultistPlateArmorItem;
import thaumcraft.item.armor.CultistRobeArmorItem;
import thaumcraft.item.armor.FortressArmorItem;
import thaumcraft.item.armor.HoverHarnessItem;
import thaumcraft.item.armor.RobeArmorItem;
import thaumcraft.item.armor.ThaumiumArmorItem;
import thaumcraft.item.armor.TravellerBootsItem;
import thaumcraft.item.armor.VoidArmorItem;
import thaumcraft.item.armor.VoidRobeArmorItem;
import thaumcraft.item.bauble.BaubleBlankItem;
import thaumcraft.item.bauble.HoverGirdleItem;
import thaumcraft.item.bauble.RunicAmuletItem;
import thaumcraft.item.bauble.RunicGirdleItem;
import thaumcraft.item.bauble.RunicRingItem;
import thaumcraft.item.bauble.VisAmuletItem;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.BoneBowItem;
import thaumcraft.item.tool.CrimsonBladeItem;
import thaumcraft.item.tool.ElementalAxeItem;
import thaumcraft.item.tool.ElementalHoeItem;
import thaumcraft.item.tool.ElementalPickaxeItem;
import thaumcraft.item.tool.ElementalShovelItem;
import thaumcraft.item.tool.ElementalSwordItem;
import thaumcraft.item.tool.PrimalArrowItem;
import thaumcraft.item.tool.PrimalCrusherItem;
import thaumcraft.item.tool.ThaumiumAxeItem;
import thaumcraft.item.tool.ThaumiumHoeItem;
import thaumcraft.item.tool.ThaumiumPickaxeItem;
import thaumcraft.item.tool.ThaumiumShovelItem;
import thaumcraft.item.tool.ThaumiumSwordItem;
import thaumcraft.item.tool.VoidAxeItem;
import thaumcraft.item.tool.VoidHoeItem;
import thaumcraft.item.tool.VoidPickaxeItem;
import thaumcraft.item.tool.VoidShovelItem;
import thaumcraft.item.tool.VoidSwordItem;
import thaumcraft.platform.ArmorSlot;
import thaumcraft.platform.Registration;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.ExcavationFocus;
import thaumcraft.wand.focus.FireFocus;
import thaumcraft.wand.focus.FocusItem;
import thaumcraft.wand.focus.FocusPouchItem;
import thaumcraft.wand.focus.FrostFocus;
import thaumcraft.wand.focus.HellbatFocus;
import thaumcraft.wand.focus.PechFocus;
import thaumcraft.wand.focus.PortableHoleFocus;
import thaumcraft.wand.focus.PrimalFocus;
import thaumcraft.wand.focus.ShockFocus;
import thaumcraft.wand.focus.TradeFocus;
import thaumcraft.wand.focus.WardingFocus;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Thaumcraft.MODID);

    static {
        Registration.armorMaterial(GogglesItem.MATERIAL);
        Registration.armorMaterial(TcMaterials.THAUMIUM_ARMOR);
        Registration.armorMaterial(TcMaterials.ROBE_ARMOR);
        Registration.armorMaterial(TcMaterials.TRAVELLER_ARMOR);
        Registration.armorMaterial(TcMaterials.HARNESS_ARMOR);
        Registration.armorMaterial(TcMaterials.FORTRESS_ARMOR);
        Registration.armorMaterial(TcMaterials.VOID_ARMOR);
        Registration.armorMaterial(TcMaterials.VOID_ROBE_ARMOR);
        Registration.armorMaterial(TcMaterials.CULTIST_ROBE_ARMOR);
        Registration.armorMaterial(TcMaterials.CULTIST_PLATE_ARMOR);
        Registration.armorMaterial(TcMaterials.CULTIST_BOOTS_ARMOR);
        Registration.armorMaterial(TcMaterials.CULTIST_LEADER_ARMOR);
        Registration.armorMaterial(TcMaterials.ICHOR_ARMOR);
        Registration.armorMaterial(TcMaterials.ULTIMATE_ICHOR_ARMOR);
        Registration.armorMaterial(TcMaterials.SHADOW_FORTRESS_ARMOR);
        Registration.armorMaterial(TcMaterials.SHADOW_FORTRESS_BOOTS_ARMOR);
        Registration.armorMaterial(TcMaterials.RUNIC_GUARDIAN_ARMOR);
        Registration.armorMaterial(TcMaterials.RUNIC_GUARDIAN_BOOTS_ARMOR);
        Registration.armorMaterial(TcMaterials.CRIMSON_PALADIN_ARMOR);
        Registration.armorMaterial(TcMaterials.CRIMSON_PALADIN_BOOTS_ARMOR);
        Registration.armorMaterial(TcMaterials.ARCHMAGE_ARMOR);
        Registration.armorMaterial(TcMaterials.ARCHMAGE_BOOTS_ARMOR);
    }

    public static final DeferredItem<Item> ALUMENTUM = RegistryHelper.registerItem(ITEMS, "alumentum", properties -> new AlumentumItem(Registration.fuel(properties, 6400)));
    public static final DeferredItem<Item> NITOR = RegistryHelper.registerItem(ITEMS, "nitor", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.NITOR_LIGHT.get(), properties));
    public static final DeferredItem<Item> THAUMIUM_INGOT = RegistryHelper.registerSimpleItem(ITEMS, "thaumium_ingot");
    public static final DeferredItem<Item> QUICKSILVER = RegistryHelper.registerSimpleItem(ITEMS, "quicksilver");
    public static final DeferredItem<Item> MAGIC_TALLOW = RegistryHelper.registerSimpleItem(ITEMS, "magic_tallow");
    public static final DeferredItem<Item> AMBER = RegistryHelper.registerSimpleItem(ITEMS, "amber");
    public static final DeferredItem<Item> ENCHANTED_FABRIC = RegistryHelper.registerSimpleItem(ITEMS, "enchanted_fabric");
    public static final DeferredItem<Item> VIS_FILTER = RegistryHelper.registerSimpleItem(ITEMS, "vis_filter");
    public static final DeferredItem<Item> KNOWLEDGE_FRAGMENT = RegistryHelper.registerItem(ITEMS, "knowledge_fragment", KnowledgeFragmentItem::new);
    public static final DeferredItem<Item> MIRRORED_GLASS = RegistryHelper.registerSimpleItem(ITEMS, "mirrored_glass");
    public static final DeferredItem<Item> TAINTED_GOO = RegistryHelper.registerSimpleItem(ITEMS, "tainted_goo");
    public static final DeferredItem<Item> TAINT_TENDRIL = RegistryHelper.registerSimpleItem(ITEMS, "taint_tendril");
    public static final DeferredItem<Item> JAR_LABEL = RegistryHelper.registerItem(ITEMS, "jar_label", properties -> new AspectContainerItem(properties, "", false));
    public static final DeferredItem<Item> SALIS_MUNDUS = RegistryHelper.registerSimpleItem(ITEMS, "salis_mundus");
    public static final DeferredItem<Item> PRIMAL_CHARM = RegistryHelper.registerItem(ITEMS, "primal_charm", PrimalCharmItem::new);
    public static final DeferredItem<Item> VOID_METAL_INGOT = RegistryHelper.registerSimpleItem(ITEMS, "void_metal_ingot");
    public static final DeferredItem<Item> VOID_SEED = RegistryHelper.registerSimpleItem(ITEMS, "void_seed");
    public static final DeferredItem<Item> GOLD_COIN = RegistryHelper.registerSimpleItem(ITEMS, "gold_coin");

    public static final DeferredItem<SpawnEggItem> BRAINY_ZOMBIE_SPAWN_EGG = spawnEgg("brainy_zombie_spawn_egg", ModEntities.BRAINY_ZOMBIE, 0xFFC0FF, 0x008000);
    public static final DeferredItem<SpawnEggItem> GIANT_BRAINY_ZOMBIE_SPAWN_EGG = spawnEgg("giant_brainy_zombie_spawn_egg", ModEntities.GIANT_BRAINY_ZOMBIE, 0xFFC0FF, 0x004000);
    public static final DeferredItem<SpawnEggItem> WISP_SPAWN_EGG = spawnEgg("wisp_spawn_egg", ModEntities.WISP, 0xFFC0FF, 0xFFFFFF);
    public static final DeferredItem<SpawnEggItem> FIRE_BAT_SPAWN_EGG = spawnEgg("fire_bat_spawn_egg", ModEntities.FIREBAT, 0xFFC0FF, 0xC00000);
    public static final DeferredItem<SpawnEggItem> PECH_SPAWN_EGG = spawnEgg("pech_spawn_egg", ModEntities.PECH, 0xFFC0FF, 0x400040);
    public static final DeferredItem<SpawnEggItem> MIND_SPIDER_SPAWN_EGG = spawnEgg("mind_spider_spawn_egg", ModEntities.MIND_SPIDER, 0xAAAAAA, 0x404040);
    public static final DeferredItem<SpawnEggItem> ELDRITCH_GUARDIAN_SPAWN_EGG = spawnEgg("eldritch_guardian_spawn_egg", ModEntities.ELDRITCH_GUARDIAN, 0x222222, 0x404040);
    public static final DeferredItem<SpawnEggItem> CULTIST_KNIGHT_SPAWN_EGG = spawnEgg("cultist_knight_spawn_egg", ModEntities.CULTIST_KNIGHT, 0xFF5055, 0x000080);
    public static final DeferredItem<SpawnEggItem> CULTIST_CLERIC_SPAWN_EGG = spawnEgg("cultist_cleric_spawn_egg", ModEntities.CULTIST_CLERIC, 0xFF5055, 0x800000);
    public static final DeferredItem<SpawnEggItem> ELDRITCH_CRAB_SPAWN_EGG = spawnEgg("eldritch_crab_spawn_egg", ModEntities.ELDRITCH_CRAB, 0x555555, 0x550000);
    public static final DeferredItem<SpawnEggItem> INHABITED_ZOMBIE_SPAWN_EGG = spawnEgg("inhabited_zombie_spawn_egg", ModEntities.INHABITED_ZOMBIE, 0x557755, 0x550000);
    public static final DeferredItem<SpawnEggItem> THAUMIC_SLIME_SPAWN_EGG = spawnEgg("thaumic_slime_spawn_egg", ModEntities.THAUMIC_SLIME, 0xFFC0FF, 0xFF80FF);
    public static final DeferredItem<SpawnEggItem> TAINT_SPIDER_SPAWN_EGG = spawnEgg("taint_spider_spawn_egg", ModEntities.TAINT_SPIDER, 0xFFC0FF, 0x404040);
    public static final DeferredItem<SpawnEggItem> TAINTACLE_SPAWN_EGG = spawnEgg("taintacle_spawn_egg", ModEntities.TAINTACLE, 0xFFC0FF, 0x800080);
    public static final DeferredItem<SpawnEggItem> TAINTACLE_SMALL_SPAWN_EGG = spawnEgg("taintacle_small_spawn_egg", ModEntities.TAINTACLE_TINY, 0xFFC0FF, 0x800090);
    public static final DeferredItem<SpawnEggItem> TAINT_SPORE_SPAWN_EGG = spawnEgg("taint_spore_spawn_egg", ModEntities.TAINT_SPORE, 0xFFC0FF, 0x800070);
    public static final DeferredItem<SpawnEggItem> TAINT_SPORE_SWARMER_SPAWN_EGG = spawnEgg("taint_spore_swarmer_spawn_egg", ModEntities.TAINT_SPORE_SWARMER, 0xFFC0FF, 0x800060);
    public static final DeferredItem<SpawnEggItem> TAINT_SWARM_SPAWN_EGG = spawnEgg("taint_swarm_spawn_egg", ModEntities.TAINT_SWARM, 0xFFC0FF, 0x800050);
    public static final DeferredItem<SpawnEggItem> TAINT_CHICKEN_SPAWN_EGG = spawnEgg("taint_chicken_spawn_egg", ModEntities.TAINTED_CHICKEN, 0xFFC0FF, 0xC0C0C0);
    public static final DeferredItem<SpawnEggItem> TAINT_COW_SPAWN_EGG = spawnEgg("taint_cow_spawn_egg", ModEntities.TAINTED_COW, 0xFFC0FF, 0x7E3A3B);
    public static final DeferredItem<SpawnEggItem> TAINT_CREEPER_SPAWN_EGG = spawnEgg("taint_creeper_spawn_egg", ModEntities.TAINTED_CREEPER, 0xFFC0FF, 0x00FF00);
    public static final DeferredItem<SpawnEggItem> TAINT_PIG_SPAWN_EGG = spawnEgg("taint_pig_spawn_egg", ModEntities.TAINTED_PIG, 0xFFC0FF, 0xEF99EF);
    public static final DeferredItem<SpawnEggItem> TAINT_SHEEP_SPAWN_EGG = spawnEgg("taint_sheep_spawn_egg", ModEntities.TAINTED_SHEEP, 0xFFC0FF, 0x808080);
    public static final DeferredItem<SpawnEggItem> TAINT_VILLAGER_SPAWN_EGG = spawnEgg("taint_villager_spawn_egg", ModEntities.TAINTED_VILLAGER, 0xFFC0FF, 0x00FFFF);
    public static final DeferredItem<BucketItem> PURIFYING_FLUID_BUCKET = RegistryHelper.registerItem(ITEMS, "purifying_fluid_bucket", properties -> new BucketItem(ModFluids.PURIFYING_FLUID.get(), properties.stacksTo(1)));
    public static final DeferredItem<BucketItem> LIQUID_DEATH_BUCKET = RegistryHelper.registerItem(ITEMS, "liquid_death_bucket", properties -> new BucketItem(ModFluids.LIQUID_DEATH.get(), properties.stacksTo(1)));
    public static final DeferredItem<BathSaltsItem> BATH_SALTS = RegistryHelper.registerItem(ITEMS, "bath_salts", BathSaltsItem::new);
    public static final DeferredItem<SanitizingSoapItem> SANITIZING_SOAP = RegistryHelper.registerItem(ITEMS, "sanitizing_soap", SanitizingSoapItem::new);
    public static final DeferredItem<Item> SANITY_CHECKER = RegistryHelper.registerItem(ITEMS, "sanity_checker", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BottledTaintItem> BOTTLED_TAINT = RegistryHelper.registerItem(ITEMS, "bottled_taint", BottledTaintItem::new);

    public static final DeferredItem<thaumcraft.eldritch.EldritchObjectItem> CRIMSON_RITES = thaumcraft.registry.EldritchContent.CRIMSON_RITES;
    public static final DeferredItem<thaumcraft.item.golem.TravelingTrunkItem> TRAVELING_TRUNK = RegistryHelper.registerItem(ITEMS, "traveling_trunk", thaumcraft.item.golem.TravelingTrunkItem::new);
    private static final java.util.List<DeferredItem<? extends Item>> GOLEM_ITEMS = registerGolemItems();

    private static java.util.List<DeferredItem<? extends Item>> registerGolemItems() {
        var result = new java.util.ArrayList<DeferredItem<? extends Item>>();
        for (var type : thaumcraft.entity.golem.GolemType.values()) result.add(RegistryHelper.registerItem(ITEMS, type.itemId(), properties -> new thaumcraft.item.golem.GolemPlacerItem(properties, type)));
        result.add(RegistryHelper.registerItem(ITEMS, "golem_core_blank", properties -> new thaumcraft.item.golem.GolemPartItem(properties, thaumcraft.item.golem.GolemPartItem.Kind.CORE, -1)));
        for (int i = 0; i < thaumcraft.item.golem.GolemItems.CORES.length; i++) {
            int index = i;
            result.add(RegistryHelper.registerItem(ITEMS, "golem_core_" + thaumcraft.item.golem.GolemItems.CORES[i], properties -> new thaumcraft.item.golem.GolemPartItem(properties, thaumcraft.item.golem.GolemPartItem.Kind.CORE, index)));
        }
        for (int i = 0; i < 6; i++) {
            int index = i;
            result.add(RegistryHelper.registerItem(ITEMS, "golem_upgrade_" + thaumcraft.item.golem.GolemItems.UPGRADES[i], properties -> new thaumcraft.item.golem.GolemPartItem(properties, thaumcraft.item.golem.GolemPartItem.Kind.UPGRADE, index)));
        }
        for (int i = 0; i < 8; i++) {
            int index = i;
            result.add(RegistryHelper.registerItem(ITEMS, thaumcraft.item.golem.GolemItems.DECORATIONS[i], properties -> new thaumcraft.item.golem.GolemPartItem(properties, thaumcraft.item.golem.GolemPartItem.Kind.DECORATION, index)));
        }
        result.add(RegistryHelper.registerItem(ITEMS, "golem_bell", thaumcraft.item.golem.GolemBellItem::new));
        return java.util.List.copyOf(result);
    }

    public static final DeferredItem<SpawnEggItem> ELDRITCH_WARDEN_SPAWN_EGG = spawnEgg("eldritch_warden_spawn_egg", EldritchEntities.ELDRITCH_WARDEN, 0x552222, 0x404040);
    public static final DeferredItem<SpawnEggItem> ELDRITCH_GOLEM_SPAWN_EGG = spawnEgg("eldritch_golem_spawn_egg", EldritchEntities.ELDRITCH_GOLEM, 0x555555, 0x404040);
    public static final DeferredItem<SpawnEggItem> CULTIST_LEADER_SPAWN_EGG = spawnEgg("cultist_leader_spawn_egg", EldritchEntities.CULTIST_LEADER, 0xFF5055, 0x505050);
    public static final DeferredItem<SpawnEggItem> CULTIST_PORTAL_SPAWN_EGG = spawnEgg("cultist_portal_spawn_egg", EldritchEntities.CULTIST_PORTAL, 0xFF5055, 0xFF50FF);
    public static final DeferredItem<SpawnEggItem> TAINTACLE_GIANT_SPAWN_EGG = spawnEgg("taintacle_giant_spawn_egg", EldritchEntities.TAINTACLE_GIANT, 0xFFC0FF, 0x808080);

    public static final DeferredItem<Item> AIR_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "air_shard");
    public static final DeferredItem<Item> FIRE_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "fire_shard");
    public static final DeferredItem<Item> WATER_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "water_shard");
    public static final DeferredItem<Item> EARTH_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "earth_shard");
    public static final DeferredItem<Item> ORDER_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "order_shard");
    public static final DeferredItem<Item> ENTROPY_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "entropy_shard");
    public static final DeferredItem<Item> BALANCED_SHARD = RegistryHelper.registerSimpleItem(ITEMS, "balanced_shard");

    public static final DeferredItem<Item> COPPER_NUGGET = RegistryHelper.registerSimpleItem(ITEMS, "copper_nugget");
    public static final DeferredItem<Item> TIN_NUGGET = RegistryHelper.registerSimpleItem(ITEMS, "tin_nugget");
    public static final DeferredItem<Item> SILVER_NUGGET = RegistryHelper.registerSimpleItem(ITEMS, "silver_nugget");
    public static final DeferredItem<Item> LEAD_NUGGET = RegistryHelper.registerSimpleItem(ITEMS, "lead_nugget");
    public static final DeferredItem<Item> QUICKSILVER_DROP = RegistryHelper.registerSimpleItem(ITEMS, "quicksilver_drop");
    public static final DeferredItem<Item> THAUMIUM_NUGGET = RegistryHelper.registerSimpleItem(ITEMS, "thaumium_nugget");
    public static final DeferredItem<Item> VOID_METAL_NUGGET = RegistryHelper.registerSimpleItem(ITEMS, "void_metal_nugget");
    public static final DeferredItem<Item> NATIVE_IRON_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_iron_cluster");
    public static final DeferredItem<Item> NATIVE_COPPER_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_copper_cluster");
    public static final DeferredItem<Item> NATIVE_TIN_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_tin_cluster");
    public static final DeferredItem<Item> NATIVE_SILVER_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_silver_cluster");
    public static final DeferredItem<Item> NATIVE_LEAD_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_lead_cluster");
    public static final DeferredItem<Item> NATIVE_CINNABAR_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_cinnabar_cluster");
    public static final DeferredItem<Item> NATIVE_GOLD_CLUSTER = RegistryHelper.registerSimpleItem(ITEMS, "native_gold_cluster");

    public static final DeferredItem<Item> CHICKEN_NUGGET = nugget("chicken_nugget");
    public static final DeferredItem<Item> BEEF_NUGGET = nugget("beef_nugget");
    public static final DeferredItem<Item> PORK_NUGGET = nugget("pork_nugget");
    public static final DeferredItem<Item> FISH_NUGGET = nugget("fish_nugget");
    public static final DeferredItem<Item> TRIPLE_MEAT_TREAT = RegistryHelper.registerSimpleItem(ITEMS,
        "triple_meat_treat",
        properties -> Registration.food(properties, 6, 0.8F, true, 1.6F, new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 0.66F)
    );
    public static final DeferredItem<Item> ZOMBIE_BRAIN = RegistryHelper.registerItem(ITEMS,
        "zombie_brain",
        ZombieBrainItem::new,
        properties -> Registration.food(properties, 4, 0.2F, false, 1.6F, new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.8F)
    );

    public static final DeferredItem<Item> GLASS_PHIAL = RegistryHelper.registerItem(ITEMS, "glass_phial", properties -> new PhialItem(false, properties));
    public static final DeferredItem<Item> ESSENTIA_PHIAL = RegistryHelper.registerItem(ITEMS, "essentia_phial", properties -> new PhialItem(true, properties));
    public static final DeferredItem<Item> WISP_ESSENCE = RegistryHelper.registerItem(ITEMS, "wisp_essence", properties -> new AspectContainerItem(properties, " x", true));
    public static final DeferredItem<Item> CRYSTALLIZED_ESSENCE = RegistryHelper.registerItem(ITEMS, "crystallized_essence", CrystalEssenceItem::new);

    public static final DeferredItem<Item> COMMON_LOOT_BAG = RegistryHelper.registerItem(ITEMS, "common_loot_bag", LootBagItem::new);
    public static final DeferredItem<Item> UNCOMMON_LOOT_BAG = RegistryHelper.registerItem(ITEMS, "uncommon_loot_bag", LootBagItem::new, properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> RARE_LOOT_BAG = RegistryHelper.registerItem(ITEMS, "rare_loot_bag", LootBagItem::new, properties -> properties.rarity(Rarity.RARE));

    public static final DeferredItem<WandItem> WAND = RegistryHelper.registerItem(ITEMS, "wand", WandItem::new, WandItem::properties);
    public static final DeferredItem<Item> IRON_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "iron_wand_cap");
    public static final DeferredItem<Item> GOLD_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "gold_wand_cap");
    public static final DeferredItem<Item> THAUMIUM_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "thaumium_wand_cap");
    public static final DeferredItem<Item> COPPER_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "copper_wand_cap");
    public static final DeferredItem<Item> SILVER_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "silver_wand_cap");
    public static final DeferredItem<Item> INERT_SILVER_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "inert_silver_wand_cap");
    public static final DeferredItem<Item> INERT_THAUMIUM_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "inert_thaumium_wand_cap");
    public static final DeferredItem<Item> VOID_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "void_wand_cap");
    public static final DeferredItem<Item> INERT_VOID_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "inert_void_wand_cap");
    public static final DeferredItem<Item> ULTIMATE_ASTRAL_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_astral_wand_cap");
    public static final DeferredItem<Item> INERT_ULTIMATE_ASTRAL_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "inert_ultimate_astral_wand_cap");
    public static final DeferredItem<Item> ULTIMATE_ICHOR_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_ichor_wand_cap");
    public static final DeferredItem<Item> INERT_ULTIMATE_ICHOR_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "inert_ultimate_ichor_wand_cap");
    public static final DeferredItem<Item> ICHOR = RegistryHelper.registerSimpleItem(ITEMS, "ichor");
    public static final DeferredItem<Item> ICHOR_CLOTH = RegistryHelper.registerSimpleItem(ITEMS, "ichor_cloth");
    public static final DeferredItem<Item> ICHOR_INGOT = RegistryHelper.registerSimpleItem(ITEMS, "ichor_ingot");
    public static final DeferredItem<thaumcraft.ultimate.IchorPouchItem> ICHOR_POUCH = RegistryHelper.registerItem(ITEMS, "ichor_pouch", thaumcraft.ultimate.IchorPouchItem::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<thaumcraft.ultimate.BlackHoleTalismanItem> BLACK_HOLE_TALISMAN = RegistryHelper.registerItem(ITEMS, "black_hole_talisman", thaumcraft.ultimate.BlackHoleTalismanItem::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<thaumcraft.ultimate.SkyPearlItem> SKY_PEARL = RegistryHelper.registerItem(ITEMS, "sky_pearl", thaumcraft.ultimate.SkyPearlItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.ShadowbeamFocusItem> FOCUS_SHADOWBEAM = RegistryHelper.registerItem(ITEMS, "focus_shadowbeam", thaumcraft.ultimate.ShadowbeamFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.XpDrainFocusItem> FOCUS_XP_DRAIN = RegistryHelper.registerItem(ITEMS, "focus_xp_drain", thaumcraft.ultimate.XpDrainFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.CelestialRecallFocusItem> FOCUS_CELESTIAL_RECALL = RegistryHelper.registerItem(ITEMS, "focus_celestial_recall", thaumcraft.ultimate.CelestialRecallFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.TelekinesisFocusItem> FOCUS_TELEKINESIS = RegistryHelper.registerItem(ITEMS, "focus_telekinesis", thaumcraft.ultimate.TelekinesisFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.SmeltFocusItem> FOCUS_SMELT = RegistryHelper.registerItem(ITEMS, "focus_smelt", thaumcraft.ultimate.SmeltFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.DeflectFocusItem> FOCUS_DEFLECT = RegistryHelper.registerItem(ITEMS, "focus_deflect", thaumcraft.ultimate.DeflectFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.HealFocusItem> FOCUS_HEAL = RegistryHelper.registerItem(ITEMS, "focus_heal", thaumcraft.ultimate.HealFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.TransvectorBinderItem> TRANSVECTOR_BINDER = RegistryHelper.registerItem(ITEMS, "transvector_binder", thaumcraft.ultimate.TransvectorBinderItem::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> PRIMAL_AURA_HEART = RegistryHelper.registerItem(ITEMS, "primal_aura_heart", Item::new, properties -> properties.rarity(Rarity.EPIC));
    public static final DeferredItem<Item> ULTIMATE_CREATION_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_creation_wand_cap");
    public static final DeferredItem<Item> INERT_ULTIMATE_CREATION_WAND_CAP = RegistryHelper.registerSimpleItem(ITEMS, "inert_ultimate_creation_wand_cap");
    public static final DeferredItem<Item> ULTIMATE_CREATION_ROD = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_creation_rod");
    public static final DeferredItem<Item> ULTIMATE_CREATION_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_creation_staff_core");
    // === Thaumic Horizons ===
    public static final DeferredItem<Item> QUICKSILVER_LIMBS = RegistryHelper.registerItem(ITEMS, "quicksilver_limbs", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> DIAMOND_SKIN = RegistryHelper.registerItem(ITEMS, "diamond_skin", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> CHAMELEON_SKIN = RegistryHelper.registerItem(ITEMS, "chameleon_skin", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> ENDER_HEART = RegistryHelper.registerItem(ITEMS, "ender_heart", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<thaumcraft.ultimate.BloodSyringeItem> BLOOD_SYRINGE = RegistryHelper.registerItem(ITEMS, "blood_syringe", thaumcraft.ultimate.BloodSyringeItem::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> AWAKENED_BLOOD = RegistryHelper.registerItem(ITEMS, "awakened_blood", Item::new, properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<thaumcraft.ultimate.VoidPuttyItem> VOID_PUTTY = RegistryHelper.registerItem(ITEMS, "void_putty", thaumcraft.ultimate.VoidPuttyItem::new, properties -> properties.rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.ContainmentFocusItem> FOCUS_CONTAINMENT = RegistryHelper.registerItem(ITEMS, "focus_containment", thaumcraft.ultimate.ContainmentFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.DisintegrationFocusItem> FOCUS_DISINTEGRATION = RegistryHelper.registerItem(ITEMS, "focus_disintegration", thaumcraft.ultimate.DisintegrationFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.IlluminationFocusItem> FOCUS_ILLUMINATION = RegistryHelper.registerItem(ITEMS, "focus_illumination", thaumcraft.ultimate.IlluminationFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    // === Witching Gadgets ===
    public static final DeferredItem<thaumcraft.ultimate.WitchingCloakItem> CLOAK_RAVEN = RegistryHelper.registerItem(ITEMS, "cloak_raven", p -> new thaumcraft.ultimate.WitchingCloakItem(thaumcraft.ultimate.WitchingCloakItem.Kind.RAVEN, p), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.WitchingCloakItem> CLOAK_WOLF = RegistryHelper.registerItem(ITEMS, "cloak_wolf", p -> new thaumcraft.ultimate.WitchingCloakItem(thaumcraft.ultimate.WitchingCloakItem.Kind.WOLF, p), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.WitchingCloakItem> CLOAK_STORAGE = RegistryHelper.registerItem(ITEMS, "cloak_storage", p -> new thaumcraft.ultimate.WitchingCloakItem(thaumcraft.ultimate.WitchingCloakItem.Kind.STORAGE, p), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> WG_RING_LUCK = RegistryHelper.registerItem(ITEMS, "wg_ring_luck", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> WG_VAMBRACE_HASTE = RegistryHelper.registerItem(ITEMS, "wg_vambrace_haste", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.HungryBagItem> WG_HUNGRY_BAG = RegistryHelper.registerItem(ITEMS, "wg_hungry_bag", thaumcraft.ultimate.HungryBagItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    // === Tainted Magic ===
    public static final DeferredItem<Item> SHADOW_METAL_INGOT = RegistryHelper.registerItem(ITEMS, "shadow_metal_ingot", Item::new, properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SHARD_OF_CREATION = RegistryHelper.registerItem(ITEMS, "shard_of_creation", Item::new, properties -> properties.rarity(Rarity.EPIC));
    public static final DeferredItem<Item> FLYTE_CHARM = RegistryHelper.registerItem(ITEMS, "flyte_charm", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<thaumcraft.ultimate.DarkMatterFocusItem> FOCUS_DARK_MATTER = RegistryHelper.registerItem(ITEMS, "focus_dark_matter", thaumcraft.ultimate.DarkMatterFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.ShockwaveFocusItem> FOCUS_SHOCKWAVE = RegistryHelper.registerItem(ITEMS, "focus_shockwave", thaumcraft.ultimate.ShockwaveFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.TaintSwarmFocusItem> FOCUS_TAINT_SWARM = RegistryHelper.registerItem(ITEMS, "focus_taint_swarm", thaumcraft.ultimate.TaintSwarmFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    // === Automagy ===
    public static final DeferredItem<thaumcraft.ultimate.CrystallineEyeItem> CRYSTALLINE_EYE = RegistryHelper.registerItem(ITEMS, "crystalline_eye", thaumcraft.ultimate.CrystallineEyeItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.HungryHandMirrorItem> HUNGRY_HAND_MIRROR = RegistryHelper.registerItem(ITEMS, "hungry_hand_mirror", thaumcraft.ultimate.HungryHandMirrorItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> CRYSTAL_BRAIN = RegistryHelper.registerItem(ITEMS, "crystal_brain", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> AVARICE_PEARL = RegistryHelper.registerItem(ITEMS, "avarice_pearl", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.EmberHeartItem> EMBER_HEART = RegistryHelper.registerItem(ITEMS, "ember_heart", thaumcraft.ultimate.EmberHeartItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> ENDER_DISJUNCTION_RING = RegistryHelper.registerItem(ITEMS, "ender_disjunction_ring", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    // === Vis Empire (Hybrid Node Mastery) ===
    public static final DeferredItem<thaumcraft.ultimate.NodeResonatorItem> NODE_RESONATOR = RegistryHelper.registerItem(ITEMS, "node_resonator", thaumcraft.ultimate.NodeResonatorItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    // === QoL: Nodes & Infusion ===
    public static final DeferredItem<thaumcraft.ultimate.NodeJarFocusItem> FOCUS_NODE_JAR = RegistryHelper.registerItem(ITEMS, "focus_node_jar", thaumcraft.ultimate.NodeJarFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    // === Essentia Crystallarium & Alchemy ===
    public static final DeferredItem<thaumcraft.ultimate.EssentiaLedgerItem> ESSENTIA_LEDGER = RegistryHelper.registerItem(ITEMS, "essentia_ledger", thaumcraft.ultimate.EssentiaLedgerItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    // === Endgame Wand Foci (Stage 2) ===
    public static final DeferredItem<thaumcraft.ultimate.NodeSeekerFocusItem> FOCUS_NODE_SEEKER = RegistryHelper.registerItem(ITEMS, "focus_node_seeker", thaumcraft.ultimate.NodeSeekerFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.ChronoDomeFocusItem> FOCUS_CHRONO_DOME = RegistryHelper.registerItem(ITEMS, "focus_chrono_dome", thaumcraft.ultimate.ChronoDomeFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.RiftBlinkFocusItem> FOCUS_RIFT_BLINK = RegistryHelper.registerItem(ITEMS, "focus_rift_blink", thaumcraft.ultimate.RiftBlinkFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.ArchitectFocusItem> FOCUS_ARCHITECT = RegistryHelper.registerItem(ITEMS, "focus_architect", thaumcraft.ultimate.ArchitectFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    // === Astral Travel & Portals (Stage 3) ===
    public static final DeferredItem<thaumcraft.ultimate.PortalGrimoireItem> PORTAL_GRIMOIRE = RegistryHelper.registerItem(ITEMS, "portal_grimoire", thaumcraft.ultimate.PortalGrimoireItem::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    // === Pocket Plane Sanctuary (Stage 4) ===
    public static final DeferredItem<thaumcraft.ultimate.PocketPlaneKeyItem> POCKET_PLANE_KEY = RegistryHelper.registerItem(ITEMS, "pocket_plane_key", thaumcraft.ultimate.PocketPlaneKeyItem::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    // === Mage Comfort 2.0 (Stage 5) ===
    public static final DeferredItem<thaumcraft.ultimate.InsightQuillItem> INSIGHT_QUILL = RegistryHelper.registerItem(ITEMS, "insight_quill", thaumcraft.ultimate.InsightQuillItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    // === Echoes of Thaumcraft 6 (v2.19.0) ===
    public static final DeferredItem<thaumcraft.ultimate.CloudstepperRingItem> CLOUDSTEPPER_RING = RegistryHelper.registerItem(ITEMS, "cloudstepper_ring", thaumcraft.ultimate.CloudstepperRingItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.VerdantCharmItem> VERDANT_CHARM = RegistryHelper.registerItem(ITEMS, "verdant_charm", thaumcraft.ultimate.VerdantCharmItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.GrappleGunItem> GRAPPLE_GUN = RegistryHelper.registerItem(ITEMS, "grapple_gun", thaumcraft.ultimate.GrappleGunItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<thaumcraft.ultimate.CausalityCollapserItem> CAUSALITY_COLLAPSER = RegistryHelper.registerItem(ITEMS, "causality_collapser", thaumcraft.ultimate.CausalityCollapserItem::new, properties -> properties.stacksTo(16).rarity(Rarity.EPIC));
    public static final DeferredItem<thaumcraft.ultimate.CastersGauntletItem> CASTERS_GAUNTLET = RegistryHelper.registerItem(ITEMS, "casters_gauntlet", thaumcraft.ultimate.CastersGauntletItem::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    // === Twilight Forest x Thaumcraft Relics (v2.20.0) ===
    public static final DeferredItem<thaumcraft.ultimate.HydraFlameFocusItem> FOCUS_HYDRA_FLAME = RegistryHelper.registerItem(ITEMS, "focus_hydra_flame", thaumcraft.ultimate.HydraFlameFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.SnowQueenFocusItem> FOCUS_SNOW_QUEEN = RegistryHelper.registerItem(ITEMS, "focus_snow_queen", thaumcraft.ultimate.SnowQueenFocusItem::new, thaumcraft.wand.focus.FocusItem::properties);
    public static final DeferredItem<thaumcraft.ultimate.TwilightScepterItem> TWILIGHT_SCEPTER = RegistryHelper.registerItem(ITEMS, "twilight_scepter", thaumcraft.ultimate.TwilightScepterItem::new, properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<Item> GREATWOOD_ROD = RegistryHelper.registerSimpleItem(ITEMS, "greatwood_rod");
    public static final DeferredItem<Item> OBSIDIAN_ROD = RegistryHelper.registerSimpleItem(ITEMS, "obsidian_rod");
    public static final DeferredItem<Item> SILVERWOOD_ROD = RegistryHelper.registerSimpleItem(ITEMS, "silverwood_rod");
    public static final DeferredItem<Item> ICY_ROD = RegistryHelper.registerSimpleItem(ITEMS, "icy_rod");
    public static final DeferredItem<Item> QUARTZ_ROD = RegistryHelper.registerSimpleItem(ITEMS, "quartz_rod");
    public static final DeferredItem<Item> REED_ROD = RegistryHelper.registerSimpleItem(ITEMS, "reed_rod");
    public static final DeferredItem<Item> BLAZING_ROD = RegistryHelper.registerSimpleItem(ITEMS, "blazing_rod");
    public static final DeferredItem<Item> BONE_ROD = RegistryHelper.registerSimpleItem(ITEMS, "bone_rod");
    public static final DeferredItem<Item> GREATWOOD_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "greatwood_staff_core");
    public static final DeferredItem<Item> OBSIDIAN_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "obsidian_staff_core");
    public static final DeferredItem<Item> SILVERWOOD_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "silverwood_staff_core");
    public static final DeferredItem<Item> ICY_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "icy_staff_core");
    public static final DeferredItem<Item> QUARTZ_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "quartz_staff_core");
    public static final DeferredItem<Item> REED_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "reed_staff_core");
    public static final DeferredItem<Item> BLAZING_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "blazing_staff_core");
    public static final DeferredItem<Item> BONE_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "bone_staff_core");
    public static final DeferredItem<Item> PRIMAL_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "primal_staff_core");
    public static final DeferredItem<Item> ULTIMATE_ASTRAL_ROD = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_astral_rod");
    public static final DeferredItem<Item> ULTIMATE_ASTRAL_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_astral_staff_core");
    public static final DeferredItem<Item> ULTIMATE_ICHOR_ROD = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_ichor_rod");
    public static final DeferredItem<Item> ULTIMATE_ICHOR_STAFF_CORE = RegistryHelper.registerSimpleItem(ITEMS, "ultimate_ichor_staff_core");
    public static final DeferredItem<ThaumometerItem> THAUMOMETER = RegistryHelper.registerItem(ITEMS, "thaumometer", ThaumometerItem::new, ThaumometerItem::properties);
    public static final DeferredItem<GogglesItem> GOGGLES_OF_REVEALING = RegistryHelper.registerItem(ITEMS, "goggles_of_revealing", GogglesItem::new, GogglesItem::properties);
    public static final DeferredItem<ScribingToolsItem> SCRIBING_TOOLS = RegistryHelper.registerItem(ITEMS, "scribing_tools", ScribingToolsItem::new, ScribingToolsItem::properties);
    public static final DeferredItem<ResearchNotesItem> RESEARCH_NOTES = RegistryHelper.registerItem(ITEMS, "research_notes", properties -> new ResearchNotesItem(properties, false), properties -> properties.rarity(Rarity.RARE));
    public static final DeferredItem<ResearchNotesItem> DISCOVERY = RegistryHelper.registerItem(ITEMS, "discovery", properties -> new ResearchNotesItem(properties, true), properties -> properties.rarity(Rarity.EPIC).stacksTo(64));
    public static final DeferredItem<ThaumonomiconItem> THAUMONOMICON = RegistryHelper.registerItem(ITEMS, "thaumonomicon", properties -> new ThaumonomiconItem(properties, false), ThaumonomiconItem::properties);
    public static final DeferredItem<ThaumonomiconItem> THAUMONOMICON_CHEAT = RegistryHelper.registerItem(ITEMS, "thaumonomicon_cheat", properties -> new ThaumonomiconItem(properties, true), ThaumonomiconItem::cheatProperties);

    public static final DeferredItem<FocusPouchItem> FOCUS_POUCH = RegistryHelper.registerItem(ITEMS, "focus_pouch", FocusPouchItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<FireFocus> FOCUS_FIRE = RegistryHelper.registerItem(ITEMS, "focus_fire", FireFocus::new, FocusItem::properties);
    public static final DeferredItem<ShockFocus> FOCUS_SHOCK = RegistryHelper.registerItem(ITEMS, "focus_shock", ShockFocus::new, FocusItem::properties);
    public static final DeferredItem<HellbatFocus> FOCUS_NINE_HELLS = RegistryHelper.registerItem(ITEMS, "focus_nine_hells", HellbatFocus::new, FocusItem::properties);
    public static final DeferredItem<FrostFocus> FOCUS_FROST = RegistryHelper.registerItem(ITEMS, "focus_frost", FrostFocus::new, FocusItem::properties);
    public static final DeferredItem<TradeFocus> FOCUS_EQUAL_TRADE = RegistryHelper.registerItem(ITEMS, "focus_equal_trade", TradeFocus::new, FocusItem::properties);
    public static final DeferredItem<ExcavationFocus> FOCUS_EXCAVATION = RegistryHelper.registerItem(ITEMS, "focus_excavation", ExcavationFocus::new, FocusItem::properties);
    public static final DeferredItem<PortableHoleFocus> FOCUS_PORTABLE_HOLE = RegistryHelper.registerItem(ITEMS, "focus_portable_hole", PortableHoleFocus::new, FocusItem::properties);
    public static final DeferredItem<PechFocus> FOCUS_PECH = RegistryHelper.registerItem(ITEMS, "focus_pech", PechFocus::new, FocusItem::properties);
    public static final DeferredItem<WardingFocus> FOCUS_WARDING = RegistryHelper.registerItem(ITEMS, "focus_warding", WardingFocus::new, FocusItem::properties);
    public static final DeferredItem<PrimalFocus> FOCUS_PRIMAL = RegistryHelper.registerItem(ITEMS, "focus_primal", PrimalFocus::new, FocusItem::properties);

    public static final DeferredItem<ThaumiumSwordItem> THAUMIUM_SWORD = RegistryHelper.registerItem(ITEMS, "thaumium_sword", ThaumiumSwordItem::new, properties -> Registration.sword(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_TOOL, 3.0F, -2.4F));
    public static final DeferredItem<ThaumiumPickaxeItem> THAUMIUM_PICKAXE = RegistryHelper.registerItem(ITEMS, "thaumium_pickaxe", ThaumiumPickaxeItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_TOOL, 1.0F, -2.8F));
    public static final DeferredItem<ThaumiumAxeItem> THAUMIUM_AXE = RegistryHelper.registerItem(ITEMS, "thaumium_axe", ThaumiumAxeItem::new, properties -> Registration.axe(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_TOOL, 2.0F, -3.0F));
    public static final DeferredItem<ThaumiumShovelItem> THAUMIUM_SHOVEL = RegistryHelper.registerItem(ITEMS, "thaumium_shovel", ThaumiumShovelItem::new, properties -> Registration.shovel(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_TOOL, 0.0F, -3.0F));
    public static final DeferredItem<ThaumiumHoeItem> THAUMIUM_HOE = RegistryHelper.registerItem(ITEMS, "thaumium_hoe", ThaumiumHoeItem::new, properties -> Registration.hoe(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_TOOL, -2.0F, -1.0F));
    public static final DeferredItem<VoidSwordItem> VOID_SWORD = RegistryHelper.registerItem(ITEMS, "void_sword", VoidSwordItem::new, properties -> Registration.sword(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_TOOL, 3.0F, -2.4F));
    public static final DeferredItem<VoidPickaxeItem> VOID_PICKAXE = RegistryHelper.registerItem(ITEMS, "void_pickaxe", VoidPickaxeItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_TOOL, 1.0F, -2.8F));
    public static final DeferredItem<VoidAxeItem> VOID_AXE = RegistryHelper.registerItem(ITEMS, "void_axe", VoidAxeItem::new, properties -> Registration.axe(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_TOOL, 2.0F, -3.0F));
    public static final DeferredItem<VoidShovelItem> VOID_SHOVEL = RegistryHelper.registerItem(ITEMS, "void_shovel", VoidShovelItem::new, properties -> Registration.shovel(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_TOOL, 0.0F, -3.0F));
    public static final DeferredItem<VoidHoeItem> VOID_HOE = RegistryHelper.registerItem(ITEMS, "void_hoe", VoidHoeItem::new, properties -> Registration.hoe(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_TOOL, -3.0F, -1.0F));
    public static final DeferredItem<ElementalSwordItem> ELEMENTAL_SWORD = RegistryHelper.registerItem(ITEMS, "elemental_sword", ElementalSwordItem::new, properties -> Registration.sword(properties.rarity(Rarity.RARE), TcMaterials.ELEMENTAL_TOOL, 3.0F, -2.4F));
    public static final DeferredItem<ElementalPickaxeItem> ELEMENTAL_PICKAXE = RegistryHelper.registerItem(ITEMS, "elemental_pickaxe", ElementalPickaxeItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.RARE), TcMaterials.ELEMENTAL_TOOL, 1.0F, -2.8F));
    public static final DeferredItem<ElementalAxeItem> ELEMENTAL_AXE = RegistryHelper.registerItem(ITEMS, "elemental_axe", ElementalAxeItem::new, properties -> Registration.axe(properties.rarity(Rarity.RARE), TcMaterials.ELEMENTAL_TOOL, 2.0F, -3.0F));
    public static final DeferredItem<ElementalShovelItem> ELEMENTAL_SHOVEL = RegistryHelper.registerItem(ITEMS, "elemental_shovel", ElementalShovelItem::new, properties -> Registration.shovel(properties.rarity(Rarity.RARE), TcMaterials.ELEMENTAL_TOOL, 0.0F, -3.0F));
    public static final DeferredItem<ElementalHoeItem> ELEMENTAL_HOE = RegistryHelper.registerItem(ITEMS, "elemental_hoe", ElementalHoeItem::new, properties -> Registration.hoe(properties.rarity(Rarity.RARE), TcMaterials.ELEMENTAL_TOOL, -3.0F, -1.0F));
    public static final DeferredItem<thaumcraft.ultimate.AwakenedIchorSwordItem> AWAKENED_ICHOR_SWORD = RegistryHelper.registerItem(ITEMS, "awakened_ichor_sword", thaumcraft.ultimate.AwakenedIchorSwordItem::new, properties -> Registration.sword(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 5.0F, -2.2F));
    public static final DeferredItem<thaumcraft.ultimate.AwakenedIchorPickaxeItem> AWAKENED_ICHOR_PICKAXE = RegistryHelper.registerItem(ITEMS, "awakened_ichor_pickaxe", thaumcraft.ultimate.AwakenedIchorPickaxeItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 2.0F, -2.6F));
    public static final DeferredItem<thaumcraft.ultimate.AwakenedIchorAxeItem> AWAKENED_ICHOR_AXE = RegistryHelper.registerItem(ITEMS, "awakened_ichor_axe", thaumcraft.ultimate.AwakenedIchorAxeItem::new, properties -> Registration.axe(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 4.0F, -2.8F));
    public static final DeferredItem<thaumcraft.ultimate.AwakenedIchorShovelItem> AWAKENED_ICHOR_SHOVEL = RegistryHelper.registerItem(ITEMS, "awakened_ichor_shovel", thaumcraft.ultimate.AwakenedIchorShovelItem::new, properties -> Registration.shovel(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 1.0F, -2.8F));
    public static final DeferredItem<thaumcraft.ultimate.CrimsonIchorSwordItem> CRIMSON_ICHOR_SWORD = RegistryHelper.registerItem(ITEMS, "crimson_ichor_sword", thaumcraft.ultimate.CrimsonIchorSwordItem::new, properties -> Registration.sword(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_ICHOR_TOOL, 11.0F, -1.8F));
    public static final DeferredItem<thaumcraft.ultimate.CrimsonIchorPickaxeItem> CRIMSON_ICHOR_PICKAXE = RegistryHelper.registerItem(ITEMS, "crimson_ichor_pickaxe", thaumcraft.ultimate.CrimsonIchorPickaxeItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_ICHOR_TOOL, 4.0F, -2.4F));
    public static final DeferredItem<thaumcraft.ultimate.CrimsonIchorAxeItem> CRIMSON_ICHOR_AXE = RegistryHelper.registerItem(ITEMS, "crimson_ichor_axe", thaumcraft.ultimate.CrimsonIchorAxeItem::new, properties -> Registration.axe(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_ICHOR_TOOL, 9.0F, -2.6F));
    public static final DeferredItem<thaumcraft.ultimate.CrimsonIchorShovelItem> CRIMSON_ICHOR_SHOVEL = RegistryHelper.registerItem(ITEMS, "crimson_ichor_shovel", thaumcraft.ultimate.CrimsonIchorShovelItem::new, properties -> Registration.shovel(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_ICHOR_TOOL, 2.0F, -2.6F));
    public static final DeferredItem<thaumcraft.ultimate.PrimordialSwordItem> PRIMORDIAL_SWORD = RegistryHelper.registerItem(ITEMS, "primordial_sword", thaumcraft.ultimate.PrimordialSwordItem::new, properties -> Registration.sword(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 5.0F, -2.2F));
    public static final DeferredItem<thaumcraft.ultimate.PrimordialHammerItem> PRIMORDIAL_HAMMER = RegistryHelper.registerItem(ITEMS, "primordial_hammer", thaumcraft.ultimate.PrimordialHammerItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 2.0F, -2.8F));
    public static final DeferredItem<thaumcraft.ultimate.PrimordialAxeItem> PRIMORDIAL_AXE = RegistryHelper.registerItem(ITEMS, "primordial_axe", thaumcraft.ultimate.PrimordialAxeItem::new, properties -> Registration.axe(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 5.0F, -2.9F));
    public static final DeferredItem<thaumcraft.ultimate.PrimalBladeItem> PRIMAL_BLADE = RegistryHelper.registerItem(ITEMS, "primal_blade", thaumcraft.ultimate.PrimalBladeItem::new, properties -> Registration.sword(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 6.0F, -2.1F));
    public static final DeferredItem<thaumcraft.ultimate.ThaumicDisassemblerItem> THAUMIC_DISASSEMBLER = RegistryHelper.registerItem(ITEMS, "thaumic_disassembler", thaumcraft.ultimate.ThaumicDisassemblerItem::new, properties -> Registration.pickaxe(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_TOOL, 3.0F, -2.6F));
    public static final DeferredItem<CrimsonBladeItem> CRIMSON_BLADE = RegistryHelper.registerItem(ITEMS, "crimson_blade", CrimsonBladeItem::new, properties -> Registration.sword(properties.rarity(Rarity.RARE), TcMaterials.CRIMSON_VOID_TOOL, 3.0F, -2.4F));
    public static final DeferredItem<PrimalCrusherItem> PRIMAL_CRUSHER = RegistryHelper.registerItem(ITEMS, "primal_crusher", PrimalCrusherItem::new, properties -> Registration.pickaxeAndShovel(properties.rarity(Rarity.EPIC), TcMaterials.PRIMAL_VOID_TOOL, 2.5F, -2.8F));
    public static final DeferredItem<BoneBowItem> BONE_BOW = RegistryHelper.registerItem(ITEMS, "bone_bow", BoneBowItem::new, properties -> properties.durability(512).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<PrimalArrowItem> AIR_ARROW = RegistryHelper.registerItem(ITEMS, "air_arrow", properties -> new PrimalArrowItem(properties, 0));
    public static final DeferredItem<PrimalArrowItem> FIRE_ARROW = RegistryHelper.registerItem(ITEMS, "fire_arrow", properties -> new PrimalArrowItem(properties, 1));
    public static final DeferredItem<PrimalArrowItem> WATER_ARROW = RegistryHelper.registerItem(ITEMS, "water_arrow", properties -> new PrimalArrowItem(properties, 2));
    public static final DeferredItem<PrimalArrowItem> EARTH_ARROW = RegistryHelper.registerItem(ITEMS, "earth_arrow", properties -> new PrimalArrowItem(properties, 3));
    public static final DeferredItem<PrimalArrowItem> ORDER_ARROW = RegistryHelper.registerItem(ITEMS, "order_arrow", properties -> new PrimalArrowItem(properties, 4));
    public static final DeferredItem<PrimalArrowItem> ENTROPY_ARROW = RegistryHelper.registerItem(ITEMS, "entropy_arrow", properties -> new PrimalArrowItem(properties, 5));

    public static final DeferredItem<ThaumiumArmorItem> THAUMIUM_HELMET = RegistryHelper.registerItem(ITEMS, "thaumium_helmet", properties -> new ThaumiumArmorItem(TcMaterials.THAUMIUM_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.IchorArmorItem> ICHOR_HELMET = RegistryHelper.registerItem(ITEMS, "ichor_helmet", properties -> new thaumcraft.ultimate.IchorArmorItem(TcMaterials.ICHOR_ARMOR, ArmorSlot.HELMET, 5, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.IchorArmorItem> ICHOR_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "ichor_chestplate", properties -> new thaumcraft.ultimate.IchorArmorItem(TcMaterials.ICHOR_ARMOR, ArmorSlot.CHESTPLATE, 6, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<thaumcraft.ultimate.IchorArmorItem> ICHOR_LEGGINGS = RegistryHelper.registerItem(ITEMS, "ichor_leggings", properties -> new thaumcraft.ultimate.IchorArmorItem(TcMaterials.ICHOR_ARMOR, ArmorSlot.LEGGINGS, 5, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<thaumcraft.ultimate.IchorArmorItem> ICHOR_BOOTS = RegistryHelper.registerItem(ITEMS, "ichor_boots", properties -> new thaumcraft.ultimate.IchorArmorItem(TcMaterials.ICHOR_ARMOR, ArmorSlot.BOOTS, 4, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ICHOR_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<thaumcraft.ultimate.UltimateIchorArmorItem> ULTIMATE_ICHOR_HELMET = RegistryHelper.registerItem(ITEMS, "ultimate_ichor_helmet", properties -> new thaumcraft.ultimate.UltimateIchorArmorItem(TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.HELMET, 8, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.UltimateIchorArmorItem> ULTIMATE_ICHOR_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "ultimate_ichor_chestplate", properties -> new thaumcraft.ultimate.UltimateIchorArmorItem(TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.CHESTPLATE, 8, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<thaumcraft.ultimate.UltimateIchorArmorItem> ULTIMATE_ICHOR_LEGGINGS = RegistryHelper.registerItem(ITEMS, "ultimate_ichor_leggings", properties -> new thaumcraft.ultimate.UltimateIchorArmorItem(TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.LEGGINGS, 7, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<thaumcraft.ultimate.UltimateIchorArmorItem> ULTIMATE_ICHOR_BOOTS = RegistryHelper.registerItem(ITEMS, "ultimate_ichor_boots", properties -> new thaumcraft.ultimate.UltimateIchorArmorItem(TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.BOOTS, 7, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ULTIMATE_ICHOR_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<thaumcraft.ultimate.ShadowFortressArmorItem> SHADOW_FORTRESS_HELMET = RegistryHelper.registerItem(ITEMS, "shadow_fortress_helmet", properties -> new thaumcraft.ultimate.ShadowFortressArmorItem(TcMaterials.SHADOW_FORTRESS_ARMOR, ArmorSlot.HELMET, 5, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.SHADOW_FORTRESS_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.ShadowFortressArmorItem> SHADOW_FORTRESS_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "shadow_fortress_chestplate", properties -> new thaumcraft.ultimate.ShadowFortressArmorItem(TcMaterials.SHADOW_FORTRESS_ARMOR, ArmorSlot.CHESTPLATE, 5, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.SHADOW_FORTRESS_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<thaumcraft.ultimate.ShadowFortressArmorItem> SHADOW_FORTRESS_LEGGINGS = RegistryHelper.registerItem(ITEMS, "shadow_fortress_leggings", properties -> new thaumcraft.ultimate.ShadowFortressArmorItem(TcMaterials.SHADOW_FORTRESS_ARMOR, ArmorSlot.LEGGINGS, 5, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.SHADOW_FORTRESS_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<thaumcraft.ultimate.ShadowFortressArmorItem> VOIDWALKER_BOOTS = RegistryHelper.registerItem(ITEMS, "voidwalker_boots", properties -> new thaumcraft.ultimate.ShadowFortressArmorItem(TcMaterials.SHADOW_FORTRESS_BOOTS_ARMOR, ArmorSlot.BOOTS, 5, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.SHADOW_FORTRESS_BOOTS_ARMOR, ArmorSlot.BOOTS));
    // === Thaumic Dyes / Ancient Runic Armor Sets ===
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> RUNIC_GUARDIAN_HELMET = RegistryHelper.registerItem(ITEMS, "runic_guardian_helmet", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.RUNIC_GUARDIAN, TcMaterials.RUNIC_GUARDIAN_ARMOR, ArmorSlot.HELMET, 6, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.RUNIC_GUARDIAN_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> RUNIC_GUARDIAN_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "runic_guardian_chestplate", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.RUNIC_GUARDIAN, TcMaterials.RUNIC_GUARDIAN_ARMOR, ArmorSlot.CHESTPLATE, 6, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.RUNIC_GUARDIAN_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> RUNIC_GUARDIAN_LEGGINGS = RegistryHelper.registerItem(ITEMS, "runic_guardian_leggings", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.RUNIC_GUARDIAN, TcMaterials.RUNIC_GUARDIAN_ARMOR, ArmorSlot.LEGGINGS, 6, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.RUNIC_GUARDIAN_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> RUNIC_GUARDIAN_BOOTS = RegistryHelper.registerItem(ITEMS, "runic_guardian_boots", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.RUNIC_GUARDIAN, TcMaterials.RUNIC_GUARDIAN_BOOTS_ARMOR, ArmorSlot.BOOTS, 6, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.RUNIC_GUARDIAN_BOOTS_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> CRIMSON_PALADIN_HELMET = RegistryHelper.registerItem(ITEMS, "crimson_paladin_helmet", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.CRIMSON_PALADIN, TcMaterials.CRIMSON_PALADIN_ARMOR, ArmorSlot.HELMET, 2, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_PALADIN_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> CRIMSON_PALADIN_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "crimson_paladin_chestplate", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.CRIMSON_PALADIN, TcMaterials.CRIMSON_PALADIN_ARMOR, ArmorSlot.CHESTPLATE, 2, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_PALADIN_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> CRIMSON_PALADIN_LEGGINGS = RegistryHelper.registerItem(ITEMS, "crimson_paladin_leggings", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.CRIMSON_PALADIN, TcMaterials.CRIMSON_PALADIN_ARMOR, ArmorSlot.LEGGINGS, 2, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_PALADIN_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> CRIMSON_PALADIN_BOOTS = RegistryHelper.registerItem(ITEMS, "crimson_paladin_boots", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.CRIMSON_PALADIN, TcMaterials.CRIMSON_PALADIN_BOOTS_ARMOR, ArmorSlot.BOOTS, 2, 3, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.CRIMSON_PALADIN_BOOTS_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> ARCHMAGE_HOOD = RegistryHelper.registerItem(ITEMS, "archmage_hood", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.ARCHMAGE, TcMaterials.ARCHMAGE_ARMOR, ArmorSlot.HELMET, 2, 9, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ARCHMAGE_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> ARCHMAGE_ROBE = RegistryHelper.registerItem(ITEMS, "archmage_robe", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.ARCHMAGE, TcMaterials.ARCHMAGE_ARMOR, ArmorSlot.CHESTPLATE, 2, 10, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ARCHMAGE_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> ARCHMAGE_LEGGINGS = RegistryHelper.registerItem(ITEMS, "archmage_leggings", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.ARCHMAGE, TcMaterials.ARCHMAGE_ARMOR, ArmorSlot.LEGGINGS, 2, 9, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ARCHMAGE_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<thaumcraft.ultimate.RunicArmorSetItem> ARCHMAGE_BOOTS = RegistryHelper.registerItem(ITEMS, "archmage_boots", properties -> new thaumcraft.ultimate.RunicArmorSetItem(thaumcraft.ultimate.RunicArmorSetItem.SetKind.ARCHMAGE, TcMaterials.ARCHMAGE_BOOTS_ARMOR, ArmorSlot.BOOTS, 2, 7, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.ARCHMAGE_BOOTS_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<ThaumiumArmorItem> THAUMIUM_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "thaumium_chestplate", properties -> new ThaumiumArmorItem(TcMaterials.THAUMIUM_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<ThaumiumArmorItem> THAUMIUM_LEGGINGS = RegistryHelper.registerItem(ITEMS, "thaumium_leggings", properties -> new ThaumiumArmorItem(TcMaterials.THAUMIUM_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<ThaumiumArmorItem> THAUMIUM_BOOTS = RegistryHelper.registerItem(ITEMS, "thaumium_boots", properties -> new ThaumiumArmorItem(TcMaterials.THAUMIUM_ARMOR, ArmorSlot.BOOTS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.THAUMIUM_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<RobeArmorItem> ROBE_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "robe_chestplate", properties -> new RobeArmorItem(TcMaterials.ROBE_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.ROBE_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<RobeArmorItem> ROBE_LEGGINGS = RegistryHelper.registerItem(ITEMS, "robe_leggings", properties -> new RobeArmorItem(TcMaterials.ROBE_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.ROBE_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<RobeArmorItem> ROBE_BOOTS = RegistryHelper.registerItem(ITEMS, "robe_boots", properties -> new RobeArmorItem(TcMaterials.ROBE_ARMOR, ArmorSlot.BOOTS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.ROBE_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<TravellerBootsItem> BOOTS_TRAVELLER = RegistryHelper.registerItem(ITEMS, "boots_traveller", properties -> new TravellerBootsItem(TcMaterials.TRAVELLER_ARMOR, ArmorSlot.BOOTS, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.TRAVELLER_ARMOR, ArmorSlot.BOOTS).durability(350));
    public static final DeferredItem<HoverHarnessItem> HOVER_HARNESS = RegistryHelper.registerItem(ITEMS, "hover_harness", properties -> new HoverHarnessItem(TcMaterials.HARNESS_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.HARNESS_ARMOR, ArmorSlot.CHESTPLATE).durability(400));
    public static final DeferredItem<FortressArmorItem> FORTRESS_HELMET = RegistryHelper.registerItem(ITEMS, "fortress_helmet", properties -> new FortressArmorItem(TcMaterials.FORTRESS_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.FORTRESS_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<FortressArmorItem> FORTRESS_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "fortress_chestplate", properties -> new FortressArmorItem(TcMaterials.FORTRESS_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.FORTRESS_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<FortressArmorItem> FORTRESS_LEGGINGS = RegistryHelper.registerItem(ITEMS, "fortress_leggings", properties -> new FortressArmorItem(TcMaterials.FORTRESS_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.FORTRESS_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<VoidArmorItem> VOID_HELMET = RegistryHelper.registerItem(ITEMS, "void_helmet", properties -> new VoidArmorItem(TcMaterials.VOID_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<VoidArmorItem> VOID_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "void_chestplate", properties -> new VoidArmorItem(TcMaterials.VOID_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<VoidArmorItem> VOID_LEGGINGS = RegistryHelper.registerItem(ITEMS, "void_leggings", properties -> new VoidArmorItem(TcMaterials.VOID_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<VoidArmorItem> VOID_BOOTS = RegistryHelper.registerItem(ITEMS, "void_boots", properties -> new VoidArmorItem(TcMaterials.VOID_ARMOR, ArmorSlot.BOOTS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.VOID_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<VoidRobeArmorItem> VOID_ROBE_HELMET = RegistryHelper.registerItem(ITEMS, "void_robe_helmet", properties -> new VoidRobeArmorItem(TcMaterials.VOID_ROBE_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.VOID_ROBE_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<VoidRobeArmorItem> VOID_ROBE_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "void_robe_chestplate", properties -> new VoidRobeArmorItem(TcMaterials.VOID_ROBE_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.VOID_ROBE_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<VoidRobeArmorItem> VOID_ROBE_LEGGINGS = RegistryHelper.registerItem(ITEMS, "void_robe_leggings", properties -> new VoidRobeArmorItem(TcMaterials.VOID_ROBE_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.EPIC), TcMaterials.VOID_ROBE_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<CultistRobeArmorItem> CRIMSON_CULT_HOOD = RegistryHelper.registerItem(ITEMS, "crimson_cult_hood", properties -> new CultistRobeArmorItem(TcMaterials.CULTIST_ROBE_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_ROBE_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<CultistRobeArmorItem> CRIMSON_CULT_ROBE = RegistryHelper.registerItem(ITEMS, "crimson_cult_robe", properties -> new CultistRobeArmorItem(TcMaterials.CULTIST_ROBE_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_ROBE_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<CultistRobeArmorItem> CRIMSON_CULT_LEGGINGS = RegistryHelper.registerItem(ITEMS, "crimson_cult_leggings", properties -> new CultistRobeArmorItem(TcMaterials.CULTIST_ROBE_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_ROBE_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<CultistBootsItem> CRIMSON_CULT_BOOTS = RegistryHelper.registerItem(ITEMS, "crimson_cult_boots", properties -> new CultistBootsItem(TcMaterials.CULTIST_BOOTS_ARMOR, ArmorSlot.BOOTS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_BOOTS_ARMOR, ArmorSlot.BOOTS));
    public static final DeferredItem<CultistPlateArmorItem> CRIMSON_CULT_HELM = RegistryHelper.registerItem(ITEMS, "crimson_cult_helm", properties -> new CultistPlateArmorItem(TcMaterials.CULTIST_PLATE_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_PLATE_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<CultistPlateArmorItem> CRIMSON_CULT_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "crimson_cult_chestplate", properties -> new CultistPlateArmorItem(TcMaterials.CULTIST_PLATE_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_PLATE_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<CultistPlateArmorItem> CRIMSON_CULT_GREAVES = RegistryHelper.registerItem(ITEMS, "crimson_cult_greaves", properties -> new CultistPlateArmorItem(TcMaterials.CULTIST_PLATE_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.UNCOMMON), TcMaterials.CULTIST_PLATE_ARMOR, ArmorSlot.LEGGINGS));
    public static final DeferredItem<CultistLeaderArmorItem> CRIMSON_PRAETOR_HELM = RegistryHelper.registerItem(ITEMS, "crimson_praetor_helm", properties -> new CultistLeaderArmorItem(TcMaterials.CULTIST_LEADER_ARMOR, ArmorSlot.HELMET, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.CULTIST_LEADER_ARMOR, ArmorSlot.HELMET));
    public static final DeferredItem<CultistLeaderArmorItem> CRIMSON_PRAETOR_CHESTPLATE = RegistryHelper.registerItem(ITEMS, "crimson_praetor_chestplate", properties -> new CultistLeaderArmorItem(TcMaterials.CULTIST_LEADER_ARMOR, ArmorSlot.CHESTPLATE, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.CULTIST_LEADER_ARMOR, ArmorSlot.CHESTPLATE));
    public static final DeferredItem<CultistLeaderArmorItem> CRIMSON_PRAETOR_GREAVES = RegistryHelper.registerItem(ITEMS, "crimson_praetor_greaves", properties -> new CultistLeaderArmorItem(TcMaterials.CULTIST_LEADER_ARMOR, ArmorSlot.LEGGINGS, properties), properties -> Registration.armor(properties.rarity(Rarity.RARE), TcMaterials.CULTIST_LEADER_ARMOR, ArmorSlot.LEGGINGS));

    public static final DeferredItem<BaubleBlankItem> MUNDANE_AMULET = RegistryHelper.registerItem(ITEMS, "mundane_amulet", properties -> new BaubleBlankItem(properties, 0), properties -> properties.stacksTo(1).rarity(Rarity.COMMON));
    public static final DeferredItem<BaubleBlankItem> MUNDANE_RING = RegistryHelper.registerItem(ITEMS, "mundane_ring", properties -> new BaubleBlankItem(properties, 1), properties -> properties.stacksTo(1).rarity(Rarity.COMMON));
    public static final DeferredItem<BaubleBlankItem> MUNDANE_BELT = RegistryHelper.registerItem(ITEMS, "mundane_belt", properties -> new BaubleBlankItem(properties, 2), properties -> properties.stacksTo(1).rarity(Rarity.COMMON));
    public static final DeferredItem<BaubleBlankItem> APPRENTICE_RING_AIR = RegistryHelper.registerItem(ITEMS, "apprentice_ring_air", properties -> new BaubleBlankItem(properties, 3), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BaubleBlankItem> APPRENTICE_RING_EARTH = RegistryHelper.registerItem(ITEMS, "apprentice_ring_earth", properties -> new BaubleBlankItem(properties, 4), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BaubleBlankItem> APPRENTICE_RING_FIRE = RegistryHelper.registerItem(ITEMS, "apprentice_ring_fire", properties -> new BaubleBlankItem(properties, 5), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BaubleBlankItem> APPRENTICE_RING_WATER = RegistryHelper.registerItem(ITEMS, "apprentice_ring_water", properties -> new BaubleBlankItem(properties, 6), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BaubleBlankItem> APPRENTICE_RING_ORDER = RegistryHelper.registerItem(ITEMS, "apprentice_ring_order", properties -> new BaubleBlankItem(properties, 7), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<BaubleBlankItem> APPRENTICE_RING_ENTROPY = RegistryHelper.registerItem(ITEMS, "apprentice_ring_entropy", properties -> new BaubleBlankItem(properties, 8), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RunicAmuletItem> RUNIC_SHIELDING_AMULET = RegistryHelper.registerItem(ITEMS, "runic_shielding_amulet", properties -> new RunicAmuletItem(properties, 0), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<RunicAmuletItem> EMERGENCY_SHIELDING_AMULET = RegistryHelper.registerItem(ITEMS, "emergency_shielding_amulet", properties -> new RunicAmuletItem(properties, 1), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<RunicRingItem> PROTECTION_RING = RegistryHelper.registerItem(ITEMS, "protection_ring", properties -> new RunicRingItem(properties, 0), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<RunicRingItem> RUNIC_SHIELDING_RING = RegistryHelper.registerItem(ITEMS, "runic_shielding_ring", properties -> new RunicRingItem(properties, 1), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<RunicRingItem> CHARGED_SHIELDING_RING = RegistryHelper.registerItem(ITEMS, "charged_shielding_ring", properties -> new RunicRingItem(properties, 2), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<RunicRingItem> REVITALIZING_SHIELDING_RING = RegistryHelper.registerItem(ITEMS, "revitalizing_shielding_ring", properties -> new RunicRingItem(properties, 3), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<RunicGirdleItem> RUNIC_SHIELDING_GIRDLE = RegistryHelper.registerItem(ITEMS, "runic_shielding_girdle", properties -> new RunicGirdleItem(properties, 0), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<RunicGirdleItem> KINETIC_SHIELDING_GIRDLE = RegistryHelper.registerItem(ITEMS, "kinetic_shielding_girdle", properties -> new RunicGirdleItem(properties, 1), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<VisAmuletItem> VIS_STONE = RegistryHelper.registerItem(ITEMS, "vis_stone", properties -> new VisAmuletItem(properties, true), properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<VisAmuletItem> VIS_AMULET = RegistryHelper.registerItem(ITEMS, "vis_amulet", properties -> new VisAmuletItem(properties, false), properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<HoverGirdleItem> THAUMOSTATIC_GIRDLE = RegistryHelper.registerItem(ITEMS, "thaumostatic_girdle", HoverGirdleItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));


    public static final DeferredItem<ArcaneKeyItem> IRON_ARCANE_KEY = RegistryHelper.registerItem(ITEMS, "iron_arcane_key", properties -> new ArcaneKeyItem(properties, OwnedBlockEntity.IRON), properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<ArcaneKeyItem> GOLD_ARCANE_KEY = RegistryHelper.registerItem(ITEMS, "gold_arcane_key", properties -> new ArcaneKeyItem(properties, OwnedBlockEntity.GOLD), properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<thaumcraft.device.HandMirrorItem> HAND_MIRROR = RegistryHelper.registerItem(ITEMS, "hand_mirror", thaumcraft.device.HandMirrorItem::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<thaumcraft.device.ResonatorItem> ESSENTIA_RESONATOR = RegistryHelper.registerItem(ITEMS, "essentia_resonator", thaumcraft.device.ResonatorItem::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SINISTER_LODESTONE = RegistryHelper.registerItem(ITEMS, "sinister_lodestone", Item::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE));


    private ModItems() {
    }

    private static DeferredItem<Item> nugget(String name) {
        return RegistryHelper.registerSimpleItem(ITEMS, name, properties -> Registration.food(properties, 1, 0.3F, false, 0.5F));
    }

    private static <T extends Mob> DeferredItem<SpawnEggItem> spawnEgg(
        String name,
        DeferredHolder<EntityType<?>, EntityType<T>> entityType,
        int backgroundColor,
        int highlightColor
    ) {
        Supplier<? extends EntityType<? extends Mob>> type = entityType::get;
        return RegistryHelper.registerItem(ITEMS, name, properties -> new DeferredSpawnEggItem(type, backgroundColor, highlightColor, properties));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
