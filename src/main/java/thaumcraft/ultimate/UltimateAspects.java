package thaumcraft.ultimate;

import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectRegistrar;
import thaumcraft.aspect.AspectRegistry;

/**
 * Registers Thaumcraft aspects for all Thaumcraft Ultimate blocks, items, relics,
 * integrated addon gear (KAMI, Thaumic Horizons, Witching Gadgets, Tainted Magic),
 * and the Avatar of the Aura boss so Thaumometer scanning, TC Inventory Scanning,
 * Alchemical Furnace smelting, and external addons all work seamlessly together.
 */
public final class UltimateAspects extends AspectRegistrar {
    public UltimateAspects(AspectRegistry registry) {
        super(registry);
    }

    public void registerAll() {
        // === Astral, Ichor & Creation Wand Parts ===
        register("thaumcraft:inert_ultimate_astral_wand_cap", tags().add(Aspect.METAL, 4).add(Aspect.CRYSTAL, 4).add(Aspect.ORDER, 4));
        register("thaumcraft:ultimate_astral_wand_cap", tags().add(Aspect.AURA, 8).add(Aspect.MAGIC, 8).add(Aspect.ORDER, 6).add(Aspect.CRYSTAL, 4));
        register("thaumcraft:ultimate_astral_rod", tags().add(Aspect.AURA, 12).add(Aspect.MAGIC, 10).add(Aspect.LIGHT, 8).add(Aspect.ORDER, 8));
        register("thaumcraft:ultimate_astral_staff_core", tags().add(Aspect.AURA, 20).add(Aspect.MAGIC, 16).add(Aspect.LIGHT, 12).add(Aspect.ORDER, 12));

        register("thaumcraft:ichor", tags().add(Aspect.AURA, 16).add(Aspect.MAGIC, 16).add(Aspect.ENERGY, 12).add(Aspect.LIGHT, 8));
        register("thaumcraft:ichor_cloth", tags().add(Aspect.CLOTH, 8).add(Aspect.MAGIC, 12).add(Aspect.AURA, 8).add(Aspect.ORDER, 6));
        register("thaumcraft:ichor_ingot", tags().add(Aspect.METAL, 10).add(Aspect.MAGIC, 14).add(Aspect.AURA, 12).add(Aspect.CRYSTAL, 8));
        register("thaumcraft:inert_ultimate_ichor_wand_cap", tags().add(Aspect.METAL, 8).add(Aspect.MAGIC, 10).add(Aspect.ORDER, 8));
        register("thaumcraft:ultimate_ichor_wand_cap", tags().add(Aspect.AURA, 16).add(Aspect.MAGIC, 16).add(Aspect.ENERGY, 12).add(Aspect.ORDER, 10));
        register("thaumcraft:ultimate_ichor_rod", tags().add(Aspect.AURA, 24).add(Aspect.MAGIC, 20).add(Aspect.ENERGY, 16).add(Aspect.LIGHT, 12));
        register("thaumcraft:ultimate_ichor_staff_core", tags().add(Aspect.AURA, 36).add(Aspect.MAGIC, 28).add(Aspect.ENERGY, 24).add(Aspect.ORDER, 16));

        register("thaumcraft:primal_aura_heart", tags().add(Aspect.AURA, 32).add(Aspect.ELDRITCH, 24).add(Aspect.ENERGY, 24).add(Aspect.MAGIC, 24));
        register("thaumcraft:inert_ultimate_creation_wand_cap", tags().add(Aspect.METAL, 12).add(Aspect.AURA, 16).add(Aspect.ORDER, 12));
        register("thaumcraft:ultimate_creation_wand_cap", tags().add(Aspect.AURA, 28).add(Aspect.MAGIC, 24).add(Aspect.ORDER, 20).add(Aspect.ENERGY, 16));
        register("thaumcraft:ultimate_creation_rod", tags().add(Aspect.AURA, 40).add(Aspect.MAGIC, 32).add(Aspect.LIGHT, 24).add(Aspect.ENERGY, 24));
        register("thaumcraft:ultimate_creation_staff_core", tags().add(Aspect.AURA, 56).add(Aspect.MAGIC, 44).add(Aspect.LIGHT, 32).add(Aspect.ENERGY, 32));

        // === KAMI Tools, Armor & Relics ===
        register("thaumcraft:awakened_ichor_sword", tags().add(Aspect.WEAPON, 20).add(Aspect.FIRE, 12).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:awakened_ichor_pickaxe", tags().add(Aspect.MINE, 20).add(Aspect.EARTH, 12).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:awakened_ichor_axe", tags().add(Aspect.TREE, 16).add(Aspect.TOOL, 16).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:awakened_ichor_shovel", tags().add(Aspect.EARTH, 16).add(Aspect.TOOL, 16).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:ichor_helmet", tags().add(Aspect.ARMOR, 16).add(Aspect.SENSES, 12).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:ichor_chestplate", tags().add(Aspect.ARMOR, 24).add(Aspect.FLIGHT, 16).add(Aspect.MAGIC, 16).add(Aspect.AURA, 16));
        register("thaumcraft:ichor_leggings", tags().add(Aspect.ARMOR, 20).add(Aspect.FIRE, 12).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:ichor_boots", tags().add(Aspect.ARMOR, 16).add(Aspect.TRAVEL, 16).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:ichor_pouch", tags().add(Aspect.VOID, 16).add(Aspect.CLOTH, 12).add(Aspect.GREED, 10).add(Aspect.MAGIC, 12));
        register("thaumcraft:black_hole_talisman", tags().add(Aspect.VOID, 28).add(Aspect.DARKNESS, 16).add(Aspect.GREED, 12).add(Aspect.MAGIC, 16));
        register("thaumcraft:sky_pearl", tags().add(Aspect.TRAVEL, 16).add(Aspect.AIR, 12).add(Aspect.ORDER, 8));

        // === Machines & Blocks ===
        register("thaumcraft:osmotic_enchanter", tags().add(Aspect.MAGIC, 20).add(Aspect.MIND, 16).add(Aspect.ORDER, 12).add(Aspect.AURA, 10));
        register("thaumcraft:celestial_gateway", tags().add(Aspect.TRAVEL, 20).add(Aspect.AIR, 16).add(Aspect.ORDER, 12).add(Aspect.AURA, 12));
        register("thaumcraft:node_breeder", tags().add(Aspect.AURA, 24).add(Aspect.LIFE, 16).add(Aspect.EXCHANGE, 12).add(Aspect.MAGIC, 16));
        register("thaumcraft:node_transmuter", tags().add(Aspect.AURA, 20).add(Aspect.EXCHANGE, 16).add(Aspect.ORDER, 12).add(Aspect.MAGIC, 14));
        register("thaumcraft:node_feeder", tags().add(Aspect.AURA, 20).add(Aspect.HUNGER, 14).add(Aspect.ENERGY, 12).add(Aspect.MAGIC, 12));
        register("thaumcraft:transvector_dislocator", tags().add(Aspect.EXCHANGE, 16).add(Aspect.MOTION, 12).add(Aspect.MECHANISM, 12).add(Aspect.MAGIC, 10));
        register("thaumcraft:transvector_binder", tags().add(Aspect.EXCHANGE, 8).add(Aspect.ORDER, 8).add(Aspect.SENSES, 6));

        // === Thaumic Tinkerer Classic & KAMI Foci ===
        register("thaumcraft:focus_shadowbeam", tags().add(Aspect.DARKNESS, 16).add(Aspect.WEAPON, 12).add(Aspect.MAGIC, 12));
        register("thaumcraft:focus_xp_drain", tags().add(Aspect.MIND, 16).add(Aspect.AURA, 12).add(Aspect.EXCHANGE, 10));
        register("thaumcraft:focus_celestial_recall", tags().add(Aspect.TRAVEL, 16).add(Aspect.AIR, 12).add(Aspect.ORDER, 10));
        register("thaumcraft:focus_telekinesis", tags().add(Aspect.MOTION, 14).add(Aspect.AIR, 10).add(Aspect.MAGIC, 10));
        register("thaumcraft:focus_smelt", tags().add(Aspect.FIRE, 16).add(Aspect.CRAFT, 10).add(Aspect.MAGIC, 8));
        register("thaumcraft:focus_deflect", tags().add(Aspect.ARMOR, 14).add(Aspect.AIR, 10).add(Aspect.ORDER, 10));
        register("thaumcraft:focus_heal", tags().add(Aspect.HEAL, 16).add(Aspect.LIFE, 12).add(Aspect.ORDER, 8));

        // === Thaumic Horizons ===
        register("thaumcraft:curative_vat", tags().add(Aspect.HEAL, 20).add(Aspect.LIFE, 16).add(Aspect.FLESH, 12).add(Aspect.MAGIC, 12));
        register("thaumcraft:blood_syringe", tags().add(Aspect.LIFE, 6).add(Aspect.FLESH, 6).add(Aspect.CRYSTAL, 4));
        register("thaumcraft:awakened_blood", tags().add(Aspect.LIFE, 12).add(Aspect.FLESH, 10).add(Aspect.MAGIC, 8));
        register("thaumcraft:void_putty", tags().add(Aspect.VOID, 12).add(Aspect.TOOL, 10).add(Aspect.EXCHANGE, 10));
        register("thaumcraft:quicksilver_limbs", tags().add(Aspect.MOTION, 16).add(Aspect.AIR, 12).add(Aspect.FLESH, 10));
        register("thaumcraft:diamond_skin", tags().add(Aspect.ARMOR, 16).add(Aspect.CRYSTAL, 12).add(Aspect.EARTH, 10));
        register("thaumcraft:chameleon_skin", tags().add(Aspect.SENSES, 16).add(Aspect.DARKNESS, 12).add(Aspect.AIR, 10));
        register("thaumcraft:ender_heart", tags().add(Aspect.TRAVEL, 20).add(Aspect.ELDRITCH, 16).add(Aspect.LIFE, 16));
        register("thaumcraft:focus_containment", tags().add(Aspect.TRAP, 16).add(Aspect.SOUL, 12).add(Aspect.ORDER, 10));
        register("thaumcraft:focus_disintegration", tags().add(Aspect.ENTROPY, 16).add(Aspect.MINE, 14).add(Aspect.WEAPON, 10));
        register("thaumcraft:focus_illumination", tags().add(Aspect.LIGHT, 16).add(Aspect.FIRE, 10).add(Aspect.AIR, 8));

        // === Witching Gadgets ===
        register("thaumcraft:sauna_stove", tags().add(Aspect.HEAL, 16).add(Aspect.FIRE, 12).add(Aspect.WATER, 12).add(Aspect.ORDER, 10));
        register("thaumcraft:cloak_raven", tags().add(Aspect.FLIGHT, 14).add(Aspect.AIR, 12).add(Aspect.CLOTH, 10));
        register("thaumcraft:cloak_wolf", tags().add(Aspect.BEAST, 14).add(Aspect.WEAPON, 12).add(Aspect.CLOTH, 10));
        register("thaumcraft:cloak_storage", tags().add(Aspect.VOID, 14).add(Aspect.CLOTH, 12).add(Aspect.GREED, 10));
        register("thaumcraft:wg_ring_luck", tags().add(Aspect.GREED, 16).add(Aspect.MAGIC, 12).add(Aspect.ORDER, 8));
        register("thaumcraft:wg_vambrace_haste", tags().add(Aspect.MOTION, 16).add(Aspect.TOOL, 12).add(Aspect.AIR, 10));
        register("thaumcraft:wg_hungry_bag", tags().add(Aspect.HUNGER, 16).add(Aspect.VOID, 12).add(Aspect.GREED, 10));
        register("thaumcraft:primordial_sword", tags().add(Aspect.WEAPON, 20).add(Aspect.AURA, 14).add(Aspect.FIRE, 10).add(Aspect.ENTROPY, 10));
        register("thaumcraft:primordial_hammer", tags().add(Aspect.MINE, 20).add(Aspect.EARTH, 14).add(Aspect.FIRE, 10).add(Aspect.AURA, 12));
        register("thaumcraft:primordial_axe", tags().add(Aspect.TREE, 18).add(Aspect.TOOL, 16).add(Aspect.AIR, 10).add(Aspect.AURA, 12));

        // === Tainted Magic ===
        register("thaumcraft:shadow_metal_ingot", tags().add(Aspect.DARKNESS, 12).add(Aspect.METAL, 10).add(Aspect.VOID, 10));
        register("thaumcraft:shard_of_creation", tags().add(Aspect.AURA, 24).add(Aspect.ELDRITCH, 20).add(Aspect.MAGIC, 20).add(Aspect.ORDER, 12));
        register("thaumcraft:flyte_charm", tags().add(Aspect.FLIGHT, 24).add(Aspect.AIR, 20).add(Aspect.MAGIC, 16).add(Aspect.AURA, 12));
        register("thaumcraft:primal_blade", tags().add(Aspect.WEAPON, 24).add(Aspect.DARKNESS, 18).add(Aspect.ELDRITCH, 14).add(Aspect.AURA, 14));
        register("thaumcraft:thaumic_disassembler", tags().add(Aspect.TOOL, 22).add(Aspect.MINE, 20).add(Aspect.MECHANISM, 16).add(Aspect.DARKNESS, 12));
        register("thaumcraft:shadow_fortress_helmet", tags().add(Aspect.ARMOR, 18).add(Aspect.DARKNESS, 14).add(Aspect.SENSES, 12).add(Aspect.VOID, 10));
        register("thaumcraft:shadow_fortress_chestplate", tags().add(Aspect.ARMOR, 24).add(Aspect.DARKNESS, 16).add(Aspect.VOID, 14).add(Aspect.MAGIC, 12));
        register("thaumcraft:shadow_fortress_leggings", tags().add(Aspect.ARMOR, 20).add(Aspect.DARKNESS, 14).add(Aspect.VOID, 12).add(Aspect.METAL, 10));
        register("thaumcraft:voidwalker_boots", tags().add(Aspect.ARMOR, 16).add(Aspect.TRAVEL, 20).add(Aspect.VOID, 16).add(Aspect.MOTION, 14));
        register("thaumcraft:focus_dark_matter", tags().add(Aspect.DARKNESS, 20).add(Aspect.ENTROPY, 16).add(Aspect.VOID, 14));
        register("thaumcraft:focus_shockwave", tags().add(Aspect.AIR, 16).add(Aspect.MOTION, 16).add(Aspect.ENERGY, 12));
        register("thaumcraft:focus_taint_swarm", tags().add(Aspect.TAINT, 20).add(Aspect.POISON, 16).add(Aspect.ENTROPY, 12));

        // === Automagy ===
        register("thaumcraft:inventarium_core", tags().add(Aspect.MIND, 24).add(Aspect.VOID, 20).add(Aspect.ORDER, 16).add(Aspect.MAGIC, 16));
        register("thaumcraft:alchemical_boiler", tags().add(Aspect.WATER, 20).add(Aspect.FIRE, 16).add(Aspect.CRAFT, 12).add(Aspect.MECHANISM, 10));
        register("thaumcraft:thirsty_tank", tags().add(Aspect.WATER, 24).add(Aspect.PLANT, 16).add(Aspect.LIFE, 12).add(Aspect.VOID, 10));
        register("thaumcraft:mending_font", tags().add(Aspect.TOOL, 20).add(Aspect.HEAL, 16).add(Aspect.ORDER, 16).add(Aspect.MAGIC, 14));
        register("thaumcraft:crystalline_eye", tags().add(Aspect.SENSES, 16).add(Aspect.CRYSTAL, 12).add(Aspect.TRAVEL, 12).add(Aspect.MIND, 10));
        register("thaumcraft:hungry_hand_mirror", tags().add(Aspect.HUNGER, 16).add(Aspect.TRAVEL, 14).add(Aspect.VOID, 12).add(Aspect.GREED, 10));
        register("thaumcraft:crystal_brain", tags().add(Aspect.MIND, 20).add(Aspect.CRYSTAL, 14).add(Aspect.SENSES, 12).add(Aspect.ORDER, 10));
        register("thaumcraft:avarice_pearl", tags().add(Aspect.GREED, 24).add(Aspect.MAGIC, 14).add(Aspect.CRYSTAL, 12));
        register("thaumcraft:ember_heart", tags().add(Aspect.FIRE, 24).add(Aspect.ENERGY, 16).add(Aspect.LIFE, 12));
        register("thaumcraft:ender_disjunction_ring", tags().add(Aspect.TRAP, 20).add(Aspect.TRAVEL, 16).add(Aspect.ELDRITCH, 14).add(Aspect.ORDER, 12));

        // === Vis Empire (Hybrid Node Mastery) ===
        register("thaumcraft:aura_beacon", tags().add(Aspect.AURA, 32).add(Aspect.LIGHT, 24).add(Aspect.ENERGY, 24).add(Aspect.MAGIC, 20));
        register("thaumcraft:node_essentia_condenser", tags().add(Aspect.AURA, 24).add(Aspect.MAGIC, 20).add(Aspect.EXCHANGE, 16).add(Aspect.CRAFT, 12));
        register("thaumcraft:node_stabilizer_prism", tags().add(Aspect.ORDER, 28).add(Aspect.AURA, 24).add(Aspect.TRAP, 20).add(Aspect.CRYSTAL, 16));
        register("thaumcraft:node_resonator", tags().add(Aspect.AURA, 16).add(Aspect.SENSES, 16).add(Aspect.ORDER, 12).add(Aspect.CRYSTAL, 10));

        // === QoL: Nodes & Infusion Altar ===
        register("thaumcraft:matrix_stabilizer", tags().add(Aspect.ORDER, 32).add(Aspect.MAGIC, 24).add(Aspect.CRYSTAL, 16).add(Aspect.AURA, 16));
        register("thaumcraft:focus_node_jar", tags().add(Aspect.AURA, 24).add(Aspect.TRAP, 20).add(Aspect.ORDER, 16).add(Aspect.CRYSTAL, 12));

        // === Thaumic Dyes / Ancient Runic Armor Sets ===
        register("thaumcraft:runic_guardian_helmet", tags().add(Aspect.ARMOR, 24).add(Aspect.ORDER, 20).add(Aspect.AURA, 16).add(Aspect.MAGIC, 16));
        register("thaumcraft:runic_guardian_chestplate", tags().add(Aspect.ARMOR, 32).add(Aspect.ORDER, 24).add(Aspect.AURA, 16).add(Aspect.MAGIC, 20));
        register("thaumcraft:runic_guardian_leggings", tags().add(Aspect.ARMOR, 28).add(Aspect.ORDER, 20).add(Aspect.AURA, 16).add(Aspect.MAGIC, 16));
        register("thaumcraft:runic_guardian_boots", tags().add(Aspect.ARMOR, 20).add(Aspect.ORDER, 16).add(Aspect.AURA, 16).add(Aspect.TRAVEL, 12));

        register("thaumcraft:crimson_paladin_helmet", tags().add(Aspect.ARMOR, 24).add(Aspect.WEAPON, 20).add(Aspect.FIRE, 16).add(Aspect.LIFE, 12));
        register("thaumcraft:crimson_paladin_chestplate", tags().add(Aspect.ARMOR, 32).add(Aspect.WEAPON, 24).add(Aspect.FIRE, 20).add(Aspect.LIFE, 16));
        register("thaumcraft:crimson_paladin_leggings", tags().add(Aspect.ARMOR, 28).add(Aspect.WEAPON, 20).add(Aspect.FIRE, 16).add(Aspect.LIFE, 12));
        register("thaumcraft:crimson_paladin_boots", tags().add(Aspect.ARMOR, 20).add(Aspect.WEAPON, 16).add(Aspect.FIRE, 16).add(Aspect.TRAVEL, 12));

        register("thaumcraft:archmage_hood", tags().add(Aspect.MAGIC, 28).add(Aspect.AURA, 24).add(Aspect.SENSES, 16).add(Aspect.CLOTH, 12));
        register("thaumcraft:archmage_robe", tags().add(Aspect.MAGIC, 32).add(Aspect.AURA, 28).add(Aspect.CLOTH, 20).add(Aspect.ORDER, 16));
        register("thaumcraft:archmage_leggings", tags().add(Aspect.MAGIC, 28).add(Aspect.AURA, 24).add(Aspect.CLOTH, 16).add(Aspect.ORDER, 12));
        register("thaumcraft:archmage_boots", tags().add(Aspect.MAGIC, 24).add(Aspect.AURA, 20).add(Aspect.CLOTH, 12).add(Aspect.TRAVEL, 16));

        // === Base Comfort & Protection ===
        register("thaumcraft:sanctuary_obelisk", tags().add(Aspect.ARMOR, 32).add(Aspect.ORDER, 32).add(Aspect.HEAL, 24).add(Aspect.MAGIC, 24));
        register("thaumcraft:hungry_node_dispenser", tags().add(Aspect.HUNGER, 24).add(Aspect.MECHANISM, 24).add(Aspect.EXCHANGE, 16).add(Aspect.AURA, 16));

        // === Endgame Golems ===
        register("thaumcraft:silverwood_golem", tags().add(Aspect.SOUL, 16).add(Aspect.HEAL, 20).add(Aspect.TREE, 16).add(Aspect.MOTION, 12));
        register("thaumcraft:void_golem", tags().add(Aspect.SOUL, 20).add(Aspect.VOID, 28).add(Aspect.ELDRITCH, 16).add(Aspect.MOTION, 16));
        register("thaumcraft:shadow_golem", tags().add(Aspect.SOUL, 24).add(Aspect.DARKNESS, 28).add(Aspect.WEAPON, 24).add(Aspect.METAL, 20));
        register("thaumcraft:ichor_golem", tags().add(Aspect.SOUL, 32).add(Aspect.AURA, 32).add(Aspect.MAGIC, 32).add(Aspect.MOTION, 24));

        // === Crystalline Essentia Vault & Alchemy Mastery ===
        register("thaumcraft:essentia_crystallarium", tags().add(Aspect.VOID, 32).add(Aspect.CRYSTAL, 32).add(Aspect.EXCHANGE, 24).add(Aspect.MAGIC, 24));
        register("thaumcraft:ichor_bellows", tags().add(Aspect.FIRE, 32).add(Aspect.AIR, 32).add(Aspect.ORDER, 24).add(Aspect.MAGIC, 24));
        register("thaumcraft:essentia_ledger", tags().add(Aspect.MIND, 20).add(Aspect.EXCHANGE, 20).add(Aspect.CRYSTAL, 16).add(Aspect.MAGIC, 16));

        // === Endgame Wand Foci (Stage 2) ===
        register("thaumcraft:focus_node_seeker", tags().add(Aspect.SENSES, 24).add(Aspect.AURA, 20).add(Aspect.ORDER, 16));
        register("thaumcraft:focus_chrono_dome", tags().add(Aspect.ORDER, 28).add(Aspect.MOTION, 24).add(Aspect.MAGIC, 20));
        register("thaumcraft:focus_rift_blink", tags().add(Aspect.TRAVEL, 28).add(Aspect.ELDRITCH, 24).add(Aspect.VOID, 20));
        register("thaumcraft:focus_architect", tags().add(Aspect.EXCHANGE, 28).add(Aspect.CRAFT, 24).add(Aspect.EARTH, 20));

        // === Astral Travel & Portals (Stage 3) ===
        register("thaumcraft:astral_waystone", tags().add(Aspect.TRAVEL, 32).add(Aspect.ELDRITCH, 24).add(Aspect.ORDER, 24).add(Aspect.MAGIC, 20));
        register("thaumcraft:portal_grimoire", tags().add(Aspect.TRAVEL, 28).add(Aspect.MIND, 24).add(Aspect.ELDRITCH, 20).add(Aspect.AURA, 16));
        register("thaumcraft:arcane_lift_pad", tags().add(Aspect.FLIGHT, 20).add(Aspect.MOTION, 20).add(Aspect.AIR, 16).add(Aspect.ORDER, 12));

        // === Pocket Plane Sanctuary (Stage 4) ===
        register("thaumcraft:pocket_plane_key", tags().add(Aspect.VOID, 32).add(Aspect.TRAVEL, 32).add(Aspect.ORDER, 24).add(Aspect.MAGIC, 24));
        register("thaumcraft:pocket_plane_anchor", tags().add(Aspect.VOID, 32).add(Aspect.ORDER, 32).add(Aspect.TRAVEL, 24).add(Aspect.AURA, 20));

        // === Mage Comfort 2.0 (Stage 5) ===
        register("thaumcraft:insight_quill", tags().add(Aspect.MIND, 28).add(Aspect.MAGIC, 24).add(Aspect.ORDER, 16));
        register("thaumcraft:arcane_disenchanter", tags().add(Aspect.MAGIC, 32).add(Aspect.EXCHANGE, 28).add(Aspect.MIND, 24));
        register("thaumcraft:crystal_growth_totem", tags().add(Aspect.PLANT, 32).add(Aspect.LIFE, 28).add(Aspect.CRYSTAL, 24));

        // === Echoes of Thaumcraft 6 (v2.19.0) ===
        register("thaumcraft:cloudstepper_ring", tags().add(Aspect.FLIGHT, 20).add(Aspect.AIR, 18).add(Aspect.MOTION, 14).add(Aspect.TRAVEL, 12));
        register("thaumcraft:verdant_charm", tags().add(Aspect.HEAL, 20).add(Aspect.LIFE, 18).add(Aspect.PLANT, 16).add(Aspect.ORDER, 12));
        register("thaumcraft:grapple_gun", tags().add(Aspect.TRAVEL, 20).add(Aspect.MOTION, 18).add(Aspect.MECHANISM, 14).add(Aspect.AIR, 12));
        register("thaumcraft:essentia_transfuser_empty", tags().add(Aspect.EXCHANGE, 16).add(Aspect.VOID, 14).add(Aspect.MOTION, 12).add(Aspect.AURA, 10));
        register("thaumcraft:essentia_transfuser_fill", tags().add(Aspect.EXCHANGE, 16).add(Aspect.ORDER, 14).add(Aspect.MOTION, 12).add(Aspect.AURA, 10));
        register("thaumcraft:workbench_charger", tags().add(Aspect.AURA, 20).add(Aspect.MAGIC, 18).add(Aspect.ORDER, 16).add(Aspect.ENERGY, 14));
        register("thaumcraft:arcane_pattern_crafter", tags().add(Aspect.CRAFT, 20).add(Aspect.MECHANISM, 18).add(Aspect.ORDER, 14));
        register("thaumcraft:flux_rift", tags().add(Aspect.VOID, 32).add(Aspect.ELDRITCH, 32).add(Aspect.TAINT, 24).add(Aspect.ENTROPY, 24));
        register("thaumcraft:void_siphon", tags().add(Aspect.VOID, 28).add(Aspect.MECHANISM, 22).add(Aspect.ELDRITCH, 18).add(Aspect.ENERGY, 16));
        register("thaumcraft:causality_collapser", tags().add(Aspect.ENTROPY, 24).add(Aspect.ELDRITCH, 24).add(Aspect.VOID, 20).add(Aspect.ENERGY, 18));
        register("thaumcraft:arcane_crossbow_turret", tags().add(Aspect.WEAPON, 20).add(Aspect.MECHANISM, 18).add(Aspect.MOTION, 14).add(Aspect.MIND, 12));
        register("thaumcraft:advanced_crossbow_turret", tags().add(Aspect.WEAPON, 32).add(Aspect.MIND, 26).add(Aspect.MECHANISM, 24).add(Aspect.MAGIC, 20));
        register("thaumcraft:casters_gauntlet", tags().add(Aspect.MAGIC, 36).add(Aspect.AURA, 32).add(Aspect.WEAPON, 28).add(Aspect.EXCHANGE, 24));

        // === Twilight Forest x Thaumcraft Relics (v2.20.0) ===
        register("thaumcraft:focus_hydra_flame", tags().add(Aspect.FIRE, 32).add(Aspect.BEAST, 20).add(Aspect.WEAPON, 20).add(Aspect.MAGIC, 16));
        register("thaumcraft:focus_snow_queen", tags().add(Aspect.COLD, 32).add(Aspect.WATER, 20).add(Aspect.ARMOR, 18).add(Aspect.MAGIC, 16));
        register("thaumcraft:twilight_scepter", tags().add(Aspect.AURA, 32).add(Aspect.MAGIC, 28).add(Aspect.PLANT, 20).add(Aspect.HEAL, 16));

        // === TC6 & Thaumic Augmentation Legacy (v2.23.0) ===
        register("thaumcraft:tc6_arcane_bore", tags().add(Aspect.MINE, 32).add(Aspect.MECHANISM, 28).add(Aspect.MAGIC, 20).add(Aspect.EARTH, 16));
        register("thaumcraft:lamp_of_interdiction", tags().add(Aspect.LIGHT, 24).add(Aspect.ARMOR, 24).add(Aspect.AIR, 18).add(Aspect.MAGIC, 16));
        register("thaumcraft:flux_condenser", tags().add(Aspect.TAINT, 24).add(Aspect.ORDER, 28).add(Aspect.CRYSTAL, 20).add(Aspect.MECHANISM, 20));
        register("thaumcraft:rift_stabilizer", tags().add(Aspect.VOID, 32).add(Aspect.ORDER, 32).add(Aspect.ELDRITCH, 24).add(Aspect.MECHANISM, 20));
        register("thaumcraft:rift_mover", tags().add(Aspect.VOID, 32).add(Aspect.TRAVEL, 28).add(Aspect.ELDRITCH, 24).add(Aspect.MAGIC, 20));
        register("thaumcraft:impulse_cannon", tags().add(Aspect.WEAPON, 36).add(Aspect.ENERGY, 32).add(Aspect.AIR, 24).add(Aspect.MECHANISM, 24));
        register("thaumcraft:celestial_sextant", tags().add(Aspect.SENSES, 24).add(Aspect.LIGHT, 20).add(Aspect.ORDER, 20).add(Aspect.MIND, 16));
        register("thaumcraft:celestial_notes", tags().add(Aspect.MIND, 16).add(Aspect.LIGHT, 12).add(Aspect.AURA, 12));

        // === Mega-Node Apotheosis (v2.25.0) ===
        register("thaumcraft:singularity_forge", tags().add(Aspect.AURA, 48).add(Aspect.EXCHANGE, 40).add(Aspect.VOID, 36).add(Aspect.GREED, 32));
        register("thaumcraft:ascension_resonator", tags().add(Aspect.AURA, 48).add(Aspect.MAGIC, 48).add(Aspect.ORDER, 36).add(Aspect.ELDRITCH, 32));
    }
}
