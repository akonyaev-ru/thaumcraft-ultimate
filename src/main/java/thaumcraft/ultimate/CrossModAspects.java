package thaumcraft.ultimate;

import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.aspect.AspectRegistrar;
import thaumcraft.aspect.AspectRegistry;

/**
 * Seamless cross-mod Thaumcraft 4 aspects for the Arcane Horizons modpack:
 * - The Twilight Forest (all bosses, mobs, trophies, magical metals, trees, dungeon stones, loot)
 * - ProjectE (alchemical fuels, covalence dust, Dark/Red Matter, Klein Stars, condensers, collectors)
 * - Chipped (all 277 decorative block tags -> 7,270 blocks inherit their vanilla base aspects)
 * - Architect's Palette, Supplementaries, Sophisticated Backpacks, Tom's Simple Storage, MmmMmmMmmMmm, Compasses
 *
 * Every registration safely checks BuiltInRegistries via AspectRegistrar, so removing any optional
 * mod never causes errors or crashes.
 */
public final class CrossModAspects extends AspectRegistrar {
    public CrossModAspects(AspectRegistry registry) {
        super(registry);
    }

    public void registerAll() {
        registerTwilightForestItems();
        registerTwilightForestEntities();
        registerProjectE();
        registerBuildingAndUtilityMods();
        registerChippedTags();
    }

    private void copyTag(String tagTarget, String baseItem) {
        AspectList base = copy(baseItem);
        if (base != null && base.size() > 0) {
            fill(tagTarget, base);
        }
    }

    private void registerTwilightForestItems() {
        // === Magical Metals, Gems & Boss Drops ===
        register("twilightforest:liveroot", tags().add(Aspect.TREE, 4).add(Aspect.LIFE, 4).add(Aspect.MAGIC, 2));
        register("twilightforest:raw_ironwood", tags().add(Aspect.METAL, 4).add(Aspect.TREE, 4).add(Aspect.MAGIC, 2));
        register("twilightforest:ironwood_ingot", tags().add(Aspect.METAL, 4).add(Aspect.TREE, 3).add(Aspect.MAGIC, 4));
        register("twilightforest:steeleaf_ingot", tags().add(Aspect.PLANT, 4).add(Aspect.METAL, 4).add(Aspect.MAGIC, 4));
        register("twilightforest:armor_shard", tags().add(Aspect.METAL, 2).add(Aspect.ARMOR, 2).add(Aspect.DARKNESS, 1));
        register("twilightforest:armor_shard_cluster", tags().add(Aspect.METAL, 6).add(Aspect.ARMOR, 6).add(Aspect.DARKNESS, 2));
        register("twilightforest:knightmetal_ingot", tags().add(Aspect.METAL, 6).add(Aspect.ARMOR, 6).add(Aspect.ORDER, 3));
        register("twilightforest:fiery_blood", tags().add(Aspect.FIRE, 8).add(Aspect.LIFE, 6).add(Aspect.MAGIC, 6));
        register("twilightforest:fiery_tears", tags().add(Aspect.FIRE, 8).add(Aspect.SOUL, 6).add(Aspect.MAGIC, 6));
        register("twilightforest:fiery_ingot", tags().add(Aspect.METAL, 6).add(Aspect.FIRE, 8).add(Aspect.MAGIC, 6));
        register("twilightforest:carminite", tags().add(Aspect.ENERGY, 8).add(Aspect.MECHANISM, 6).add(Aspect.MAGIC, 6).add(Aspect.FIRE, 4));
        register("twilightforest:borer_essence", tags().add(Aspect.TREE, 4).add(Aspect.ENTROPY, 4).add(Aspect.MAGIC, 4));
        register("twilightforest:naga_scale", tags().add(Aspect.ARMOR, 6).add(Aspect.BEAST, 6).add(Aspect.EARTH, 4));
        register("twilightforest:arctic_fur", tags().add(Aspect.COLD, 4).add(Aspect.CLOTH, 4).add(Aspect.BEAST, 3));
        register("twilightforest:alpha_yeti_fur", tags().add(Aspect.COLD, 10).add(Aspect.ARMOR, 8).add(Aspect.BEAST, 8).add(Aspect.MAGIC, 6));
        register("twilightforest:raven_feather", tags().add(Aspect.FLIGHT, 4).add(Aspect.DARKNESS, 4).add(Aspect.AIR, 2));
        register("twilightforest:torchberries", tags().add(Aspect.LIGHT, 4).add(Aspect.PLANT, 2));
        register("twilightforest:magic_map_focus", tags().add(Aspect.SENSES, 6).add(Aspect.MAGIC, 6).add(Aspect.LIGHT, 4));
        register("twilightforest:maze_map_focus", tags().add(Aspect.SENSES, 8).add(Aspect.TRAVEL, 6).add(Aspect.EARTH, 4));
        register("twilightforest:magic_beans", tags().add(Aspect.PLANT, 8).add(Aspect.LIFE, 6).add(Aspect.MAGIC, 6).add(Aspect.FLIGHT, 4));
        register("twilightforest:ice_bomb", tags().add(Aspect.COLD, 8).add(Aspect.WEAPON, 4).add(Aspect.ENTROPY, 4));
        register("twilightforest:maze_slime_ball", tags().add(Aspect.SLIME, 4).add(Aspect.EARTH, 2));

        // === Food & Charms ===
        register("twilightforest:raw_venison", tags().add(Aspect.FLESH, 3).add(Aspect.BEAST, 2).add(Aspect.LIFE, 2));
        register("twilightforest:cooked_venison", tags().add(Aspect.FLESH, 4).add(Aspect.HUNGER, 4).add(Aspect.FIRE, 1));
        register("twilightforest:raw_meef", tags().add(Aspect.FLESH, 4).add(Aspect.BEAST, 3));
        register("twilightforest:cooked_meef", tags().add(Aspect.FLESH, 4).add(Aspect.HUNGER, 5).add(Aspect.FIRE, 1));
        register("twilightforest:hydra_chop", tags().add(Aspect.FLESH, 8).add(Aspect.FIRE, 8).add(Aspect.HEAL, 8).add(Aspect.HUNGER, 8));
        register("twilightforest:charm_of_life_1", tags().add(Aspect.HEAL, 12).add(Aspect.LIFE, 12).add(Aspect.MAGIC, 8));
        register("twilightforest:charm_of_life_2", tags().add(Aspect.HEAL, 24).add(Aspect.LIFE, 24).add(Aspect.MAGIC, 16));
        register("twilightforest:charm_of_keeping_1", tags().add(Aspect.VOID, 8).add(Aspect.GREED, 8).add(Aspect.MAGIC, 8));
        register("twilightforest:charm_of_keeping_2", tags().add(Aspect.VOID, 14).add(Aspect.GREED, 14).add(Aspect.MAGIC, 12));
        register("twilightforest:charm_of_keeping_3", tags().add(Aspect.VOID, 24).add(Aspect.GREED, 24).add(Aspect.MAGIC, 20));

        // === Boss Trophies (rich aura & primal essence) ===
        register("twilightforest:naga_trophy", tags().add(Aspect.BEAST, 16).add(Aspect.ARMOR, 12).add(Aspect.AURA, 10).add(Aspect.EARTH, 10));
        register("twilightforest:lich_trophy", tags().add(Aspect.UNDEAD, 18).add(Aspect.MAGIC, 16).add(Aspect.SOUL, 14).add(Aspect.AURA, 12));
        register("twilightforest:minoshroom_trophy", tags().add(Aspect.BEAST, 14).add(Aspect.PLANT, 12).add(Aspect.WEAPON, 10).add(Aspect.AURA, 10));
        register("twilightforest:hydra_trophy", tags().add(Aspect.FIRE, 24).add(Aspect.BEAST, 18).add(Aspect.HEAL, 12).add(Aspect.AURA, 16));
        register("twilightforest:knight_phantom_trophy", tags().add(Aspect.SOUL, 16).add(Aspect.ARMOR, 16).add(Aspect.METAL, 12).add(Aspect.AURA, 12));
        register("twilightforest:ur_ghast_trophy", tags().add(Aspect.SOUL, 22).add(Aspect.FIRE, 18).add(Aspect.ENERGY, 16).add(Aspect.AURA, 18));
        register("twilightforest:alpha_yeti_trophy", tags().add(Aspect.COLD, 20).add(Aspect.BEAST, 16).add(Aspect.WEATHER, 12).add(Aspect.AURA, 14));
        register("twilightforest:snow_queen_trophy", tags().add(Aspect.COLD, 24).add(Aspect.MAGIC, 18).add(Aspect.CRYSTAL, 16).add(Aspect.AURA, 18));
        register("twilightforest:quest_ram_trophy", tags().add(Aspect.BEAST, 16).add(Aspect.ORDER, 16).add(Aspect.GREED, 14).add(Aspect.AURA, 14));

        // === Twilight Trees, Critters & Dungeon Blocks ===
        String[] tfWoods = {"twilight_oak", "canopy", "mangrove", "dark", "time", "transformation", "mining", "sorting"};
        for (String w : tfWoods) {
            fill("twilightforest:" + w + "_log", tags().add(Aspect.TREE, 4));
            fill("twilightforest:" + w + "_wood", tags().add(Aspect.TREE, 4));
            fill("twilightforest:" + w + "_planks", tags().add(Aspect.TREE, 1));
            fill("twilightforest:" + w + "_leaves", tags().add(Aspect.PLANT, 1));
            fill("twilightforest:" + w + "_sapling", tags().add(Aspect.TREE, 2).add(Aspect.PLANT, 2).add(Aspect.MAGIC, 1));
        }
        fill("twilightforest:darkwood_sapling", tags().add(Aspect.TREE, 2).add(Aspect.DARKNESS, 2).add(Aspect.PLANT, 2));
        fill("twilightforest:firefly", tags().add(Aspect.LIGHT, 4).add(Aspect.LIFE, 2).add(Aspect.FLIGHT, 1));
        fill("twilightforest:cicada", tags().add(Aspect.SENSES, 4).add(Aspect.LIFE, 2));
        fill("twilightforest:moonworm", tags().add(Aspect.LIGHT, 4).add(Aspect.SLIME, 2));
        fill("twilightforest:mazestone", tags().add(Aspect.EARTH, 4).add(Aspect.ORDER, 2));
        fill("twilightforest:underbrick", tags().add(Aspect.EARTH, 3).add(Aspect.DARKNESS, 1));
        fill("twilightforest:deadrock", tags().add(Aspect.EARTH, 4).add(Aspect.ENTROPY, 2));
        fill("twilightforest:castle_brick", tags().add(Aspect.EARTH, 4).add(Aspect.MAGIC, 2).add(Aspect.ORDER, 2));
        fill("twilightforest:aurora_block", tags().add(Aspect.CRYSTAL, 4).add(Aspect.COLD, 3).add(Aspect.LIGHT, 3));
        fill("twilightforest:auroralized_glass", tags().add(Aspect.CRYSTAL, 4).add(Aspect.LIGHT, 2));
        fill("twilightforest:etched_nagastone", tags().add(Aspect.EARTH, 4).add(Aspect.CRAFT, 2));
        fill("twilightforest:fluffy_cloud", tags().add(Aspect.AIR, 4).add(Aspect.WEATHER, 3).add(Aspect.CLOTH, 2));
        fill("twilightforest:wispy_cloud", tags().add(Aspect.AIR, 4).add(Aspect.WEATHER, 4));
    }

    private void registerTwilightForestEntities() {
        // Bosses
        entity("twilightforest:naga", tags().add(Aspect.BEAST, 16).add(Aspect.EARTH, 12).add(Aspect.ARMOR, 10).add(Aspect.MOTION, 10));
        entity("twilightforest:lich", tags().add(Aspect.UNDEAD, 18).add(Aspect.MAGIC, 16).add(Aspect.SOUL, 14).add(Aspect.DEATH, 10));
        entity("twilightforest:minoshroom", tags().add(Aspect.BEAST, 14).add(Aspect.PLANT, 10).add(Aspect.WEAPON, 10).add(Aspect.EARTH, 8));
        entity("twilightforest:hydra", tags().add(Aspect.FIRE, 24).add(Aspect.BEAST, 18).add(Aspect.HEAL, 14).add(Aspect.AURA, 12));
        entity("twilightforest:knight_phantom", tags().add(Aspect.SOUL, 14).add(Aspect.ARMOR, 14).add(Aspect.METAL, 10).add(Aspect.UNDEAD, 10));
        entity("twilightforest:ur_ghast", tags().add(Aspect.SOUL, 22).add(Aspect.FIRE, 18).add(Aspect.FLIGHT, 14).add(Aspect.ENERGY, 14));
        entity("twilightforest:alpha_yeti", tags().add(Aspect.COLD, 18).add(Aspect.BEAST, 16).add(Aspect.WEATHER, 12).add(Aspect.ARMOR, 10));
        entity("twilightforest:snow_queen", tags().add(Aspect.COLD, 22).add(Aspect.MAGIC, 18).add(Aspect.CRYSTAL, 14).add(Aspect.FLIGHT, 10));
        entity("twilightforest:quest_ram", tags().add(Aspect.BEAST, 14).add(Aspect.ORDER, 14).add(Aspect.GREED, 10).add(Aspect.MAGIC, 10));

        // Wildlife & Dungeon Mobs
        entity("twilightforest:deer", tags().add(Aspect.BEAST, 4).add(Aspect.MOTION, 3));
        entity("twilightforest:boar", tags().add(Aspect.BEAST, 4).add(Aspect.EARTH, 2));
        entity("twilightforest:bighorn_sheep", tags().add(Aspect.BEAST, 4).add(Aspect.CLOTH, 3));
        entity("twilightforest:penguin", tags().add(Aspect.BEAST, 3).add(Aspect.COLD, 3).add(Aspect.WATER, 2));
        entity("twilightforest:raven", tags().add(Aspect.FLIGHT, 4).add(Aspect.DARKNESS, 3).add(Aspect.BEAST, 2));
        entity("twilightforest:squirrel", tags().add(Aspect.BEAST, 2).add(Aspect.TREE, 2).add(Aspect.MOTION, 2));
        entity("twilightforest:tiny_bird", tags().add(Aspect.FLIGHT, 3).add(Aspect.AIR, 2));
        entity("twilightforest:dwarf_rabbit", tags().add(Aspect.BEAST, 2).add(Aspect.MOTION, 3));
        entity("twilightforest:kobold", tags().add(Aspect.GREED, 4).add(Aspect.MAN, 3).add(Aspect.DARKNESS, 2));
        entity("twilightforest:redcap", tags().add(Aspect.MINE, 4).add(Aspect.FIRE, 3).add(Aspect.MAN, 3));
        entity("twilightforest:redcap_sapper", tags().add(Aspect.MINE, 5).add(Aspect.FIRE, 5).add(Aspect.ENTROPY, 4));
        entity("twilightforest:skeleton_druid", tags().add(Aspect.UNDEAD, 4).add(Aspect.PLANT, 4).add(Aspect.MAGIC, 4));
        entity("twilightforest:death_tome", tags().add(Aspect.MIND, 6).add(Aspect.MAGIC, 6).add(Aspect.FLIGHT, 3));
        entity("twilightforest:wraith", tags().add(Aspect.SOUL, 6).add(Aspect.DARKNESS, 5).add(Aspect.UNDEAD, 4));
        entity("twilightforest:minotaur", tags().add(Aspect.BEAST, 6).add(Aspect.WEAPON, 5).add(Aspect.MAN, 4));
        entity("twilightforest:maze_slime", tags().add(Aspect.SLIME, 5).add(Aspect.EARTH, 3));
        entity("twilightforest:fire_beetle", tags().add(Aspect.FIRE, 6).add(Aspect.BEAST, 4));
        entity("twilightforest:slime_beetle", tags().add(Aspect.SLIME, 5).add(Aspect.POISON, 3).add(Aspect.BEAST, 4));
        entity("twilightforest:pinch_beetle", tags().add(Aspect.TRAP, 5).add(Aspect.ARMOR, 4).add(Aspect.BEAST, 4));
        entity("twilightforest:helmet_crab", tags().add(Aspect.ARMOR, 5).add(Aspect.BEAST, 4).add(Aspect.METAL, 3));
        entity("twilightforest:lower_goblin_knight", tags().add(Aspect.ARMOR, 6).add(Aspect.METAL, 5).add(Aspect.MAN, 3));
        entity("twilightforest:upper_goblin_knight", tags().add(Aspect.WEAPON, 6).add(Aspect.ARMOR, 6).add(Aspect.METAL, 5));
        entity("twilightforest:blockchain_goblin", tags().add(Aspect.METAL, 6).add(Aspect.WEAPON, 5).add(Aspect.TRAP, 4));
        entity("twilightforest:carminite_golem", tags().add(Aspect.METAL, 10).add(Aspect.MECHANISM, 8).add(Aspect.ENERGY, 8));
        entity("twilightforest:carminite_ghastling", tags().add(Aspect.SOUL, 5).add(Aspect.FIRE, 4).add(Aspect.FLIGHT, 4));
        entity("twilightforest:carminite_ghastguard", tags().add(Aspect.SOUL, 8).add(Aspect.FIRE, 8).add(Aspect.FLIGHT, 6));
        entity("twilightforest:carminite_broodling", tags().add(Aspect.BEAST, 3).add(Aspect.ENERGY, 3).add(Aspect.POISON, 2));
        entity("twilightforest:yeti", tags().add(Aspect.COLD, 6).add(Aspect.BEAST, 6));
        entity("twilightforest:winter_wolf", tags().add(Aspect.COLD, 6).add(Aspect.BEAST, 5));
        entity("twilightforest:mist_wolf", tags().add(Aspect.DARKNESS, 6).add(Aspect.BEAST, 5));
        entity("twilightforest:snow_guardian", tags().add(Aspect.COLD, 8).add(Aspect.ARMOR, 6).add(Aspect.SOUL, 5));
        entity("twilightforest:stable_ice_core", tags().add(Aspect.COLD, 8).add(Aspect.ORDER, 6).add(Aspect.CRYSTAL, 5));
        entity("twilightforest:unstable_ice_core", tags().add(Aspect.COLD, 8).add(Aspect.ENTROPY, 6).add(Aspect.ENERGY, 5));
        entity("twilightforest:troll", tags().add(Aspect.EARTH, 8).add(Aspect.BEAST, 6).add(Aspect.DARKNESS, 4));
        entity("twilightforest:giant_miner", tags().add(Aspect.MAN, 12).add(Aspect.MINE, 10).add(Aspect.EARTH, 10));
        entity("twilightforest:armored_giant", tags().add(Aspect.MAN, 12).add(Aspect.ARMOR, 12).add(Aspect.WEAPON, 10));
        entity("twilightforest:hedge_spider", tags().add(Aspect.BEAST, 3).add(Aspect.PLANT, 3).add(Aspect.POISON, 2));
        entity("twilightforest:king_spider", tags().add(Aspect.BEAST, 6).add(Aspect.POISON, 5).add(Aspect.TRAP, 5));
        entity("twilightforest:swarm_spider", tags().add(Aspect.BEAST, 2).add(Aspect.POISON, 2));
    }

    private void registerProjectE() {
        register("projecte:low_covalence_dust", tags().add(Aspect.EXCHANGE, 4).add(Aspect.EARTH, 2).add(Aspect.ORDER, 2));
        register("projecte:medium_covalence_dust", tags().add(Aspect.EXCHANGE, 8).add(Aspect.METAL, 4).add(Aspect.ENERGY, 4));
        register("projecte:high_covalence_dust", tags().add(Aspect.EXCHANGE, 16).add(Aspect.CRYSTAL, 8).add(Aspect.MAGIC, 8));
        register("projecte:alchemical_coal", tags().add(Aspect.FIRE, 8).add(Aspect.ENERGY, 8).add(Aspect.EXCHANGE, 4));
        register("projecte:mobius_fuel", tags().add(Aspect.FIRE, 16).add(Aspect.ENERGY, 16).add(Aspect.EXCHANGE, 8));
        register("projecte:aeternalis_fuel", tags().add(Aspect.FIRE, 28).add(Aspect.ENERGY, 28).add(Aspect.EXCHANGE, 16).add(Aspect.AURA, 8));
        register("projecte:philosophers_stone", tags().add(Aspect.EXCHANGE, 32).add(Aspect.MAGIC, 24).add(Aspect.ORDER, 16).add(Aspect.AURA, 12));
        register("projecte:dark_matter", tags().add(Aspect.DARKNESS, 24).add(Aspect.VOID, 20).add(Aspect.ENERGY, 20).add(Aspect.EXCHANGE, 16));
        register("projecte:red_matter", tags().add(Aspect.ENERGY, 32).add(Aspect.MAGIC, 28).add(Aspect.VOID, 24).add(Aspect.AURA, 16));
        register("projecte:transmutation_table", tags().add(Aspect.EXCHANGE, 32).add(Aspect.MIND, 24).add(Aspect.MAGIC, 20));
        register("projecte:transmutation_tablet", tags().add(Aspect.EXCHANGE, 40).add(Aspect.MIND, 32).add(Aspect.VOID, 24).add(Aspect.MAGIC, 24));
        register("projecte:alchemical_chest", tags().add(Aspect.VOID, 16).add(Aspect.EXCHANGE, 12).add(Aspect.GREED, 10));
        register("projecte:condenser_mk1", tags().add(Aspect.EXCHANGE, 28).add(Aspect.VOID, 20).add(Aspect.ENERGY, 16));
        register("projecte:condenser_mk2", tags().add(Aspect.EXCHANGE, 40).add(Aspect.VOID, 28).add(Aspect.ENERGY, 28));
        register("projecte:collector_mk1", tags().add(Aspect.LIGHT, 16).add(Aspect.ENERGY, 16).add(Aspect.EXCHANGE, 12));
        register("projecte:collector_mk2", tags().add(Aspect.LIGHT, 24).add(Aspect.ENERGY, 24).add(Aspect.EXCHANGE, 20));
        register("projecte:collector_mk3", tags().add(Aspect.LIGHT, 36).add(Aspect.ENERGY, 36).add(Aspect.EXCHANGE, 28));
        register("projecte:relay_mk1", tags().add(Aspect.ENERGY, 14).add(Aspect.EXCHANGE, 14).add(Aspect.ORDER, 10));
        register("projecte:relay_mk2", tags().add(Aspect.ENERGY, 22).add(Aspect.EXCHANGE, 22).add(Aspect.ORDER, 16));
        register("projecte:relay_mk3", tags().add(Aspect.ENERGY, 32).add(Aspect.EXCHANGE, 32).add(Aspect.ORDER, 24));
        register("projecte:klein_star_ein", tags().add(Aspect.ENERGY, 16).add(Aspect.VOID, 12).add(Aspect.CRYSTAL, 8));
        register("projecte:klein_star_zwei", tags().add(Aspect.ENERGY, 24).add(Aspect.VOID, 18).add(Aspect.CRYSTAL, 12));
        register("projecte:klein_star_drei", tags().add(Aspect.ENERGY, 32).add(Aspect.VOID, 24).add(Aspect.CRYSTAL, 16));
        register("projecte:klein_star_vier", tags().add(Aspect.ENERGY, 40).add(Aspect.VOID, 30).add(Aspect.CRYSTAL, 20));
        register("projecte:klein_star_sphere", tags().add(Aspect.ENERGY, 48).add(Aspect.VOID, 36).add(Aspect.AURA, 16));
        register("projecte:klein_star_omega", tags().add(Aspect.ENERGY, 64).add(Aspect.VOID, 48).add(Aspect.AURA, 28));
        register("projecte:interdiction_torch", tags().add(Aspect.LIGHT, 8).add(Aspect.ARMOR, 10).add(Aspect.AIR, 8));
        register("projecte:repair_talisman", tags().add(Aspect.ORDER, 16).add(Aspect.TOOL, 16).add(Aspect.EXCHANGE, 12));
        register("projecte:watch_of_flowing_time", tags().add(Aspect.ORDER, 32).add(Aspect.MOTION, 32).add(Aspect.MAGIC, 24));
    }

    private void registerBuildingAndUtilityMods() {
        // Architect's Palette
        fill("architects_palette:algal_blend", tags().add(Aspect.WATER, 2).add(Aspect.EARTH, 2).add(Aspect.PLANT, 1));
        fill("architects_palette:algal_brick", tags().add(Aspect.WATER, 2).add(Aspect.EARTH, 3));
        fill("architects_palette:olivestone_bricks", tags().add(Aspect.EARTH, 3).add(Aspect.PLANT, 1));
        fill("architects_palette:illuminated_olivestone", tags().add(Aspect.EARTH, 3).add(Aspect.LIGHT, 4));
        fill("architects_palette:abyssaline", tags().add(Aspect.EARTH, 3).add(Aspect.DARKNESS, 3).add(Aspect.WATER, 2));
        fill("architects_palette:nether_brass_ingot", tags().add(Aspect.METAL, 4).add(Aspect.FIRE, 2));
        fill("architects_palette:sunmetal_brick", tags().add(Aspect.METAL, 4).add(Aspect.LIGHT, 4).add(Aspect.FIRE, 2));
        fill("architects_palette:wardstone_brick", tags().add(Aspect.EARTH, 3).add(Aspect.ARMOR, 3).add(Aspect.MAGIC, 2));
        fill("architects_palette:oracle_jelly", tags().add(Aspect.SLIME, 3).add(Aspect.ELDRITCH, 3).add(Aspect.MAGIC, 2));
        fill("architects_palette:cerebral_plate", tags().add(Aspect.MIND, 4).add(Aspect.EARTH, 2));
        fill("architects_palette:entwine_rod", tags().add(Aspect.TRAVEL, 4).add(Aspect.ELDRITCH, 3));
        fill("architects_palette:unobtanium", tags().add(Aspect.METAL, 8).add(Aspect.VOID, 6).add(Aspect.ORDER, 6));
        fill("architects_palette:withered_bone", tags().add(Aspect.DEATH, 4).add(Aspect.DARKNESS, 3));

        // Supplementaries
        fill("supplementaries:flax", tags().add(Aspect.PLANT, 2).add(Aspect.CLOTH, 2));
        fill("supplementaries:flax_seeds", tags().add(Aspect.PLANT, 1).add(Aspect.LIFE, 1));
        fill("supplementaries:ash", tags().add(Aspect.ENTROPY, 2).add(Aspect.FIRE, 1));
        fill("supplementaries:ash_brick", tags().add(Aspect.EARTH, 2).add(Aspect.ENTROPY, 1));
        fill("supplementaries:antique_ink", tags().add(Aspect.DARKNESS, 2).add(Aspect.MIND, 3));
        fill("supplementaries:lumisene_bottle", tags().add(Aspect.LIGHT, 6).add(Aspect.FIRE, 4).add(Aspect.CRYSTAL, 2));
        fill("supplementaries:soap", tags().add(Aspect.WATER, 3).add(Aspect.ORDER, 3));
        fill("supplementaries:rope", tags().add(Aspect.CLOTH, 2).add(Aspect.TRAP, 1));
        fill("supplementaries:bomb", tags().add(Aspect.FIRE, 6).add(Aspect.ENTROPY, 6).add(Aspect.WEAPON, 4));
        fill("supplementaries:bomb_blue", tags().add(Aspect.FIRE, 10).add(Aspect.ENTROPY, 10).add(Aspect.MAGIC, 6));
        fill("supplementaries:globe", tags().add(Aspect.TRAVEL, 6).add(Aspect.EARTH, 4).add(Aspect.MIND, 4));
        fill("supplementaries:urn", tags().add(Aspect.EARTH, 3).add(Aspect.VOID, 2));

        // QoL & Utility Mods
        fill("dummmmmmy:target_dummy", tags().add(Aspect.WEAPON, 4).add(Aspect.CROP, 4).add(Aspect.CRAFT, 4));
        fill("naturescompass:naturescompass", tags().add(Aspect.SENSES, 6).add(Aspect.PLANT, 6).add(Aspect.TRAVEL, 6));
        fill("explorerscompass:explorerscompass", tags().add(Aspect.SENSES, 8).add(Aspect.TRAVEL, 8).add(Aspect.MIND, 6));
        fill("sophisticatedbackpacks:backpack", tags().add(Aspect.VOID, 8).add(Aspect.CLOTH, 6).add(Aspect.TRAVEL, 4));
        fill("sophisticatedbackpacks:iron_backpack", tags().add(Aspect.VOID, 12).add(Aspect.METAL, 8).add(Aspect.CLOTH, 6));
        fill("sophisticatedbackpacks:gold_backpack", tags().add(Aspect.VOID, 16).add(Aspect.GREED, 8).add(Aspect.METAL, 8));
        fill("sophisticatedbackpacks:diamond_backpack", tags().add(Aspect.VOID, 22).add(Aspect.CRYSTAL, 12).add(Aspect.GREED, 10));
        fill("sophisticatedbackpacks:netherite_backpack", tags().add(Aspect.VOID, 30).add(Aspect.METAL, 16).add(Aspect.FIRE, 12));
        fill("toms_storage:inventory_connector", tags().add(Aspect.VOID, 10).add(Aspect.MECHANISM, 8).add(Aspect.EXCHANGE, 6));
        fill("toms_storage:storage_terminal", tags().add(Aspect.MIND, 10).add(Aspect.VOID, 10).add(Aspect.MECHANISM, 8));
        fill("toms_storage:crafting_terminal", tags().add(Aspect.CRAFT, 12).add(Aspect.MIND, 12).add(Aspect.VOID, 10));
    }

    private void registerChippedTags() {
        copyTag("#chipped:acacia_door", "minecraft:acacia_door");
        copyTag("#chipped:acacia_leaves", "minecraft:acacia_leaves");
        copyTag("#chipped:acacia_log", "minecraft:acacia_log");
        copyTag("#chipped:acacia_planks", "minecraft:acacia_planks");
        copyTag("#chipped:acacia_trapdoor", "minecraft:acacia_trapdoor");
        copyTag("#chipped:amethyst_block", "minecraft:amethyst_block");
        copyTag("#chipped:ancient_debris", "minecraft:ancient_debris");
        copyTag("#chipped:andesite", "minecraft:andesite");
        copyTag("#chipped:bamboo_door", "minecraft:bamboo_door");
        copyTag("#chipped:bamboo_planks", "minecraft:bamboo_planks");
        copyTag("#chipped:bamboo_trapdoor", "minecraft:bamboo_trapdoor");
        copyTag("#chipped:barrel", "minecraft:barrel");
        copyTag("#chipped:basalt", "minecraft:basalt");
        copyTag("#chipped:birch_door", "minecraft:birch_door");
        copyTag("#chipped:birch_leaves", "minecraft:birch_leaves");
        copyTag("#chipped:birch_log", "minecraft:birch_log");
        copyTag("#chipped:birch_planks", "minecraft:birch_planks");
        copyTag("#chipped:birch_trapdoor", "minecraft:birch_trapdoor");
        copyTag("#chipped:black_carpet", "minecraft:black_carpet");
        copyTag("#chipped:black_concrete", "minecraft:black_concrete");
        copyTag("#chipped:black_glazed_terracotta", "minecraft:black_glazed_terracotta");
        copyTag("#chipped:black_stained_glass", "minecraft:black_stained_glass");
        copyTag("#chipped:black_stained_glass_pane", "minecraft:black_stained_glass_pane");
        copyTag("#chipped:black_terracotta", "minecraft:black_terracotta");
        copyTag("#chipped:black_wool", "minecraft:black_wool");
        copyTag("#chipped:blackstone", "minecraft:blackstone");
        copyTag("#chipped:blue_carpet", "minecraft:blue_carpet");
        copyTag("#chipped:blue_concrete", "minecraft:blue_concrete");
        copyTag("#chipped:blue_glazed_terracotta", "minecraft:blue_glazed_terracotta");
        copyTag("#chipped:blue_ice", "minecraft:blue_ice");
        copyTag("#chipped:blue_stained_glass", "minecraft:blue_stained_glass");
        copyTag("#chipped:blue_stained_glass_pane", "minecraft:blue_stained_glass_pane");
        copyTag("#chipped:blue_terracotta", "minecraft:blue_terracotta");
        copyTag("#chipped:blue_wool", "minecraft:blue_wool");
        copyTag("#chipped:bone_block", "minecraft:bone_block");
        copyTag("#chipped:bookshelf", "minecraft:bookshelf");
        copyTag("#chipped:borderless_bricks", "minecraft:bricks");
        copyTag("#chipped:bricks", "minecraft:bricks");
        copyTag("#chipped:brown_carpet", "minecraft:brown_carpet");
        copyTag("#chipped:brown_concrete", "minecraft:brown_concrete");
        copyTag("#chipped:brown_glazed_terracotta", "minecraft:brown_glazed_terracotta");
        copyTag("#chipped:brown_mushroom", "minecraft:brown_mushroom");
        copyTag("#chipped:brown_mushroom_block", "minecraft:brown_mushroom_block");
        copyTag("#chipped:brown_stained_glass", "minecraft:brown_stained_glass");
        copyTag("#chipped:brown_stained_glass_pane", "minecraft:brown_stained_glass_pane");
        copyTag("#chipped:brown_terracotta", "minecraft:brown_terracotta");
        copyTag("#chipped:brown_wool", "minecraft:brown_wool");
        copyTag("#chipped:calcite", "minecraft:calcite");
        copyTag("#chipped:carved_pumpkin", "minecraft:carved_pumpkin");
        copyTag("#chipped:cherry_door", "minecraft:cherry_door");
        copyTag("#chipped:cherry_log", "minecraft:cherry_log");
        copyTag("#chipped:cherry_planks", "minecraft:cherry_planks");
        copyTag("#chipped:cherry_trapdoor", "minecraft:cherry_trapdoor");
        copyTag("#chipped:clay", "minecraft:clay");
        copyTag("#chipped:coal_block", "minecraft:coal_block");
        copyTag("#chipped:cobblestone", "minecraft:cobblestone");
        copyTag("#chipped:cobweb", "minecraft:cobweb");
        copyTag("#chipped:crimson_door", "minecraft:crimson_door");
        copyTag("#chipped:crimson_fungus", "minecraft:crimson_fungus");
        copyTag("#chipped:crimson_planks", "minecraft:crimson_planks");
        copyTag("#chipped:crimson_roots", "minecraft:crimson_roots");
        copyTag("#chipped:crimson_stem", "minecraft:crimson_stem");
        copyTag("#chipped:crimson_trapdoor", "minecraft:crimson_trapdoor");
        copyTag("#chipped:crying_obsidian", "minecraft:crying_obsidian");
        copyTag("#chipped:cyan_carpet", "minecraft:cyan_carpet");
        copyTag("#chipped:cyan_concrete", "minecraft:cyan_concrete");
        copyTag("#chipped:cyan_glazed_terracotta", "minecraft:cyan_glazed_terracotta");
        copyTag("#chipped:cyan_stained_glass", "minecraft:cyan_stained_glass");
        copyTag("#chipped:cyan_stained_glass_pane", "minecraft:cyan_stained_glass_pane");
        copyTag("#chipped:cyan_terracotta", "minecraft:cyan_terracotta");
        copyTag("#chipped:cyan_wool", "minecraft:cyan_wool");
        copyTag("#chipped:dark_oak_door", "minecraft:dark_oak_door");
        copyTag("#chipped:dark_oak_leaves", "minecraft:dark_oak_leaves");
        copyTag("#chipped:dark_oak_log", "minecraft:dark_oak_log");
        copyTag("#chipped:dark_oak_planks", "minecraft:dark_oak_planks");
        copyTag("#chipped:dark_oak_trapdoor", "minecraft:dark_oak_trapdoor");
        copyTag("#chipped:dark_prismarine", "minecraft:dark_prismarine");
        copyTag("#chipped:deepslate", "minecraft:deepslate");
        copyTag("#chipped:diamond_block", "minecraft:diamond_block");
        copyTag("#chipped:diorite", "minecraft:diorite");
        copyTag("#chipped:dirt", "minecraft:dirt");
        copyTag("#chipped:dried_kelp_block", "minecraft:dried_kelp_block");
        copyTag("#chipped:dripstone_block", "minecraft:dripstone_block");
        copyTag("#chipped:emerald_block", "minecraft:emerald_block");
        copyTag("#chipped:end_stone", "minecraft:end_stone");
        copyTag("#chipped:gilded_blackstone", "minecraft:gilded_blackstone");
        copyTag("#chipped:glass", "minecraft:glass");
        copyTag("#chipped:glass_pane", "minecraft:glass_pane");
        copyTag("#chipped:glowstone", "minecraft:glowstone");
        copyTag("#chipped:gold_block", "minecraft:gold_block");
        copyTag("#chipped:granite", "minecraft:granite");
        copyTag("#chipped:gravel", "minecraft:gravel");
        copyTag("#chipped:gray_carpet", "minecraft:gray_carpet");
        copyTag("#chipped:gray_concrete", "minecraft:gray_concrete");
        copyTag("#chipped:gray_glazed_terracotta", "minecraft:gray_glazed_terracotta");
        copyTag("#chipped:gray_stained_glass", "minecraft:gray_stained_glass");
        copyTag("#chipped:gray_stained_glass_pane", "minecraft:gray_stained_glass_pane");
        copyTag("#chipped:gray_terracotta", "minecraft:gray_terracotta");
        copyTag("#chipped:gray_wool", "minecraft:gray_wool");
        copyTag("#chipped:green_carpet", "minecraft:green_carpet");
        copyTag("#chipped:green_concrete", "minecraft:green_concrete");
        copyTag("#chipped:green_glazed_terracotta", "minecraft:green_glazed_terracotta");
        copyTag("#chipped:green_stained_glass", "minecraft:green_stained_glass");
        copyTag("#chipped:green_stained_glass_pane", "minecraft:green_stained_glass_pane");
        copyTag("#chipped:green_terracotta", "minecraft:green_terracotta");
        copyTag("#chipped:green_wool", "minecraft:green_wool");
        copyTag("#chipped:hay_block", "minecraft:hay_block");
        copyTag("#chipped:ice", "minecraft:ice");
        copyTag("#chipped:iron_bars", "minecraft:iron_bars");
        copyTag("#chipped:iron_block", "minecraft:iron_block");
        copyTag("#chipped:jack_o_lantern", "minecraft:jack_o_lantern");
        copyTag("#chipped:jungle_door", "minecraft:jungle_door");
        copyTag("#chipped:jungle_leaves", "minecraft:jungle_leaves");
        copyTag("#chipped:jungle_log", "minecraft:jungle_log");
        copyTag("#chipped:jungle_planks", "minecraft:jungle_planks");
        copyTag("#chipped:jungle_trapdoor", "minecraft:jungle_trapdoor");
        copyTag("#chipped:ladder", "minecraft:ladder");
        copyTag("#chipped:lantern", "minecraft:lantern");
        copyTag("#chipped:lapis_block", "minecraft:lapis_block");
        copyTag("#chipped:light_blue_carpet", "minecraft:light_blue_carpet");
        copyTag("#chipped:light_blue_concrete", "minecraft:light_blue_concrete");
        copyTag("#chipped:light_blue_glazed_terracotta", "minecraft:light_blue_glazed_terracotta");
        copyTag("#chipped:light_blue_stained_glass", "minecraft:light_blue_stained_glass");
        copyTag("#chipped:light_blue_stained_glass_pane", "minecraft:light_blue_stained_glass_pane");
        copyTag("#chipped:light_blue_terracotta", "minecraft:light_blue_terracotta");
        copyTag("#chipped:light_blue_wool", "minecraft:light_blue_wool");
        copyTag("#chipped:light_gray_carpet", "minecraft:light_gray_carpet");
        copyTag("#chipped:light_gray_concrete", "minecraft:light_gray_concrete");
        copyTag("#chipped:light_gray_glazed_terracotta", "minecraft:light_gray_glazed_terracotta");
        copyTag("#chipped:light_gray_stained_glass", "minecraft:light_gray_stained_glass");
        copyTag("#chipped:light_gray_stained_glass_pane", "minecraft:light_gray_stained_glass_pane");
        copyTag("#chipped:light_gray_terracotta", "minecraft:light_gray_terracotta");
        copyTag("#chipped:light_gray_wool", "minecraft:light_gray_wool");
        copyTag("#chipped:lily_pad", "minecraft:lily_pad");
        copyTag("#chipped:lime_carpet", "minecraft:lime_carpet");
        copyTag("#chipped:lime_concrete", "minecraft:lime_concrete");
        copyTag("#chipped:lime_glazed_terracotta", "minecraft:lime_glazed_terracotta");
        copyTag("#chipped:lime_stained_glass", "minecraft:lime_stained_glass");
        copyTag("#chipped:lime_stained_glass_pane", "minecraft:lime_stained_glass_pane");
        copyTag("#chipped:lime_terracotta", "minecraft:lime_terracotta");
        copyTag("#chipped:lime_wool", "minecraft:lime_wool");
        copyTag("#chipped:lodestone", "minecraft:lodestone");
        copyTag("#chipped:magenta_carpet", "minecraft:magenta_carpet");
        copyTag("#chipped:magenta_concrete", "minecraft:magenta_concrete");
        copyTag("#chipped:magenta_glazed_terracotta", "minecraft:magenta_glazed_terracotta");
        copyTag("#chipped:magenta_stained_glass", "minecraft:magenta_stained_glass");
        copyTag("#chipped:magenta_stained_glass_pane", "minecraft:magenta_stained_glass_pane");
        copyTag("#chipped:magenta_terracotta", "minecraft:magenta_terracotta");
        copyTag("#chipped:magenta_wool", "minecraft:magenta_wool");
        copyTag("#chipped:magma_block", "minecraft:magma_block");
        copyTag("#chipped:mangrove_door", "minecraft:mangrove_door");
        copyTag("#chipped:mangrove_log", "minecraft:mangrove_log");
        copyTag("#chipped:mangrove_planks", "minecraft:mangrove_planks");
        copyTag("#chipped:mangrove_roots", "minecraft:mangrove_roots");
        copyTag("#chipped:mangrove_trapdoor", "minecraft:mangrove_trapdoor");
        copyTag("#chipped:melon", "minecraft:melon");
        copyTag("#chipped:moss_block", "minecraft:moss_block");
        copyTag("#chipped:mossy_cobblestone", "minecraft:mossy_cobblestone");
        copyTag("#chipped:mossy_stone_bricks", "minecraft:mossy_stone_bricks");
        copyTag("#chipped:mud", "minecraft:mud");
        copyTag("#chipped:mud_bricks", "minecraft:mud_bricks");
        copyTag("#chipped:mushroom_stem", "minecraft:mushroom_stem");
        copyTag("#chipped:nether_bricks", "minecraft:nether_bricks");
        copyTag("#chipped:nether_sprouts", "minecraft:nether_sprouts");
        copyTag("#chipped:nether_wart_block", "minecraft:nether_wart_block");
        copyTag("#chipped:netherite_block", "minecraft:netherite_block");
        copyTag("#chipped:netherrack", "minecraft:netherrack");
        copyTag("#chipped:oak_door", "minecraft:oak_door");
        copyTag("#chipped:oak_leaves", "minecraft:oak_leaves");
        copyTag("#chipped:oak_log", "minecraft:oak_log");
        copyTag("#chipped:oak_planks", "minecraft:oak_planks");
        copyTag("#chipped:oak_trapdoor", "minecraft:oak_trapdoor");
        copyTag("#chipped:obsidian", "minecraft:obsidian");
        copyTag("#chipped:ochre_froglight", "minecraft:ochre_froglight");
        copyTag("#chipped:orange_carpet", "minecraft:orange_carpet");
        copyTag("#chipped:orange_concrete", "minecraft:orange_concrete");
        copyTag("#chipped:orange_glazed_terracotta", "minecraft:orange_glazed_terracotta");
        copyTag("#chipped:orange_stained_glass", "minecraft:orange_stained_glass");
        copyTag("#chipped:orange_stained_glass_pane", "minecraft:orange_stained_glass_pane");
        copyTag("#chipped:orange_terracotta", "minecraft:orange_terracotta");
        copyTag("#chipped:orange_wool", "minecraft:orange_wool");
        copyTag("#chipped:packed_ice", "minecraft:packed_ice");
        copyTag("#chipped:packed_mud", "minecraft:packed_mud");
        copyTag("#chipped:pearlescent_froglight", "minecraft:pearlescent_froglight");
        copyTag("#chipped:pink_carpet", "minecraft:pink_carpet");
        copyTag("#chipped:pink_concrete", "minecraft:pink_concrete");
        copyTag("#chipped:pink_glazed_terracotta", "minecraft:pink_glazed_terracotta");
        copyTag("#chipped:pink_stained_glass", "minecraft:pink_stained_glass");
        copyTag("#chipped:pink_stained_glass_pane", "minecraft:pink_stained_glass_pane");
        copyTag("#chipped:pink_terracotta", "minecraft:pink_terracotta");
        copyTag("#chipped:pink_wool", "minecraft:pink_wool");
        copyTag("#chipped:pointed_dripstone", "minecraft:pointed_dripstone");
        copyTag("#chipped:prismarine", "minecraft:prismarine");
        copyTag("#chipped:pumpkin", "minecraft:pumpkin");
        copyTag("#chipped:purple_carpet", "minecraft:purple_carpet");
        copyTag("#chipped:purple_concrete", "minecraft:purple_concrete");
        copyTag("#chipped:purple_glazed_terracotta", "minecraft:purple_glazed_terracotta");
        copyTag("#chipped:purple_stained_glass", "minecraft:purple_stained_glass");
        copyTag("#chipped:purple_stained_glass_pane", "minecraft:purple_stained_glass_pane");
        copyTag("#chipped:purple_terracotta", "minecraft:purple_terracotta");
        copyTag("#chipped:purple_wool", "minecraft:purple_wool");
        copyTag("#chipped:purpur_block", "minecraft:purpur_block");
        copyTag("#chipped:quartz_block", "minecraft:quartz_block");
        copyTag("#chipped:raw_copper_block", "minecraft:raw_copper_block");
        copyTag("#chipped:raw_gold_block", "minecraft:raw_gold_block");
        copyTag("#chipped:raw_iron_block", "minecraft:raw_iron_block");
        copyTag("#chipped:red_carpet", "minecraft:red_carpet");
        copyTag("#chipped:red_concrete", "minecraft:red_concrete");
        copyTag("#chipped:red_glazed_terracotta", "minecraft:red_glazed_terracotta");
        copyTag("#chipped:red_mushroom", "minecraft:red_mushroom");
        copyTag("#chipped:red_mushroom_block", "minecraft:red_mushroom_block");
        copyTag("#chipped:red_nether_bricks", "minecraft:red_nether_bricks");
        copyTag("#chipped:red_sandstone", "minecraft:red_sandstone");
        copyTag("#chipped:red_stained_glass", "minecraft:red_stained_glass");
        copyTag("#chipped:red_stained_glass_pane", "minecraft:red_stained_glass_pane");
        copyTag("#chipped:red_terracotta", "minecraft:red_terracotta");
        copyTag("#chipped:red_wool", "minecraft:red_wool");
        copyTag("#chipped:redstone_block", "minecraft:redstone_block");
        copyTag("#chipped:redstone_lamp", "minecraft:redstone_lamp");
        copyTag("#chipped:redstone_torch", "minecraft:redstone_torch");
        copyTag("#chipped:sand", "minecraft:sand");
        copyTag("#chipped:sandstone", "minecraft:sandstone");
        copyTag("#chipped:sea_lantern", "minecraft:sea_lantern");
        copyTag("#chipped:shroomlight", "minecraft:shroomlight");
        copyTag("#chipped:smooth_stone", "minecraft:smooth_stone");
        copyTag("#chipped:snow_block", "minecraft:snow_block");
        copyTag("#chipped:soul_lantern", "minecraft:soul_lantern");
        copyTag("#chipped:soul_sand", "minecraft:soul_sand");
        copyTag("#chipped:special_lantern", "minecraft:lantern");
        copyTag("#chipped:special_soul_lantern", "minecraft:soul_lantern");
        copyTag("#chipped:sponge", "minecraft:sponge");
        copyTag("#chipped:spruce_door", "minecraft:spruce_door");
        copyTag("#chipped:spruce_leaves", "minecraft:spruce_leaves");
        copyTag("#chipped:spruce_log", "minecraft:spruce_log");
        copyTag("#chipped:spruce_planks", "minecraft:spruce_planks");
        copyTag("#chipped:spruce_trapdoor", "minecraft:spruce_trapdoor");
        copyTag("#chipped:stone", "minecraft:stone");
        copyTag("#chipped:stripped_acacia_log", "minecraft:stripped_acacia_log");
        copyTag("#chipped:stripped_birch_log", "minecraft:stripped_birch_log");
        copyTag("#chipped:stripped_cherry_log", "minecraft:stripped_cherry_log");
        copyTag("#chipped:stripped_crimson_stem", "minecraft:stripped_crimson_stem");
        copyTag("#chipped:stripped_dark_oak_log", "minecraft:stripped_dark_oak_log");
        copyTag("#chipped:stripped_jungle_log", "minecraft:stripped_jungle_log");
        copyTag("#chipped:stripped_mangrove_log", "minecraft:stripped_mangrove_log");
        copyTag("#chipped:stripped_oak_log", "minecraft:stripped_oak_log");
        copyTag("#chipped:stripped_spruce_log", "minecraft:stripped_spruce_log");
        copyTag("#chipped:stripped_warped_stem", "minecraft:stripped_warped_stem");
        copyTag("#chipped:terracotta", "minecraft:terracotta");
        copyTag("#chipped:torch", "minecraft:torch");
        copyTag("#chipped:tuff", "minecraft:tuff");
        copyTag("#chipped:verdant_froglight", "minecraft:verdant_froglight");
        copyTag("#chipped:vine", "minecraft:vine");
        copyTag("#chipped:warped_door", "minecraft:warped_door");
        copyTag("#chipped:warped_fungus", "minecraft:warped_fungus");
        copyTag("#chipped:warped_planks", "minecraft:warped_planks");
        copyTag("#chipped:warped_roots", "minecraft:warped_roots");
        copyTag("#chipped:warped_stem", "minecraft:warped_stem");
        copyTag("#chipped:warped_trapdoor", "minecraft:warped_trapdoor");
        copyTag("#chipped:warped_wart_block", "minecraft:warped_wart_block");
        copyTag("#chipped:waxed_copper_block", "minecraft:waxed_copper_block");
        copyTag("#chipped:waxed_exposed_copper_block", "minecraft:waxed_exposed_copper");
        copyTag("#chipped:waxed_oxidized_copper", "minecraft:waxed_oxidized_copper");
        copyTag("#chipped:waxed_weathered_copper", "minecraft:waxed_weathered_copper");
        copyTag("#chipped:white_carpet", "minecraft:white_carpet");
        copyTag("#chipped:white_concrete", "minecraft:white_concrete");
        copyTag("#chipped:white_glazed_terracotta", "minecraft:white_glazed_terracotta");
        copyTag("#chipped:white_stained_glass", "minecraft:white_stained_glass");
        copyTag("#chipped:white_stained_glass_pane", "minecraft:white_stained_glass_pane");
        copyTag("#chipped:white_terracotta", "minecraft:white_terracotta");
        copyTag("#chipped:white_wool", "minecraft:white_wool");
        copyTag("#chipped:yellow_carpet", "minecraft:yellow_carpet");
        copyTag("#chipped:yellow_concrete", "minecraft:yellow_concrete");
        copyTag("#chipped:yellow_glazed_terracotta", "minecraft:yellow_glazed_terracotta");
        copyTag("#chipped:yellow_stained_glass", "minecraft:yellow_stained_glass");
        copyTag("#chipped:yellow_stained_glass_pane", "minecraft:yellow_stained_glass_pane");
        copyTag("#chipped:yellow_terracotta", "minecraft:yellow_terracotta");
        copyTag("#chipped:yellow_wool", "minecraft:yellow_wool");
    }
}
