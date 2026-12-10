package thaumcraft.ultimate;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeModifier;
import thaumcraft.registry.EldritchContent;

/**
 * Primordial Pearl node-enhancement hook:
 * Shift+RMB on any Aura Node with a Primordial Pearl upgrades its modifier by one tier
 * (FADING -> PALE -> NORMAL -> BRIGHT) and permanently grants +12 base Vis to a random primal aspect.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class PrimordialPearlEvents {
    private static final Aspect[] PRIMALS = {
        Aspect.AIR, Aspect.EARTH, Aspect.FIRE, Aspect.WATER, Aspect.ORDER, Aspect.ENTROPY
    };

    private PrimordialPearlEvents() {
    }

    @SubscribeEvent
    static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!stack.is(EldritchContent.PRIMORDIAL_PEARL.get())) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockEntity(pos) instanceof NodeBlockEntity node)) {
            return;
        }

        if (level instanceof ServerLevel serverLevel) {
            NodeModifier current = node.getNodeModifier();
            NodeModifier next;
            if (current == NodeModifier.FADING) {
                next = NodeModifier.PALE;
            } else if (current == NodeModifier.PALE) {
                next = null;
            } else {
                next = NodeModifier.BRIGHT;
            }
            node.setNodeModifier(next);

            Aspect primal = PRIMALS[serverLevel.getRandom().nextInt(PRIMALS.length)];
            int newBase = node.getNodeVisBase(primal) + 12;
            node.setNodeVisBase(primal, newBase);
            node.addToContainer(primal, 12);
            node.nodeChange();

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                32,
                0.5,
                0.5,
                0.5,
                0.08
            );
            serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 1.3F);

            Component modName = next == null
                ? Component.translatable("nodetype.NORMAL.name")
                : Component.translatable("nodemod." + next.name() + ".name");
            player.displayClientMessage(
                Component.translatable("tc.primordial_pearl.upgraded", modName, 12, primal.getName()).withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
    }
}
