package thaumcraft.ultimate;

import java.util.List;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.crafting.InfusionRecipe;
import thaumcraft.crafting.ShapedArcaneRecipe;
import thaumcraft.crafting.TcIngredient;
import thaumcraft.crafting.TcRecipes;
import thaumcraft.crafting.TcStack;

public final class UltimateRecipes {
    private static boolean initialized;

    private UltimateRecipes() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        // === Astral Branch ===
        TcRecipes.register(new ShapedArcaneRecipe(
            "WandCapUltimateAstralInert",
            "CAP_ultimate_astral",
            TcStack.of("thaumcraft:inert_ultimate_astral_wand_cap"),
            new AspectList().add(Aspect.ORDER, 36).add(Aspect.AIR, 36).add(Aspect.ENTROPY, 24),
            3, 2,
            List.of(
                TcIngredient.item("thaumcraft:void_metal_nugget"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:void_metal_nugget"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.EMPTY,
                TcIngredient.item("minecraft:amethyst_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WandCapUltimateAstral",
            "CAP_ultimate_astral",
            TcStack.of("thaumcraft:ultimate_astral_wand_cap"),
            6,
            new AspectList().add(Aspect.AURA, 24).add(Aspect.MAGIC, 24).add(Aspect.ORDER, 24).add(Aspect.CRYSTAL, 16),
            TcIngredient.item("thaumcraft:inert_ultimate_astral_wand_cap"),
            List.of(
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:glowstone_dust")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WandRodUltimateAstral",
            "ROD_ultimate_astral",
            TcStack.of("thaumcraft:ultimate_astral_rod"),
            7,
            new AspectList().add(Aspect.AURA, 32).add(Aspect.ORDER, 24).add(Aspect.MAGIC, 24).add(Aspect.LIGHT, 24),
            TcIngredient.item("thaumcraft:silverwood_rod"),
            List.of(
                TcIngredient.item("minecraft:nether_star"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:amethyst_shard")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "WandRodUltimateAstralStaff",
            "ROD_ultimate_astral_staff",
            TcStack.of("thaumcraft:ultimate_astral_staff_core"),
            new AspectList().add(Aspect.ORDER, 32).add(Aspect.AIR, 32),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.EMPTY, TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:ultimate_astral_rod"), TcIngredient.EMPTY,
                TcIngredient.item("thaumcraft:ultimate_astral_rod"), TcIngredient.EMPTY, TcIngredient.EMPTY
            )
        ));

        // === Osmotic Enchanter ===
        TcRecipes.register(new InfusionRecipe(
            "OsmoticEnchanter",
            "OSMOTIC_ENCHANTER",
            TcStack.of("thaumcraft:osmotic_enchanter"),
            6,
            new AspectList().add(Aspect.MAGIC, 48).add(Aspect.MIND, 32).add(Aspect.ORDER, 32).add(Aspect.AURA, 24),
            TcIngredient.item("minecraft:enchanting_table"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:obsidian")
            )
        ));

        // === KAMI / Ichor Core Materials ===
        TcRecipes.register(new ShapedArcaneRecipe(
            "KamiIchor",
            "KAMI_ICHOR",
            TcStack.of("thaumcraft:ichor", 2),
            new AspectList()
                .add(Aspect.AIR, 125).add(Aspect.EARTH, 125).add(Aspect.FIRE, 125)
                .add(Aspect.WATER, 125).add(Aspect.ORDER, 125).add(Aspect.ENTROPY, 125),
            3, 3,
            List.of(
                TcIngredient.item("minecraft:glowstone_dust"), TcIngredient.item("minecraft:diamond"), TcIngredient.item("minecraft:glowstone_dust"),
                TcIngredient.item("minecraft:ender_eye"), TcIngredient.item("minecraft:nether_star"), TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("thaumcraft:balanced_shard"), TcIngredient.item("minecraft:diamond"), TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "KamiIchorCloth",
            "KAMI_ICHOR",
            TcStack.of("thaumcraft:ichor_cloth", 3),
            new AspectList().add(Aspect.ORDER, 24).add(Aspect.AIR, 24),
            3, 3,
            List.of(
                TcIngredient.item("thaumcraft:ichor"), TcIngredient.item("thaumcraft:ichor"), TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:enchanted_fabric"), TcIngredient.item("thaumcraft:enchanted_fabric"), TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("minecraft:diamond"), TcIngredient.item("minecraft:diamond"), TcIngredient.item("minecraft:diamond")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiIchorIngot",
            "KAMI_ICHOR",
            TcStack.of("thaumcraft:ichor_ingot", 2),
            5,
            new AspectList().add(Aspect.METAL, 32).add(Aspect.MAGIC, 32).add(Aspect.CRYSTAL, 16),
            TcIngredient.item("thaumcraft:ichor"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:diamond")
            )
        ));

        // === Ichor Wand Cap & Rod ===
        TcRecipes.register(new ShapedArcaneRecipe(
            "WandCapUltimateIchorInert",
            "CAP_ultimate_ichor",
            TcStack.of("thaumcraft:inert_ultimate_ichor_wand_cap"),
            new AspectList().add(Aspect.ORDER, 60).add(Aspect.FIRE, 60).add(Aspect.AIR, 60),
            3, 2,
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"), TcIngredient.item("thaumcraft:ichor"), TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor_ingot"), TcIngredient.EMPTY, TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WandCapUltimateIchor",
            "CAP_ultimate_ichor",
            TcStack.of("thaumcraft:ultimate_ichor_wand_cap"),
            8,
            new AspectList().add(Aspect.MAGIC, 48).add(Aspect.AURA, 48).add(Aspect.ORDER, 32).add(Aspect.ENERGY, 32),
            TcIngredient.item("thaumcraft:inert_ultimate_ichor_wand_cap"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WandRodUltimateIchor",
            "ROD_ultimate_ichor",
            TcStack.of("thaumcraft:ultimate_ichor_rod"),
            10,
            new AspectList()
                .add(Aspect.AIR, 64).add(Aspect.EARTH, 64).add(Aspect.FIRE, 64)
                .add(Aspect.WATER, 64).add(Aspect.ORDER, 64).add(Aspect.ENTROPY, 64)
                .add(Aspect.AURA, 64).add(Aspect.MAGIC, 64),
            TcIngredient.item("thaumcraft:ultimate_astral_rod"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:nether_star"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor_cloth")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "WandRodUltimateIchorStaff",
            "ROD_ultimate_ichor",
            TcStack.of("thaumcraft:ultimate_ichor_staff_core"),
            new AspectList().add(Aspect.ORDER, 64).add(Aspect.FIRE, 64).add(Aspect.AIR, 64),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.EMPTY, TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:ultimate_ichor_rod"), TcIngredient.EMPTY,
                TcIngredient.item("thaumcraft:ultimate_ichor_rod"), TcIngredient.EMPTY, TcIngredient.EMPTY
            )
        ));

        // === Awakened Ichorium Tools ===
        TcRecipes.register(new InfusionRecipe(
            "AwakenedIchorPickaxe",
            "KAMI_TOOLS",
            TcStack.of("thaumcraft:awakened_ichor_pickaxe"),
            8,
            new AspectList().add(Aspect.MINE, 64).add(Aspect.FIRE, 48).add(Aspect.EARTH, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:elemental_pickaxe"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:diamond_pickaxe"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:fire_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AwakenedIchorShovel",
            "KAMI_TOOLS",
            TcStack.of("thaumcraft:awakened_ichor_shovel"),
            8,
            new AspectList().add(Aspect.EARTH, 64).add(Aspect.TOOL, 48).add(Aspect.MOTION, 32).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:elemental_shovel"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:diamond_shovel"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:earth_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AwakenedIchorAxe",
            "KAMI_TOOLS",
            TcStack.of("thaumcraft:awakened_ichor_axe"),
            8,
            new AspectList().add(Aspect.TREE, 64).add(Aspect.WATER, 48).add(Aspect.TOOL, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:elemental_axe"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:diamond_axe"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:water_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AwakenedIchorSword",
            "KAMI_TOOLS",
            TcStack.of("thaumcraft:awakened_ichor_sword"),
            8,
            new AspectList().add(Aspect.WEAPON, 64).add(Aspect.AIR, 48).add(Aspect.ENERGY, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:elemental_sword"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:diamond_sword"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:air_shard")
            )
        ));

        // === KAMI Robes of the Stratosphere (Armor) ===
        TcRecipes.register(new InfusionRecipe(
            "KamiIchorHelmet",
            "KAMI_ARMOR",
            TcStack.of("thaumcraft:ichor_helmet"),
            9,
            new AspectList().add(Aspect.ARMOR, 48).add(Aspect.SENSES, 48).add(Aspect.WATER, 32).add(Aspect.LIGHT, 32),
            TcIngredient.item("thaumcraft:goggles_of_revealing"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:golden_helmet"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("minecraft:golden_carrot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiIchorChestplate",
            "KAMI_ARMOR",
            TcStack.of("thaumcraft:ichor_chestplate"),
            10,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.FLIGHT, 64).add(Aspect.AIR, 64).add(Aspect.AURA, 32),
            TcIngredient.item("thaumcraft:hover_harness"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:nether_star"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiIchorLeggings",
            "KAMI_ARMOR",
            TcStack.of("thaumcraft:ichor_leggings"),
            9,
            new AspectList().add(Aspect.ARMOR, 48).add(Aspect.FIRE, 64).add(Aspect.HEAL, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:thaumium_leggings"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:magma_cream"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("minecraft:blaze_powder")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiIchorBoots",
            "KAMI_ARMOR",
            TcStack.of("thaumcraft:ichor_boots"),
            9,
            new AspectList().add(Aspect.ARMOR, 48).add(Aspect.TRAVEL, 64).add(Aspect.MOTION, 48).add(Aspect.EARTH, 32),
            TcIngredient.item("thaumcraft:boots_traveller"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:air_shard")
            )
        ));

        // === Astral Sovereign Ultimate Ichor Armor (3D Fusion: KAMI Ichor + ProjectE Gem Armor) ===
        boolean hasProjectE = net.neoforged.fml.ModList.get().isLoaded("projecte");
        String gemHelm = hasProjectE ? "projecte:gem_helmet" : "thaumcraft:runic_guardian_helmet";
        String gemChest = hasProjectE ? "projecte:gem_chestplate" : "thaumcraft:runic_guardian_chestplate";
        String gemLegs = hasProjectE ? "projecte:gem_leggings" : "thaumcraft:runic_guardian_leggings";
        String gemBoots = hasProjectE ? "projecte:gem_boots" : "thaumcraft:runic_guardian_boots";
        String redMatter = hasProjectE ? "projecte:red_matter" : "minecraft:nether_star";

        TcRecipes.register(new InfusionRecipe(
            "UltimateIchorHelmet",
            "ULTIMATE_ICHOR_ARMOR",
            TcStack.of("thaumcraft:ultimate_ichor_helmet"),
            10,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.MAGIC, 64).add(Aspect.SENSES, 64).add(Aspect.AURA, 48).add(Aspect.LIGHT, 48).add(Aspect.VOID, 32),
            TcIngredient.item("thaumcraft:ichor_helmet"),
            List.of(
                TcIngredient.item(gemHelm),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateIchorChestplate",
            "ULTIMATE_ICHOR_ARMOR",
            TcStack.of("thaumcraft:ultimate_ichor_chestplate"),
            10,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.FLIGHT, 64).add(Aspect.MAGIC, 64).add(Aspect.AURA, 64).add(Aspect.ENERGY, 48).add(Aspect.VOID, 32),
            TcIngredient.item("thaumcraft:ichor_chestplate"),
            List.of(
                TcIngredient.item(gemChest),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateIchorLeggings",
            "ULTIMATE_ICHOR_ARMOR",
            TcStack.of("thaumcraft:ultimate_ichor_leggings"),
            10,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.FIRE, 64).add(Aspect.HEAL, 64).add(Aspect.MAGIC, 64).add(Aspect.AURA, 48).add(Aspect.VOID, 32),
            TcIngredient.item("thaumcraft:ichor_leggings"),
            List.of(
                TcIngredient.item(gemLegs),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateIchorBoots",
            "ULTIMATE_ICHOR_ARMOR",
            TcStack.of("thaumcraft:ultimate_ichor_boots"),
            10,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.TRAVEL, 64).add(Aspect.MOTION, 64).add(Aspect.MAGIC, 64).add(Aspect.AURA, 48).add(Aspect.VOID, 32),
            TcIngredient.item("thaumcraft:ichor_boots"),
            List.of(
                TcIngredient.item(gemBoots),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        // === Crimson Ultimate Ichor Arsenal (Fusion: Awakened Ichor Tools + ProjectE Red Matter Tools) ===
        String rmSword = hasProjectE ? "projecte:rm_sword" : "thaumcraft:crimson_blade";
        String rmPick = hasProjectE ? "projecte:rm_pick" : "thaumcraft:primal_crusher";
        String rmAxe = hasProjectE ? "projecte:rm_axe" : "thaumcraft:elemental_axe";
        String rmShovel = hasProjectE ? "projecte:rm_shovel" : "thaumcraft:elemental_shovel";

        TcRecipes.register(new InfusionRecipe(
            "CrimsonIchorSword",
            "ULTIMATE_ICHOR_TOOLS",
            TcStack.of("thaumcraft:crimson_ichor_sword"),
            10,
            new AspectList().add(Aspect.WEAPON, 64).add(Aspect.MAGIC, 64).add(Aspect.FIRE, 48).add(Aspect.AURA, 48).add(Aspect.VOID, 32),
            TcIngredient.item("thaumcraft:awakened_ichor_sword"),
            List.of(
                TcIngredient.item(rmSword),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "CrimsonIchorPickaxe",
            "ULTIMATE_ICHOR_TOOLS",
            TcStack.of("thaumcraft:crimson_ichor_pickaxe"),
            10,
            new AspectList().add(Aspect.MINE, 64).add(Aspect.TOOL, 64).add(Aspect.MAGIC, 64).add(Aspect.AURA, 48).add(Aspect.EARTH, 48),
            TcIngredient.item("thaumcraft:awakened_ichor_pickaxe"),
            List.of(
                TcIngredient.item(rmPick),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "CrimsonIchorAxe",
            "ULTIMATE_ICHOR_TOOLS",
            TcStack.of("thaumcraft:crimson_ichor_axe"),
            10,
            new AspectList().add(Aspect.TREE, 64).add(Aspect.TOOL, 64).add(Aspect.WEAPON, 48).add(Aspect.MAGIC, 64).add(Aspect.AURA, 48),
            TcIngredient.item("thaumcraft:awakened_ichor_axe"),
            List.of(
                TcIngredient.item(rmAxe),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "CrimsonIchorShovel",
            "ULTIMATE_ICHOR_TOOLS",
            TcStack.of("thaumcraft:crimson_ichor_shovel"),
            10,
            new AspectList().add(Aspect.EARTH, 64).add(Aspect.TOOL, 64).add(Aspect.MOTION, 48).add(Aspect.MAGIC, 64).add(Aspect.AURA, 48),
            TcIngredient.item("thaumcraft:awakened_ichor_shovel"),
            List.of(
                TcIngredient.item(rmShovel),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:primordial_pearl"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item(redMatter),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        // === Remaining KAMI Relics & Foci ===
        TcRecipes.register(new InfusionRecipe(
            "KamiIchorPouch",
            "KAMI_UTILITIES",
            TcStack.of("thaumcraft:ichor_pouch"),
            7,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.CLOTH, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:focus_pouch"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("minecraft:ender_chest"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_cloth"),
                TcIngredient.item("minecraft:diamond")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiBlackHoleTalisman",
            "KAMI_UTILITIES",
            TcStack.of("thaumcraft:black_hole_talisman"),
            8,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.DARKNESS, 48).add(Aspect.GREED, 32).add(Aspect.MAGIC, 32),
            TcIngredient.item("minecraft:ender_eye"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:ender_chest"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:obsidian")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiCelestialGateway",
            "KAMI_CELESTIAL",
            TcStack.of("thaumcraft:celestial_gateway"),
            7,
            new AspectList().add(Aspect.TRAVEL, 64).add(Aspect.AIR, 48).add(Aspect.ORDER, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("minecraft:obsidian"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:glowstone"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:ender_pearl")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "KamiSkyPearl",
            "KAMI_CELESTIAL",
            TcStack.of("thaumcraft:sky_pearl", 2),
            new AspectList().add(Aspect.AIR, 32).add(Aspect.ORDER, 32).add(Aspect.WATER, 32),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:ichor"), TcIngredient.EMPTY,
                TcIngredient.item("minecraft:ender_pearl"), TcIngredient.item("minecraft:diamond"), TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:ichor"), TcIngredient.EMPTY
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiFocusCelestialRecall",
            "KAMI_CELESTIAL",
            TcStack.of("thaumcraft:focus_celestial_recall"),
            6,
            new AspectList().add(Aspect.TRAVEL, 48).add(Aspect.AIR, 32).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:sky_pearl"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:quartz")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiFocusShadowbeam",
            "KAMI_FOCI",
            TcStack.of("thaumcraft:focus_shadowbeam"),
            8,
            new AspectList().add(Aspect.DARKNESS, 48).add(Aspect.WEAPON, 48).add(Aspect.ENTROPY, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:focus_shock"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:arrow"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:quartz")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "KamiFocusXpDrain",
            "KAMI_FOCI",
            TcStack.of("thaumcraft:focus_xp_drain"),
            6,
            new AspectList().add(Aspect.MIND, 48).add(Aspect.AURA, 48).add(Aspect.MAGIC, 32),
            TcIngredient.item("minecraft:experience_bottle"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:emerald"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:gold_ingot")
            )
        ));

        // === Node Breeding Altar ===
        TcRecipes.register(new InfusionRecipe(
            "NodeBreederAltar",
            "NODE_BREEDING",
            TcStack.of("thaumcraft:node_breeder"),
            7,
            new AspectList().add(Aspect.AURA, 64).add(Aspect.EXCHANGE, 48).add(Aspect.MAGIC, 48).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:node_stabilizer"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Node Transmuter ===
        TcRecipes.register(new InfusionRecipe(
            "NodeTransmuter",
            "NODE_TRANSMUTER",
            TcStack.of("thaumcraft:node_transmuter"),
            6,
            new AspectList().add(Aspect.EXCHANGE, 48).add(Aspect.AURA, 48).add(Aspect.MAGIC, 32).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:node_stabilizer"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        // === Node Feeding Pedestal ===
        TcRecipes.register(new InfusionRecipe(
            "NodeFeeder",
            "NODE_FEEDER",
            TcStack.of("thaumcraft:node_feeder"),
            5,
            new AspectList().add(Aspect.AURA, 40).add(Aspect.LIFE, 32).add(Aspect.CRYSTAL, 32).add(Aspect.MAGIC, 24),
            TcIngredient.item("thaumcraft:arcane_pedestal"),
            List.of(
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:gold_ingot")
            )
        ));

        // === Transvector Dislocator & Binder ===
        TcRecipes.register(new InfusionRecipe(
            "TransvectorDislocator",
            "TRANSVECTOR_DISLOCATOR",
            TcStack.of("thaumcraft:transvector_dislocator"),
            5,
            new AspectList().add(Aspect.TRAVEL, 40).add(Aspect.EXCHANGE, 32).add(Aspect.MECHANISM, 32).add(Aspect.MAGIC, 24),
            TcIngredient.item("minecraft:piston"),
            List.of(
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:arcane_stone"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:arcane_stone"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "TransvectorBinder",
            "TRANSVECTOR_DISLOCATOR",
            TcStack.of("thaumcraft:transvector_binder"),
            new AspectList().add(Aspect.ORDER, 20).add(Aspect.AIR, 20),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.EMPTY, TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:thaumium_ingot"), TcIngredient.EMPTY,
                TcIngredient.item("thaumcraft:greatwood_log"), TcIngredient.EMPTY, TcIngredient.EMPTY
            )
        ));

        // === Classic Thaumic Tinkerer Foci ===
        TcRecipes.register(new InfusionRecipe(
            "TTFocusTelekinesis",
            "TT_CLASSIC_FOCI",
            TcStack.of("thaumcraft:focus_telekinesis"),
            5,
            new AspectList().add(Aspect.MOTION, 32).add(Aspect.AIR, 32).add(Aspect.MAGIC, 24).add(Aspect.ORDER, 24),
            TcIngredient.item("minecraft:quartz"),
            List.of(
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:feather")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TTFocusSmelt",
            "TT_CLASSIC_FOCI",
            TcStack.of("thaumcraft:focus_smelt"),
            5,
            new AspectList().add(Aspect.FIRE, 48).add(Aspect.ENTROPY, 32).add(Aspect.CRAFT, 24),
            TcIngredient.item("thaumcraft:focus_fire"),
            List.of(
                TcIngredient.item("minecraft:blaze_rod"),
                TcIngredient.item("minecraft:furnace"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:magma_cream")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TTFocusDeflect",
            "TT_CLASSIC_FOCI",
            TcStack.of("thaumcraft:focus_deflect"),
            5,
            new AspectList().add(Aspect.ARMOR, 32).add(Aspect.AIR, 32).add(Aspect.ORDER, 32),
            TcIngredient.item("minecraft:shield"),
            List.of(
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TTFocusHeal",
            "TT_CLASSIC_FOCI",
            TcStack.of("thaumcraft:focus_heal"),
            6,
            new AspectList().add(Aspect.HEAL, 40).add(Aspect.LIFE, 32).add(Aspect.ORDER, 24),
            TcIngredient.item("minecraft:golden_apple"),
            List.of(
                TcIngredient.item("minecraft:glistering_melon_slice"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("minecraft:ghast_tear")
            )
        ));

        // === Primal Aura Heart & Staff of Creation ===
        TcRecipes.register(new InfusionRecipe(
            "PrimalAuraHeart",
            "NODE_EMPIRE",
            TcStack.of("thaumcraft:primal_aura_heart"),
            9,
            new AspectList().add(Aspect.AURA, 80).add(Aspect.ELDRITCH, 64).add(Aspect.MAGIC, 64).add(Aspect.ENERGY, 48),
            TcIngredient.item("minecraft:nether_star"),
            List.of(
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("thaumcraft:shard_of_creation"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:entropy_shard")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "WandCapUltimateCreationInert",
            "CAP_ultimate_creation",
            TcStack.of("thaumcraft:inert_ultimate_creation_wand_cap"),
            new AspectList().add(Aspect.ORDER, 80).add(Aspect.AIR, 80).add(Aspect.FIRE, 80).add(Aspect.WATER, 80).add(Aspect.EARTH, 80).add(Aspect.ENTROPY, 80),
            3, 2,
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:primal_aura_heart"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.EMPTY,
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WandCapUltimateCreation",
            "CAP_ultimate_creation",
            TcStack.of("thaumcraft:ultimate_creation_wand_cap"),
            10,
            new AspectList().add(Aspect.AURA, 96).add(Aspect.MAGIC, 96).add(Aspect.ORDER, 64).add(Aspect.ENERGY, 64),
            TcIngredient.item("thaumcraft:inert_ultimate_creation_wand_cap"),
            List.of(
                TcIngredient.item("thaumcraft:primal_aura_heart"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WandRodUltimateCreation",
            "ROD_ultimate_creation",
            TcStack.of("thaumcraft:ultimate_creation_rod"),
            10,
            new AspectList().add(Aspect.AURA, 128).add(Aspect.MAGIC, 128).add(Aspect.LIGHT, 64).add(Aspect.ENERGY, 64),
            TcIngredient.item("thaumcraft:ultimate_ichor_rod"),
            List.of(
                TcIngredient.item("thaumcraft:primal_aura_heart"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("minecraft:nether_star"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:primal_aura_heart"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "WandRodUltimateCreationStaff",
            "ROD_ultimate_creation",
            TcStack.of("thaumcraft:ultimate_creation_staff_core"),
            new AspectList().add(Aspect.AIR, 100).add(Aspect.EARTH, 100).add(Aspect.FIRE, 100).add(Aspect.WATER, 100).add(Aspect.ORDER, 100).add(Aspect.ENTROPY, 100),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.EMPTY, TcIngredient.item("thaumcraft:primal_aura_heart"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:ultimate_creation_rod"), TcIngredient.EMPTY,
                TcIngredient.item("thaumcraft:ultimate_creation_rod"), TcIngredient.EMPTY, TcIngredient.EMPTY
            )
        ));

        // === Thaumic Horizons ===
        TcRecipes.register(new InfusionRecipe(
            "ThCurativeVat",
            "TH_CURATIVE_VAT",
            TcStack.of("thaumcraft:curative_vat"),
            6,
            new AspectList().add(Aspect.HEAL, 48).add(Aspect.LIFE, 48).add(Aspect.WATER, 32).add(Aspect.MAGIC, 32),
            TcIngredient.item("minecraft:cauldron"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:warded_glass"),
                TcIngredient.item("minecraft:golden_apple"),
                TcIngredient.item("thaumcraft:warded_glass"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "ThBloodSyringe",
            "TH_CURATIVE_VAT",
            TcStack.of("thaumcraft:blood_syringe"),
            new AspectList().add(Aspect.ORDER, 15).add(Aspect.WATER, 15),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.EMPTY, TcIngredient.item("minecraft:iron_nugget"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:glass_phial"), TcIngredient.EMPTY,
                TcIngredient.item("thaumcraft:thaumium_nugget"), TcIngredient.EMPTY, TcIngredient.EMPTY
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThAwakenedBlood",
            "TH_CURATIVE_VAT",
            TcStack.of("thaumcraft:awakened_blood", 4),
            4,
            new AspectList().add(Aspect.LIFE, 32).add(Aspect.HEAL, 24).add(Aspect.MAGIC, 16),
            TcIngredient.item("minecraft:glistering_melon_slice"),
            List.of(
                TcIngredient.item("minecraft:redstone"),
                TcIngredient.item("minecraft:ghast_tear"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:redstone")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThVoidPutty",
            "TH_CURATIVE_VAT",
            TcStack.of("thaumcraft:void_putty", 2),
            5,
            new AspectList().add(Aspect.VOID, 32).add(Aspect.TOOL, 24).add(Aspect.EXCHANGE, 24),
            TcIngredient.item("minecraft:slime_ball"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:void_seed")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThQuicksilverLimbs",
            "TH_SELF_INFUSION",
            TcStack.of("thaumcraft:quicksilver_limbs"),
            6,
            new AspectList().add(Aspect.MOTION, 48).add(Aspect.AIR, 32).add(Aspect.FLESH, 32),
            TcIngredient.item("thaumcraft:awakened_blood"),
            List.of(
                TcIngredient.item("thaumcraft:quicksilver"),
                TcIngredient.item("minecraft:sugar"),
                TcIngredient.item("minecraft:rabbit_foot"),
                TcIngredient.item("thaumcraft:quicksilver"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:feather")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThDiamondSkin",
            "TH_SELF_INFUSION",
            TcStack.of("thaumcraft:diamond_skin"),
            6,
            new AspectList().add(Aspect.ARMOR, 48).add(Aspect.CRYSTAL, 32).add(Aspect.EARTH, 32),
            TcIngredient.item("thaumcraft:awakened_blood"),
            List.of(
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:obsidian")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThChameleonSkin",
            "TH_SELF_INFUSION",
            TcStack.of("thaumcraft:chameleon_skin"),
            6,
            new AspectList().add(Aspect.SENSES, 48).add(Aspect.DARKNESS, 32).add(Aspect.AIR, 32),
            TcIngredient.item("thaumcraft:awakened_blood"),
            List.of(
                TcIngredient.item("minecraft:golden_carrot"),
                TcIngredient.item("minecraft:fermented_spider_eye"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("minecraft:golden_carrot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThEnderHeart",
            "TH_SELF_INFUSION",
            TcStack.of("thaumcraft:ender_heart"),
            8,
            new AspectList().add(Aspect.TRAVEL, 64).add(Aspect.ELDRITCH, 48).add(Aspect.LIFE, 48),
            TcIngredient.item("thaumcraft:awakened_blood"),
            List.of(
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("minecraft:chorus_fruit"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("minecraft:golden_apple"),
                TcIngredient.item("thaumcraft:void_seed")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThFocusContainment",
            "TH_FOCI",
            TcStack.of("thaumcraft:focus_containment"),
            6,
            new AspectList().add(Aspect.TRAP, 48).add(Aspect.SOUL, 32).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:warded_jar"),
            List.of(
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThFocusDisintegration",
            "TH_FOCI",
            TcStack.of("thaumcraft:focus_disintegration"),
            6,
            new AspectList().add(Aspect.ENTROPY, 48).add(Aspect.MINE, 40).add(Aspect.WEAPON, 32),
            TcIngredient.item("thaumcraft:focus_excavation"),
            List.of(
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:tnt"),
                TcIngredient.item("thaumcraft:fire_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "ThFocusIllumination",
            "TH_FOCI",
            TcStack.of("thaumcraft:focus_illumination"),
            4,
            new AspectList().add(Aspect.LIGHT, 40).add(Aspect.FIRE, 24).add(Aspect.AIR, 24),
            TcIngredient.item("thaumcraft:nitor"),
            List.of(
                TcIngredient.item("minecraft:glowstone_dust"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:glowstone_dust")
            )
        ));

        // === Witching Gadgets ===
        TcRecipes.register(new InfusionRecipe(
            "WgCloakRaven",
            "WG_CLOAKS",
            TcStack.of("thaumcraft:cloak_raven"),
            4,
            new AspectList().add(Aspect.FLIGHT, 36).add(Aspect.AIR, 32).add(Aspect.CLOTH, 24),
            TcIngredient.item("thaumcraft:enchanted_fabric"),
            List.of(
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:black_wool"),
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:black_wool")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgCloakWolf",
            "WG_CLOAKS",
            TcStack.of("thaumcraft:cloak_wolf"),
            5,
            new AspectList().add(Aspect.BEAST, 36).add(Aspect.WEAPON, 32).add(Aspect.CLOTH, 24),
            TcIngredient.item("thaumcraft:enchanted_fabric"),
            List.of(
                TcIngredient.item("minecraft:bone"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:leather"),
                TcIngredient.item("minecraft:blaze_powder"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:leather")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgCloakStorage",
            "WG_CLOAKS",
            TcStack.of("thaumcraft:cloak_storage"),
            5,
            new AspectList().add(Aspect.VOID, 36).add(Aspect.CLOTH, 32).add(Aspect.GREED, 24),
            TcIngredient.item("thaumcraft:enchanted_fabric"),
            List.of(
                TcIngredient.item("minecraft:ender_chest"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:leather"),
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:leather")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgSaunaStove",
            "WG_SAUNA_GADGETS",
            TcStack.of("thaumcraft:sauna_stove"),
            4,
            new AspectList().add(Aspect.FIRE, 32).add(Aspect.WATER, 32).add(Aspect.HEAL, 32).add(Aspect.ORDER, 24),
            TcIngredient.item("thaumcraft:arcane_stone"),
            List.of(
                TcIngredient.item("thaumcraft:bath_salts"),
                TcIngredient.item("thaumcraft:nitor"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:water_bucket"),
                TcIngredient.item("thaumcraft:bath_salts"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgRingLuck",
            "WG_SAUNA_GADGETS",
            TcStack.of("thaumcraft:wg_ring_luck"),
            5,
            new AspectList().add(Aspect.GREED, 40).add(Aspect.MAGIC, 32).add(Aspect.ORDER, 24),
            TcIngredient.item("thaumcraft:mundane_ring"),
            List.of(
                TcIngredient.item("thaumcraft:gold_coin"),
                TcIngredient.item("minecraft:emerald"),
                TcIngredient.item("minecraft:rabbit_foot"),
                TcIngredient.item("thaumcraft:gold_coin"),
                TcIngredient.item("minecraft:lapis_lazuli"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgVambraceHaste",
            "WG_SAUNA_GADGETS",
            TcStack.of("thaumcraft:wg_vambrace_haste"),
            5,
            new AspectList().add(Aspect.MOTION, 40).add(Aspect.TOOL, 32).add(Aspect.AIR, 24),
            TcIngredient.item("thaumcraft:thaumium_ingot"),
            List.of(
                TcIngredient.item("thaumcraft:quicksilver"),
                TcIngredient.item("minecraft:redstone"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("minecraft:sugar"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgHungryBag",
            "WG_SAUNA_GADGETS",
            TcStack.of("thaumcraft:wg_hungry_bag"),
            5,
            new AspectList().add(Aspect.HUNGER, 40).add(Aspect.VOID, 32).add(Aspect.GREED, 24),
            TcIngredient.item("thaumcraft:hungry_chest"),
            List.of(
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("minecraft:leather")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgPrimordialSword",
            "WG_PRIMORDIAL_GEAR",
            TcStack.of("thaumcraft:primordial_sword"),
            8,
            new AspectList()
                .add(Aspect.WEAPON, 64).add(Aspect.MAGIC, 48).add(Aspect.AURA, 40)
                .add(Aspect.FIRE, 32).add(Aspect.AIR, 32).add(Aspect.ENTROPY, 32),
            TcIngredient.item("thaumcraft:void_sword"),
            List.of(
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgPrimordialHammer",
            "WG_PRIMORDIAL_GEAR",
            TcStack.of("thaumcraft:primordial_hammer"),
            8,
            new AspectList()
                .add(Aspect.MINE, 64).add(Aspect.EARTH, 48).add(Aspect.FIRE, 40)
                .add(Aspect.TOOL, 32).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:void_pickaxe"),
            List.of(
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "WgPrimordialAxe",
            "WG_PRIMORDIAL_GEAR",
            TcStack.of("thaumcraft:primordial_axe"),
            8,
            new AspectList()
                .add(Aspect.TREE, 64).add(Aspect.TOOL, 48).add(Aspect.AIR, 40)
                .add(Aspect.WATER, 32).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:void_axe"),
            List.of(
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        // === Tainted Magic ===
        TcRecipes.register(new InfusionRecipe(
            "TmShadowMetalIngot",
            "TM_SHADOW_METAL",
            TcStack.of("thaumcraft:shadow_metal_ingot", 2),
            5,
            new AspectList().add(Aspect.DARKNESS, 32).add(Aspect.METAL, 24).add(Aspect.VOID, 24),
            TcIngredient.item("thaumcraft:void_metal_ingot"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:obsidian"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmShardOfCreation",
            "TM_SHADOW_METAL",
            TcStack.of("thaumcraft:shard_of_creation"),
            9,
            new AspectList()
                .add(Aspect.AURA, 48).add(Aspect.ELDRITCH, 48).add(Aspect.MAGIC, 48)
                .add(Aspect.ORDER, 32).add(Aspect.ENTROPY, 32),
            TcIngredient.item("thaumcraft:balanced_shard"),
            List.of(
                TcIngredient.item("minecraft:nether_star"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:void_seed")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmShadowFortressHelmet",
            "TM_SHADOW_ARMOR",
            TcStack.of("thaumcraft:shadow_fortress_helmet"),
            7,
            new AspectList().add(Aspect.ARMOR, 48).add(Aspect.DARKNESS, 40).add(Aspect.SENSES, 32).add(Aspect.VOID, 32),
            TcIngredient.item("thaumcraft:fortress_helmet"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:goggles_of_revealing"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmShadowFortressChestplate",
            "TM_SHADOW_ARMOR",
            TcStack.of("thaumcraft:shadow_fortress_chestplate"),
            8,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.DARKNESS, 48).add(Aspect.VOID, 40).add(Aspect.MAGIC, 32),
            TcIngredient.item("thaumcraft:fortress_chestplate"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:shard_of_creation"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmShadowFortressLeggings",
            "TM_SHADOW_ARMOR",
            TcStack.of("thaumcraft:shadow_fortress_leggings"),
            7,
            new AspectList().add(Aspect.ARMOR, 56).add(Aspect.DARKNESS, 40).add(Aspect.VOID, 32).add(Aspect.METAL, 32),
            TcIngredient.item("thaumcraft:fortress_leggings"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmVoidwalkerBoots",
            "TM_SHADOW_ARMOR",
            TcStack.of("thaumcraft:voidwalker_boots"),
            8,
            new AspectList().add(Aspect.TRAVEL, 64).add(Aspect.VOID, 48).add(Aspect.MOTION, 48).add(Aspect.FLIGHT, 32),
            TcIngredient.item("thaumcraft:boots_traveller"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:void_seed")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmPrimalBlade",
            "TM_WEAPONS_CHARM",
            TcStack.of("thaumcraft:primal_blade"),
            9,
            new AspectList()
                .add(Aspect.WEAPON, 64).add(Aspect.DARKNESS, 64).add(Aspect.ELDRITCH, 48)
                .add(Aspect.AURA, 48).add(Aspect.ENTROPY, 40),
            TcIngredient.item("thaumcraft:crimson_blade"),
            List.of(
                TcIngredient.item("thaumcraft:shard_of_creation"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:ichor_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmThaumicDisassembler",
            "TM_WEAPONS_CHARM",
            TcStack.of("thaumcraft:thaumic_disassembler"),
            8,
            new AspectList()
                .add(Aspect.TOOL, 64).add(Aspect.MINE, 64).add(Aspect.MECHANISM, 48)
                .add(Aspect.DARKNESS, 40).add(Aspect.MAGIC, 40),
            TcIngredient.item("thaumcraft:primal_crusher"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:shard_of_creation"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmFlyteCharm",
            "TM_WEAPONS_CHARM",
            TcStack.of("thaumcraft:flyte_charm"),
            8,
            new AspectList().add(Aspect.FLIGHT, 64).add(Aspect.AIR, 64).add(Aspect.MAGIC, 48).add(Aspect.AURA, 40),
            TcIngredient.item("thaumcraft:primal_charm"),
            List.of(
                TcIngredient.item("thaumcraft:shard_of_creation"),
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("minecraft:elytra"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmFocusDarkMatter",
            "TM_FOCI",
            TcStack.of("thaumcraft:focus_dark_matter"),
            7,
            new AspectList().add(Aspect.DARKNESS, 64).add(Aspect.ENTROPY, 48).add(Aspect.VOID, 48).add(Aspect.WEAPON, 32),
            TcIngredient.item("thaumcraft:focus_primal"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmFocusShockwave",
            "TM_FOCI",
            TcStack.of("thaumcraft:focus_shockwave"),
            6,
            new AspectList().add(Aspect.AIR, 48).add(Aspect.MOTION, 48).add(Aspect.ENERGY, 40),
            TcIngredient.item("thaumcraft:focus_shock"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:gunpowder"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TmFocusTaintSwarm",
            "TM_FOCI",
            TcStack.of("thaumcraft:focus_taint_swarm"),
            7,
            new AspectList().add(Aspect.TAINT, 64).add(Aspect.POISON, 48).add(Aspect.ENTROPY, 40),
            TcIngredient.item("thaumcraft:focus_nine_hells"),
            List.of(
                TcIngredient.item("thaumcraft:tainted_goo"),
                TcIngredient.item("thaumcraft:taint_tendril"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:tainted_goo")
            )
        ));

        // === Automagy ===
        TcRecipes.register(new InfusionRecipe(
            "AmInventariumCore",
            "AM_INVENTARIUM",
            TcStack.of("thaumcraft:inventarium_core"),
            6,
            new AspectList().add(Aspect.MIND, 48).add(Aspect.VOID, 40).add(Aspect.ORDER, 40).add(Aspect.MAGIC, 32),
            TcIngredient.item("minecraft:ender_chest"),
            List.of(
                TcIngredient.item("thaumcraft:zombie_brain"),
                TcIngredient.item("thaumcraft:mirrored_glass"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:mirrored_glass"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmCrystallineEye",
            "AM_INVENTARIUM",
            TcStack.of("thaumcraft:crystalline_eye"),
            5,
            new AspectList().add(Aspect.SENSES, 36).add(Aspect.CRYSTAL, 32).add(Aspect.TRAVEL, 24),
            TcIngredient.item("minecraft:ender_eye"),
            List.of(
                TcIngredient.item("thaumcraft:mirrored_glass"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmHungryHandMirror",
            "AM_INVENTARIUM",
            TcStack.of("thaumcraft:hungry_hand_mirror"),
            5,
            new AspectList().add(Aspect.HUNGER, 40).add(Aspect.TRAVEL, 32).add(Aspect.VOID, 24),
            TcIngredient.item("thaumcraft:hand_mirror"),
            List.of(
                TcIngredient.item("thaumcraft:hungry_chest"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:entropy_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmAlchemicalBoiler",
            "AM_MACHINES",
            TcStack.of("thaumcraft:alchemical_boiler"),
            4,
            new AspectList().add(Aspect.WATER, 40).add(Aspect.FIRE, 32).add(Aspect.CRAFT, 24),
            TcIngredient.item("minecraft:cauldron"),
            List.of(
                TcIngredient.item("thaumcraft:nitor"),
                TcIngredient.item("minecraft:water_bucket"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmThirstyTank",
            "AM_MACHINES",
            TcStack.of("thaumcraft:thirsty_tank"),
            4,
            new AspectList().add(Aspect.WATER, 48).add(Aspect.PLANT, 32).add(Aspect.LIFE, 24),
            TcIngredient.item("thaumcraft:warded_jar"),
            List.of(
                TcIngredient.item("minecraft:water_bucket"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("minecraft:bone_block"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("thaumcraft:arcane_stone"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmMendingFont",
            "AM_MACHINES",
            TcStack.of("thaumcraft:mending_font"),
            6,
            new AspectList().add(Aspect.TOOL, 48).add(Aspect.HEAL, 40).add(Aspect.ORDER, 36).add(Aspect.MAGIC, 32),
            TcIngredient.item("minecraft:anvil"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:experience_bottle"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:experience_bottle"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmCrystalBrain",
            "AM_CURIOS",
            TcStack.of("thaumcraft:crystal_brain"),
            5,
            new AspectList().add(Aspect.MIND, 48).add(Aspect.CRYSTAL, 32).add(Aspect.ORDER, 24),
            TcIngredient.item("thaumcraft:zombie_brain"),
            List.of(
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:experience_bottle"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmAvaricePearl",
            "AM_CURIOS",
            TcStack.of("thaumcraft:avarice_pearl"),
            6,
            new AspectList().add(Aspect.GREED, 48).add(Aspect.MAGIC, 32).add(Aspect.CRYSTAL, 24),
            TcIngredient.item("minecraft:ender_pearl"),
            List.of(
                TcIngredient.item("thaumcraft:gold_coin"),
                TcIngredient.item("minecraft:emerald"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:gold_coin"),
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmEmberHeart",
            "AM_CURIOS",
            TcStack.of("thaumcraft:ember_heart"),
            5,
            new AspectList().add(Aspect.FIRE, 48).add(Aspect.ENERGY, 32).add(Aspect.LIFE, 24),
            TcIngredient.item("thaumcraft:nitor"),
            List.of(
                TcIngredient.item("minecraft:blaze_rod"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:magma_cream"),
                TcIngredient.item("thaumcraft:alumentum")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "AmEnderDisjunctionRing",
            "AM_CURIOS",
            TcStack.of("thaumcraft:ender_disjunction_ring"),
            6,
            new AspectList().add(Aspect.TRAP, 48).add(Aspect.TRAVEL, 40).add(Aspect.ELDRITCH, 32),
            TcIngredient.item("thaumcraft:mundane_ring"),
            List.of(
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:chorus_fruit"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        // === Vis Empire (Hybrid Node Mastery) ===
        TcRecipes.register(new InfusionRecipe(
            "VeAuraBeacon",
            "NODE_EMPIRE",
            TcStack.of("thaumcraft:aura_beacon"),
            7,
            new AspectList().add(Aspect.AURA, 64).add(Aspect.LIGHT, 48).add(Aspect.ENERGY, 48).add(Aspect.ORDER, 32),
            TcIngredient.item("minecraft:beacon"),
            List.of(
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_block")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "VeNodeEssentiaCondenser",
            "NODE_EMPIRE",
            TcStack.of("thaumcraft:node_essentia_condenser"),
            6,
            new AspectList().add(Aspect.AURA, 48).add(Aspect.EXCHANGE, 48).add(Aspect.MAGIC, 40).add(Aspect.WATER, 32),
            TcIngredient.item("thaumcraft:warded_jar"),
            List.of(
                TcIngredient.item("thaumcraft:vis_filter"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:mirrored_glass"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "VeNodeStabilizerPrism",
            "NODE_EMPIRE",
            TcStack.of("thaumcraft:node_stabilizer_prism"),
            7,
            new AspectList().add(Aspect.ORDER, 64).add(Aspect.TRAP, 48).add(Aspect.AURA, 48).add(Aspect.CRYSTAL, 32),
            TcIngredient.item("thaumcraft:advanced_node_stabilizer"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:amethyst_block"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:primal_charm"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:amethyst_block")
            )
        ));

        TcRecipes.register(new ShapedArcaneRecipe(
            "VeNodeResonator",
            "NODE_EMPIRE",
            TcStack.of("thaumcraft:node_resonator"),
            new AspectList().add(Aspect.ORDER, 30).add(Aspect.AIR, 30).add(Aspect.WATER, 20),
            3, 3,
            List.of(
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:balanced_shard"), TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.EMPTY, TcIngredient.item("thaumcraft:thaumium_ingot"), TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"), TcIngredient.EMPTY, TcIngredient.EMPTY
            )
        ));

        // === QoL: Nodes & Infusion Altar ===
        TcRecipes.register(new InfusionRecipe(
            "QolFocusNodeJar",
            "ULTIMATE_QOL",
            TcStack.of("thaumcraft:focus_node_jar"),
            6,
            new AspectList().add(Aspect.AURA, 64).add(Aspect.TRAP, 48).add(Aspect.ORDER, 48).add(Aspect.CRYSTAL, 32),
            TcIngredient.item("thaumcraft:warded_jar"),
            List.of(
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "QolMatrixStabilizer",
            "ULTIMATE_QOL",
            TcStack.of("thaumcraft:matrix_stabilizer"),
            5,
            new AspectList().add(Aspect.ORDER, 64).add(Aspect.MAGIC, 48).add(Aspect.CRYSTAL, 32).add(Aspect.AURA, 32),
            TcIngredient.item("thaumcraft:arcane_stone_bricks"),
            List.of(
                TcIngredient.item("thaumcraft:mixed_crystal_cluster"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:amethyst_block"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:mixed_crystal_cluster"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "QolPrimordialPearl",
            "ULTIMATE_QOL",
            TcStack.of("thaumcraft:primordial_pearl"),
            9,
            new AspectList()
                .add(Aspect.AURA, 64)
                .add(Aspect.MAGIC, 64)
                .add(Aspect.ORDER, 48)
                .add(Aspect.ENTROPY, 48)
                .add(Aspect.AIR, 32)
                .add(Aspect.FIRE, 32)
                .add(Aspect.WATER, 32)
                .add(Aspect.EARTH, 32),
            TcIngredient.item("minecraft:nether_star"),
            List.of(
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));

        // === Thaumic Dyes / Ancient Runic Armor Sets ===
        // 1. Runic Guardian Armor (+24 Runic Shield, 2x recharge)
        TcRecipes.register(new InfusionRecipe(
            "TdRunicGuardianHelmet",
            "TD_RUNIC_GUARDIAN",
            TcStack.of("thaumcraft:runic_guardian_helmet"),
            7,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.MAGIC, 48).add(Aspect.ORDER, 48).add(Aspect.AURA, 32),
            TcIngredient.item("thaumcraft:fortress_helmet"),
            List.of(
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:diamond")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdRunicGuardianChestplate",
            "TD_RUNIC_GUARDIAN",
            TcStack.of("thaumcraft:runic_guardian_chestplate"),
            7,
            new AspectList().add(Aspect.ARMOR, 72).add(Aspect.MAGIC, 56).add(Aspect.ORDER, 48).add(Aspect.AURA, 32),
            TcIngredient.item("thaumcraft:fortress_chestplate"),
            List.of(
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:diamond")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdRunicGuardianLeggings",
            "TD_RUNIC_GUARDIAN",
            TcStack.of("thaumcraft:runic_guardian_leggings"),
            7,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.MAGIC, 48).add(Aspect.ORDER, 48).add(Aspect.AURA, 32),
            TcIngredient.item("thaumcraft:fortress_leggings"),
            List.of(
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:diamond")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdRunicGuardianBoots",
            "TD_RUNIC_GUARDIAN",
            TcStack.of("thaumcraft:runic_guardian_boots"),
            7,
            new AspectList().add(Aspect.ARMOR, 56).add(Aspect.MAGIC, 48).add(Aspect.ORDER, 40).add(Aspect.TRAVEL, 24),
            TcIngredient.item("thaumcraft:thaumium_boots"),
            List.of(
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:diamond")
            )
        ));

        // 2. Crimson Paladin Armor (Lifesteal + Fire Resistance + Strength I)
        TcRecipes.register(new InfusionRecipe(
            "TdCrimsonPaladinHelmet",
            "TD_CRIMSON_PALADIN",
            TcStack.of("thaumcraft:crimson_paladin_helmet"),
            7,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.WEAPON, 48).add(Aspect.FIRE, 48).add(Aspect.LIFE, 32),
            TcIngredient.item("thaumcraft:crimson_cult_helm"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:blaze_powder"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:redstone_block"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdCrimsonPaladinChestplate",
            "TD_CRIMSON_PALADIN",
            TcStack.of("thaumcraft:crimson_paladin_chestplate"),
            8,
            new AspectList().add(Aspect.ARMOR, 72).add(Aspect.WEAPON, 56).add(Aspect.FIRE, 48).add(Aspect.LIFE, 40),
            TcIngredient.item("thaumcraft:crimson_cult_chestplate"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:blaze_rod"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:redstone_block"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdCrimsonPaladinLeggings",
            "TD_CRIMSON_PALADIN",
            TcStack.of("thaumcraft:crimson_paladin_leggings"),
            7,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.WEAPON, 48).add(Aspect.FIRE, 48).add(Aspect.LIFE, 32),
            TcIngredient.item("thaumcraft:crimson_cult_greaves"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:blaze_powder"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:redstone_block"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdCrimsonPaladinBoots",
            "TD_CRIMSON_PALADIN",
            TcStack.of("thaumcraft:crimson_paladin_boots"),
            7,
            new AspectList().add(Aspect.ARMOR, 56).add(Aspect.WEAPON, 40).add(Aspect.FIRE, 40).add(Aspect.TRAVEL, 24),
            TcIngredient.item("thaumcraft:crimson_cult_boots"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:blaze_powder"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("minecraft:redstone_block"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));

        // 3. Archmage Robes (-35% Vis Discount + Built-in Goggles + Wand Regen)
        TcRecipes.register(new InfusionRecipe(
            "TdArchmageHood",
            "TD_ARCHMAGE_ROBES",
            TcStack.of("thaumcraft:archmage_hood"),
            7,
            new AspectList().add(Aspect.MAGIC, 64).add(Aspect.AURA, 56).add(Aspect.SENSES, 40).add(Aspect.CLOTH, 32),
            TcIngredient.item("thaumcraft:goggles_of_revealing"),
            List.of(
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdArchmageRobe",
            "TD_ARCHMAGE_ROBES",
            TcStack.of("thaumcraft:archmage_robe"),
            7,
            new AspectList().add(Aspect.MAGIC, 72).add(Aspect.AURA, 64).add(Aspect.CLOTH, 48).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:robe_chestplate"),
            List.of(
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdArchmageLeggings",
            "TD_ARCHMAGE_ROBES",
            TcStack.of("thaumcraft:archmage_leggings"),
            7,
            new AspectList().add(Aspect.MAGIC, 64).add(Aspect.AURA, 56).add(Aspect.CLOTH, 40).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:robe_leggings"),
            List.of(
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));
        TcRecipes.register(new InfusionRecipe(
            "TdArchmageBoots",
            "TD_ARCHMAGE_ROBES",
            TcStack.of("thaumcraft:archmage_boots"),
            7,
            new AspectList().add(Aspect.MAGIC, 56).add(Aspect.AURA, 48).add(Aspect.CLOTH, 32).add(Aspect.TRAVEL, 32),
            TcIngredient.item("thaumcraft:robe_boots"),
            List.of(
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Base Comfort & Protection ===
        TcRecipes.register(new InfusionRecipe(
            "BaseSanctuaryObelisk",
            "SANCTUARY_BASE",
            TcStack.of("thaumcraft:sanctuary_obelisk"),
            6,
            new AspectList().add(Aspect.ARMOR, 64).add(Aspect.ORDER, 64).add(Aspect.MAGIC, 48).add(Aspect.HEAL, 32),
            TcIngredient.item("thaumcraft:warding_paving_stone"),
            List.of(
                TcIngredient.item("thaumcraft:ethereal_bloom"),
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:silverwood_log"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:ethereal_bloom"),
                TcIngredient.item("minecraft:emerald_block")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "BaseHungryNodeDispenser",
            "SANCTUARY_BASE",
            TcStack.of("thaumcraft:hungry_node_dispenser"),
            5,
            new AspectList().add(Aspect.HUNGER, 48).add(Aspect.MECHANISM, 48).add(Aspect.AURA, 32).add(Aspect.EXCHANGE, 32),
            TcIngredient.item("minecraft:dropper"),
            List.of(
                TcIngredient.item("thaumcraft:hungry_chest"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:hopper"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Endgame Golems (Silverwood, Void, Shadow, Ichor) ===
        TcRecipes.register(new InfusionRecipe(
            "UltimateGolemSilverwood",
            "ULTIMATE_GOLEMS",
            TcStack.of("thaumcraft:silverwood_golem"),
            4,
            new AspectList().add(Aspect.SOUL, 24).add(Aspect.HEAL, 32).add(Aspect.MOTION, 24).add(Aspect.TREE, 24),
            TcIngredient.item("thaumcraft:wood_golem"),
            List.of(
                TcIngredient.item("thaumcraft:silverwood_log"),
                TcIngredient.item("thaumcraft:ethereal_bloom"),
                TcIngredient.item("thaumcraft:silverwood_log"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateGolemVoid",
            "ULTIMATE_GOLEMS",
            TcStack.of("thaumcraft:void_golem"),
            6,
            new AspectList().add(Aspect.SOUL, 32).add(Aspect.VOID, 48).add(Aspect.MOTION, 32).add(Aspect.ELDRITCH, 24),
            TcIngredient.item("thaumcraft:thaumium_golem"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("minecraft:ender_pearl")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateGolemShadow",
            "ULTIMATE_GOLEMS",
            TcStack.of("thaumcraft:shadow_golem"),
            7,
            new AspectList().add(Aspect.SOUL, 40).add(Aspect.DARKNESS, 48).add(Aspect.WEAPON, 40).add(Aspect.METAL, 32),
            TcIngredient.item("thaumcraft:void_golem"),
            List.of(
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:shadow_metal_ingot"),
                TcIngredient.item("thaumcraft:fire_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateGolemIchor",
            "ULTIMATE_GOLEMS",
            TcStack.of("thaumcraft:ichor_golem"),
            9,
            new AspectList().add(Aspect.SOUL, 64).add(Aspect.AURA, 64).add(Aspect.MAGIC, 64).add(Aspect.MOTION, 48),
            TcIngredient.item("thaumcraft:shadow_golem"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("minecraft:nether_star")
            )
        ));

        // === Crystalline Essentia Vault & Alchemy Mastery ===
        TcRecipes.register(new InfusionRecipe(
            "UltimateEssentiaCrystallarium",
            "ESSENTIA_VAULT",
            TcStack.of("thaumcraft:essentia_crystallarium"),
            6,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.MAGIC, 64).add(Aspect.EXCHANGE, 48).add(Aspect.CRYSTAL, 48),
            TcIngredient.item("thaumcraft:essentia_reservoir"),
            List.of(
                TcIngredient.item("thaumcraft:essentia_mirror"),
                TcIngredient.item("thaumcraft:void_jar"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:essentia_mirror"),
                TcIngredient.item("thaumcraft:void_jar"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:amethyst_block")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateIchorBellows",
            "ESSENTIA_VAULT",
            TcStack.of("thaumcraft:ichor_bellows"),
            7,
            new AspectList().add(Aspect.FIRE, 64).add(Aspect.AIR, 64).add(Aspect.ORDER, 48).add(Aspect.MAGIC, 48),
            TcIngredient.item("thaumcraft:arcane_bellows"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:ichor"),
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateEssentiaLedger",
            "ESSENTIA_VAULT",
            TcStack.of("thaumcraft:essentia_ledger"),
            4,
            new AspectList().add(Aspect.MIND, 32).add(Aspect.EXCHANGE, 32).add(Aspect.MAGIC, 24).add(Aspect.CRYSTAL, 24),
            TcIngredient.item("minecraft:book"),
            List.of(
                TcIngredient.item("thaumcraft:glass_phial"),
                TcIngredient.item("thaumcraft:essentia_mirror"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Endgame Wand Foci (Stage 2) ===
        TcRecipes.register(new InfusionRecipe(
            "UltimateFocusNodeSeeker",
            "ULTIMATE_FOCI",
            TcStack.of("thaumcraft:focus_node_seeker"),
            4,
            new AspectList().add(Aspect.SENSES, 48).add(Aspect.AURA, 40).add(Aspect.ORDER, 32).add(Aspect.LIGHT, 24),
            TcIngredient.item("thaumcraft:thaumometer"),
            List.of(
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("minecraft:compass"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateFocusChronoDome",
            "ULTIMATE_FOCI",
            TcStack.of("thaumcraft:focus_chrono_dome"),
            6,
            new AspectList().add(Aspect.ORDER, 56).add(Aspect.MOTION, 48).add(Aspect.MAGIC, 48).add(Aspect.AURA, 32),
            TcIngredient.item("minecraft:clock"),
            List.of(
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:diamond"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateFocusRiftBlink",
            "ULTIMATE_FOCI",
            TcStack.of("thaumcraft:focus_rift_blink"),
            6,
            new AspectList().add(Aspect.TRAVEL, 64).add(Aspect.ELDRITCH, 48).add(Aspect.VOID, 40).add(Aspect.AIR, 32),
            TcIngredient.item("thaumcraft:focus_portable_hole"),
            List.of(
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:chorus_fruit"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateFocusArchitect",
            "ULTIMATE_FOCI",
            TcStack.of("thaumcraft:focus_architect"),
            5,
            new AspectList().add(Aspect.EXCHANGE, 64).add(Aspect.CRAFT, 48).add(Aspect.EARTH, 40).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:focus_equal_trade"),
            List.of(
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Astral Travel & Portals (Stage 3) ===
        TcRecipes.register(new InfusionRecipe(
            "UltimateAstralWaystone",
            "ASTRAL_TRAVEL",
            TcStack.of("thaumcraft:astral_waystone", 2),
            5,
            new AspectList().add(Aspect.TRAVEL, 64).add(Aspect.ELDRITCH, 48).add(Aspect.MAGIC, 40).add(Aspect.ORDER, 32),
            TcIngredient.item("thaumcraft:arcane_stone"),
            List.of(
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_block"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimatePortalGrimoire",
            "ASTRAL_TRAVEL",
            TcStack.of("thaumcraft:portal_grimoire"),
            6,
            new AspectList().add(Aspect.TRAVEL, 64).add(Aspect.MIND, 48).add(Aspect.ELDRITCH, 40).add(Aspect.AURA, 32),
            TcIngredient.item("minecraft:book"),
            List.of(
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:amethyst_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("minecraft:ender_eye")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateArcaneLiftPad",
            "ASTRAL_TRAVEL",
            TcStack.of("thaumcraft:arcane_lift_pad", 4),
            3,
            new AspectList().add(Aspect.FLIGHT, 32).add(Aspect.MOTION, 32).add(Aspect.AIR, 24).add(Aspect.ORDER, 24),
            TcIngredient.item("thaumcraft:arcane_stone"),
            List.of(
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Pocket Plane Sanctuary (Stage 4) ===
        TcRecipes.register(new InfusionRecipe(
            "UltimatePocketPlaneKey",
            "POCKET_PLANE",
            TcStack.of("thaumcraft:pocket_plane_key"),
            7,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.TRAVEL, 64).add(Aspect.ORDER, 48).add(Aspect.MAGIC, 48),
            TcIngredient.item("thaumcraft:gold_arcane_key"),
            List.of(
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("thaumcraft:silverwood_log"),
                TcIngredient.item("minecraft:amethyst_block"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimatePocketPlaneAnchor",
            "POCKET_PLANE",
            TcStack.of("thaumcraft:pocket_plane_anchor"),
            6,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.ORDER, 64).add(Aspect.TRAVEL, 48).add(Aspect.AURA, 32),
            TcIngredient.item("thaumcraft:astral_waystone"),
            List.of(
                TcIngredient.item("thaumcraft:silverwood_log"),
                TcIngredient.item("minecraft:amethyst_block"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_block"),
                TcIngredient.item("thaumcraft:silverwood_log"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        // === Mage Comfort 2.0 (Stage 5) ===
        TcRecipes.register(new InfusionRecipe(
            "UltimateInsightQuill",
            "MAGE_COMFORT_II",
            TcStack.of("thaumcraft:insight_quill"),
            4,
            new AspectList().add(Aspect.MIND, 48).add(Aspect.MAGIC, 32).add(Aspect.ORDER, 24).add(Aspect.AIR, 24),
            TcIngredient.item("thaumcraft:scribing_tools"),
            List.of(
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("minecraft:gold_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:experience_bottle"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateArcaneDisenchanter",
            "MAGE_COMFORT_II",
            TcStack.of("thaumcraft:arcane_disenchanter"),
            5,
            new AspectList().add(Aspect.MAGIC, 64).add(Aspect.EXCHANGE, 48).add(Aspect.MIND, 32).add(Aspect.ORDER, 32),
            TcIngredient.item("minecraft:enchanting_table"),
            List.of(
                TcIngredient.item("minecraft:grindstone"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:book"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "UltimateCrystalGrowthTotem",
            "MAGE_COMFORT_II",
            TcStack.of("thaumcraft:crystal_growth_totem"),
            5,
            new AspectList().add(Aspect.PLANT, 64).add(Aspect.LIFE, 48).add(Aspect.CRYSTAL, 48).add(Aspect.EARTH, 32),
            TcIngredient.item("thaumcraft:silverwood_sapling"),
            List.of(
                TcIngredient.item("thaumcraft:shimmerleaf"),
                TcIngredient.item("thaumcraft:cinderpearl"),
                TcIngredient.item("thaumcraft:ethereal_bloom"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:greatwood_sapling"),
                TcIngredient.item("minecraft:emerald_block")
            )
        ));

        // === Echoes of Thaumcraft 6 (v2.19.0) ===
        TcRecipes.register(new InfusionRecipe(
            "Tc6CloudstepperRing",
            "TC6_ARTIFACTS",
            TcStack.of("thaumcraft:cloudstepper_ring"),
            4,
            new AspectList().add(Aspect.FLIGHT, 48).add(Aspect.AIR, 48).add(Aspect.MOTION, 32).add(Aspect.TRAVEL, 24),
            TcIngredient.item("thaumcraft:mundane_ring"),
            List.of(
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:wind_charge"),
                TcIngredient.item("thaumcraft:quicksilver"),
                TcIngredient.item("minecraft:feather"),
                TcIngredient.item("thaumcraft:air_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6VerdantCharm",
            "TC6_ARTIFACTS",
            TcStack.of("thaumcraft:verdant_charm"),
            4,
            new AspectList().add(Aspect.HEAL, 48).add(Aspect.LIFE, 48).add(Aspect.PLANT, 32).add(Aspect.ORDER, 24),
            TcIngredient.item("thaumcraft:mundane_amulet"),
            List.of(
                TcIngredient.item("minecraft:golden_apple"),
                TcIngredient.item("thaumcraft:shimmerleaf"),
                TcIngredient.item("thaumcraft:earth_shard"),
                TcIngredient.item("minecraft:glistering_melon_slice"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6GrappleGun",
            "TC6_ARTIFACTS",
            TcStack.of("thaumcraft:grapple_gun"),
            4,
            new AspectList().add(Aspect.MOTION, 40).add(Aspect.TRAVEL, 40).add(Aspect.MECHANISM, 32).add(Aspect.AIR, 24),
            TcIngredient.item("minecraft:crossbow"),
            List.of(
                TcIngredient.item("minecraft:chain"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:chain")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6TransfuserEmpty",
            "TC6_ESSENTIA_DEVICES",
            TcStack.of("thaumcraft:essentia_transfuser_empty"),
            3,
            new AspectList().add(Aspect.EXCHANGE, 32).add(Aspect.VOID, 24).add(Aspect.MOTION, 24).add(Aspect.AURA, 16),
            TcIngredient.item("thaumcraft:brass_ingot"),
            List.of(
                TcIngredient.item("thaumcraft:essentia_tube"),
                TcIngredient.item("thaumcraft:air_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6TransfuserFill",
            "TC6_ESSENTIA_DEVICES",
            TcStack.of("thaumcraft:essentia_transfuser_fill"),
            3,
            new AspectList().add(Aspect.EXCHANGE, 32).add(Aspect.ORDER, 24).add(Aspect.MOTION, 24).add(Aspect.AURA, 16),
            TcIngredient.item("thaumcraft:brass_ingot"),
            List.of(
                TcIngredient.item("thaumcraft:essentia_tube"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6WorkbenchCharger",
            "TC6_ESSENTIA_DEVICES",
            TcStack.of("thaumcraft:workbench_charger"),
            4,
            new AspectList().add(Aspect.AURA, 40).add(Aspect.MAGIC, 32).add(Aspect.ORDER, 32).add(Aspect.ENERGY, 24),
            TcIngredient.item("thaumcraft:vis_relay"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:brass_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6PatternCrafter",
            "TC6_ESSENTIA_DEVICES",
            TcStack.of("thaumcraft:arcane_pattern_crafter"),
            3,
            new AspectList().add(Aspect.CRAFT, 40).add(Aspect.MECHANISM, 32).add(Aspect.ORDER, 24),
            TcIngredient.item("minecraft:crafting_table"),
            List.of(
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("minecraft:piston"),
                TcIngredient.item("thaumcraft:order_shard"),
                TcIngredient.item("thaumcraft:greatwood_planks"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("minecraft:hopper")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6FluxRift",
            "TC6_FLUX_RIFTS",
            TcStack.of("thaumcraft:flux_rift"),
            7,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.ELDRITCH, 64).add(Aspect.TAINT, 48).add(Aspect.ENTROPY, 48),
            TcIngredient.item("thaumcraft:void_seed"),
            List.of(
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:tainted_goo"),
                TcIngredient.item("minecraft:ender_eye"),
                TcIngredient.item("thaumcraft:entropy_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6VoidSiphon",
            "TC6_FLUX_RIFTS",
            TcStack.of("thaumcraft:void_siphon"),
            6,
            new AspectList().add(Aspect.VOID, 64).add(Aspect.MECHANISM, 48).add(Aspect.ELDRITCH, 40).add(Aspect.ENERGY, 32),
            TcIngredient.item("thaumcraft:void_metal_ingot"),
            List.of(
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("thaumcraft:thaumium_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6CausalityCollapser",
            "TC6_FLUX_RIFTS",
            TcStack.of("thaumcraft:causality_collapser"),
            5,
            new AspectList().add(Aspect.ENTROPY, 48).add(Aspect.ELDRITCH, 48).add(Aspect.VOID, 40).add(Aspect.ENERGY, 32),
            TcIngredient.item("thaumcraft:alumentum"),
            List.of(
                TcIngredient.item("thaumcraft:void_seed"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("minecraft:ender_pearl"),
                TcIngredient.item("thaumcraft:salis_mundus")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6CrossbowTurret",
            "TC6_TURRETS_GAUNTLET",
            TcStack.of("thaumcraft:arcane_crossbow_turret"),
            4,
            new AspectList().add(Aspect.WEAPON, 40).add(Aspect.MECHANISM, 40).add(Aspect.MOTION, 24).add(Aspect.MIND, 24),
            TcIngredient.item("minecraft:crossbow"),
            List.of(
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("thaumcraft:greatwood_planks"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("minecraft:dispenser"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("thaumcraft:order_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6AdvancedCrossbowTurret",
            "TC6_TURRETS_GAUNTLET",
            TcStack.of("thaumcraft:advanced_crossbow_turret"),
            6,
            new AspectList().add(Aspect.WEAPON, 64).add(Aspect.MIND, 48).add(Aspect.MECHANISM, 48).add(Aspect.MAGIC, 40),
            TcIngredient.item("thaumcraft:arcane_crossbow_turret"),
            List.of(
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:crystal_brain"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:thaumium_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:void_metal_ingot")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "Tc6CastersGauntlet",
            "TC6_TURRETS_GAUNTLET",
            TcStack.of("thaumcraft:casters_gauntlet"),
            7,
            new AspectList().add(Aspect.MAGIC, 64).add(Aspect.AURA, 64).add(Aspect.WEAPON, 48).add(Aspect.EXCHANGE, 48).add(Aspect.ENERGY, 40),
            TcIngredient.item("thaumcraft:thaumium_ingot"),
            List.of(
                TcIngredient.item("thaumcraft:ichor_ingot"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:enchanted_fabric"),
                TcIngredient.item("thaumcraft:void_metal_ingot"),
                TcIngredient.item("thaumcraft:salis_mundus"),
                TcIngredient.item("thaumcraft:brass_ingot"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));

        // === Twilight Forest x Thaumcraft Cross-Mod Relics (v2.20.0, safe fallback if TF absent) ===
        boolean hasTf = net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("twilightforest", "fiery_blood")
        );
        TcRecipes.register(new InfusionRecipe(
            "TfFocusHydraFlame",
            "TWILIGHT_ARCANA",
            TcStack.of("thaumcraft:focus_hydra_flame"),
            5,
            new AspectList().add(Aspect.FIRE, 64).add(Aspect.BEAST, 32).add(Aspect.MAGIC, 40).add(Aspect.ENTROPY, 32),
            TcIngredient.item("thaumcraft:focus_fire"),
            List.of(
                TcIngredient.item(hasTf ? "twilightforest:fiery_blood" : "minecraft:blaze_rod"),
                TcIngredient.item(hasTf ? "twilightforest:fiery_ingot" : "thaumcraft:alumentum"),
                TcIngredient.item("thaumcraft:fire_shard"),
                TcIngredient.item(hasTf ? "twilightforest:fiery_tears" : "minecraft:ghast_tear"),
                TcIngredient.item("thaumcraft:nitor"),
                TcIngredient.item("thaumcraft:fire_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TfFocusSnowQueen",
            "TWILIGHT_ARCANA",
            TcStack.of("thaumcraft:focus_snow_queen"),
            5,
            new AspectList().add(Aspect.COLD, 64).add(Aspect.WATER, 48).add(Aspect.AIR, 32).add(Aspect.MAGIC, 40),
            TcIngredient.item("thaumcraft:focus_frost"),
            List.of(
                TcIngredient.item(hasTf ? "twilightforest:alpha_yeti_fur" : "minecraft:blue_ice"),
                TcIngredient.item(hasTf ? "twilightforest:ice_bomb" : "minecraft:packed_ice"),
                TcIngredient.item("thaumcraft:water_shard"),
                TcIngredient.item(hasTf ? "twilightforest:arctic_fur" : "minecraft:snow_block"),
                TcIngredient.item("thaumcraft:balanced_shard"),
                TcIngredient.item("thaumcraft:air_shard")
            )
        ));

        TcRecipes.register(new InfusionRecipe(
            "TfTwilightScepter",
            "TWILIGHT_ARCANA",
            TcStack.of("thaumcraft:twilight_scepter"),
            6,
            new AspectList().add(Aspect.AURA, 64).add(Aspect.MAGIC, 64).add(Aspect.PLANT, 48).add(Aspect.FIRE, 40),
            TcIngredient.item("thaumcraft:silverwood_rod"),
            List.of(
                TcIngredient.item(hasTf ? "twilightforest:carminite" : "minecraft:redstone_block"),
                TcIngredient.item(hasTf ? "twilightforest:ironwood_ingot" : "thaumcraft:thaumium_ingot"),
                TcIngredient.item(hasTf ? "twilightforest:knightmetal_ingot" : "thaumcraft:void_metal_ingot"),
                TcIngredient.item(hasTf ? "twilightforest:naga_scale" : "minecraft:emerald"),
                TcIngredient.item(hasTf ? "twilightforest:fiery_blood" : "minecraft:blaze_powder"),
                TcIngredient.item("thaumcraft:balanced_shard")
            )
        ));
    }
}
