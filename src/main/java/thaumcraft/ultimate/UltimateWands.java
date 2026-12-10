package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.wand.RodUpdate;
import thaumcraft.wand.WandCap;
import thaumcraft.wand.WandRegistry;
import thaumcraft.wand.WandRod;
import thaumcraft.wand.Wands;

public final class UltimateWands {
    public static WandCap CAP_ASTRAL;
    public static WandRod ROD_ASTRAL;
    public static WandRod STAFF_ASTRAL;

    public static WandCap CAP_ICHOR;
    public static WandRod ROD_ICHOR;
    public static WandRod STAFF_ICHOR;

    public static WandCap CAP_CREATION;
    public static WandRod ROD_CREATION;
    public static WandRod STAFF_CREATION;

    private static boolean initialized;

    private UltimateWands() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        CAP_ASTRAL = WandRegistry.registerCap(
            "ultimate_astral",
            0.75F,
            List.of(),
            0.0F,
            Thaumcraft.id("ultimate_astral_wand_cap"),
            12,
            null,
            Thaumcraft.id("textures/model/wand_cap_ultimate_astral.png")
        );

        ROD_ASTRAL = WandRegistry.registerRod(
            "ultimate_astral",
            200,
            Thaumcraft.id("ultimate_astral_rod"),
            16,
            astralUpdate(),
            false,
            false,
            true,
            Thaumcraft.id("textures/model/wand_rod_ultimate_astral.png")
        );

        STAFF_ASTRAL = WandRegistry.registerRod(
            "ultimate_astral",
            350,
            Thaumcraft.id("ultimate_astral_staff_core"),
            30,
            astralUpdate(),
            false,
            true,
            true,
            Thaumcraft.id("textures/model/wand_rod_ultimate_astral.png")
        );

        CAP_ICHOR = WandRegistry.registerCap(
            "ultimate_ichor",
            0.70F,
            List.of(),
            0.0F,
            Thaumcraft.id("ultimate_ichor_wand_cap"),
            16,
            null,
            Thaumcraft.id("textures/model/wand_cap_ultimate_ichor.png")
        );

        ROD_ICHOR = WandRegistry.registerRod(
            "ultimate_ichor",
            1000,
            Thaumcraft.id("ultimate_ichor_rod"),
            32,
            ichorUpdate(),
            true,
            false,
            true,
            Thaumcraft.id("textures/model/wand_rod_ultimate_ichor.png")
        );

        STAFF_ICHOR = WandRegistry.registerRod(
            "ultimate_ichor",
            1500,
            Thaumcraft.id("ultimate_ichor_staff_core"),
            48,
            ichorUpdate(),
            true,
            true,
            true,
            Thaumcraft.id("textures/model/wand_rod_ultimate_ichor.png")
        );

        CAP_CREATION = WandRegistry.registerCap(
            "ultimate_creation",
            0.60F,
            List.of(),
            0.0F,
            Thaumcraft.id("ultimate_creation_wand_cap"),
            24,
            null,
            Thaumcraft.id("textures/model/wand_cap_ultimate_creation.png")
        );

        ROD_CREATION = WandRegistry.registerRod(
            "ultimate_creation",
            1800,
            Thaumcraft.id("ultimate_creation_rod"),
            40,
            creationUpdate(),
            true,
            false,
            true,
            Thaumcraft.id("textures/model/wand_rod_ultimate_creation.png")
        );

        STAFF_CREATION = WandRegistry.registerRod(
            "ultimate_creation",
            3000,
            Thaumcraft.id("ultimate_creation_staff_core"),
            64,
            creationUpdate(),
            true,
            true,
            true,
            Thaumcraft.id("textures/model/wand_rod_ultimate_creation.png")
        );
    }

    private static RodUpdate astralUpdate() {
        return (stack, player) -> {
            Level level = player.level();
            if (!level.isDay() && level.canSeeSky(player.blockPosition().above())) {
                if (player.tickCount % 30 == 0) {
                    rechargeRandomPrimal(stack, player, Wands.getMaxVis(stack));
                }
            } else if (player.tickCount % 160 == 0 && Wands.getVis(stack, Aspect.ORDER) < Wands.getMaxVis(stack) / 5) {
                Wands.addVis(stack, Aspect.ORDER, 1, true);
            }
        };
    }

    private static RodUpdate ichorUpdate() {
        return (stack, player) -> {
            if (player.tickCount % 25 == 0) {
                rechargeRandomPrimal(stack, player, Wands.getMaxVis(stack) / 4);
            }
        };
    }

    private static RodUpdate creationUpdate() {
        return (stack, player) -> {
            if (player.tickCount % 10 == 0) {
                int max = Wands.getMaxVis(stack);
                for (Aspect aspect : Aspect.getPrimalAspects()) {
                    if (Wands.getVis(stack, aspect) < max) {
                        Wands.addVis(stack, aspect, 100, true);
                    }
                }
            }
        };
    }

    private static void rechargeRandomPrimal(ItemStack stack, Player player, int cap) {
        List<Aspect> low = new ArrayList<>();
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            if (Wands.getVis(stack, aspect) < cap) {
                low.add(aspect);
            }
        }
        if (!low.isEmpty()) {
            Wands.addVis(stack, low.get(player.getRandom().nextInt(low.size())), 1, true);
        }
    }
}
