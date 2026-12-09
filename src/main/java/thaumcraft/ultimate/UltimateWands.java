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
