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

        // Inert Astral Wand Cap (Arcane)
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

        // Charged Astral Wand Cap (Infusion)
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

        // Astral Wand Rod (Infusion)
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

        // Astral Staff Core (Arcane)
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
    }
}
