package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectKeys;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;
import thaumcraft.registry.ModSounds;

public class NodeFeederBlockEntity extends TcBlockEntity {
    private static final int STANDARD_CAP = 250;
    private static final int ICHOR_CAP = 300;

    public NodeFeederBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_FEEDER.get(), pos, state);
    }

    public boolean tryFeed(ServerLevel level, Player player, ItemStack stack) {
        NodeBlockEntity node = findTargetNode(level);
        if (node == null) {
            player.displayClientMessage(Component.translatable("tc.node_feeder.no_node").withStyle(ChatFormatting.RED), true);
            return false;
        }

        // 1. Ichor: boosts ALL existing aspects of the node by +10 (up to 300)
        if (stack.is(ModItems.ICHOR.get())) {
            int totalAdded = 0;
            for (Aspect aspect : node.getAspectsBase().getAspects()) {
                int cur = node.getAspectsBase().getAmount(aspect);
                int gain = Math.max(0, Math.min(ICHOR_CAP - cur, 10));
                if (gain > 0) {
                    node.getAspectsBase().add(aspect, gain);
                    node.getAspects().add(aspect, gain);
                    totalAdded += gain;
                }
            }
            if (totalAdded <= 0) {
                player.displayClientMessage(Component.translatable("tc.node_feeder.capped").withStyle(ChatFormatting.YELLOW), true);
                return false;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            finishFeed(level, node);
            player.displayClientMessage(Component.translatable("tc.node_feeder.ichor_fed", totalAdded).withStyle(ChatFormatting.GOLD), true);
            return true;
        }

        // 2. Balanced Shard: +2 to all 6 primal aspects
        if (stack.is(ModItems.BALANCED_SHARD.get())) {
            int totalAdded = 0;
            for (Aspect primal : Aspect.getPrimalAspects()) {
                int cur = node.getAspectsBase().getAmount(primal);
                int gain = Math.max(0, Math.min(STANDARD_CAP - cur, 2));
                if (gain > 0) {
                    node.getAspectsBase().add(primal, gain);
                    node.getAspects().add(primal, gain);
                    totalAdded += gain;
                }
            }
            if (totalAdded <= 0) {
                player.displayClientMessage(Component.translatable("tc.node_feeder.capped").withStyle(ChatFormatting.YELLOW), true);
                return false;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            finishFeed(level, node);
            player.displayClientMessage(Component.translatable("tc.node_feeder.balanced_fed", totalAdded).withStyle(ChatFormatting.AQUA), true);
            return true;
        }

        // 3. Primal Shard: +4 to that specific primal aspect
        Aspect shardAspect = shardAspectFor(stack);
        if (shardAspect != null) {
            return feedSingleAspect(level, player, stack, node, shardAspect, 4, false);
        }

        // 4. Filled Essentia Phial: +6 to the phial's aspect and returns empty glass phial
        if (stack.is(ModItems.ESSENTIA_PHIAL.get())) {
            AspectList phialAspects = AspectKeys.ASPECTS.get(stack);
            if (phialAspects == null || phialAspects.size() == 0) {
                return false;
            }
            Aspect aspect = phialAspects.getAspects().get(0);
            return feedSingleAspect(level, player, stack, node, aspect, 6, true);
        }

        // 5. Crystallized Essence: +3 to the crystal's aspect
        if (stack.is(ModItems.CRYSTALLIZED_ESSENCE.get())) {
            AspectList crystalAspects = AspectKeys.ASPECTS.get(stack);
            if (crystalAspects == null || crystalAspects.size() == 0) {
                return false;
            }
            Aspect aspect = crystalAspects.getAspects().get(0);
            return feedSingleAspect(level, player, stack, node, aspect, 3, false);
        }

        player.displayClientMessage(Component.translatable("tc.node_feeder.hint").withStyle(ChatFormatting.YELLOW), true);
        return false;
    }

    private boolean feedSingleAspect(
        ServerLevel level,
        Player player,
        ItemStack stack,
        NodeBlockEntity node,
        Aspect aspect,
        int amount,
        boolean returnEmptyPhial
    ) {
        int cur = node.getAspectsBase().getAmount(aspect);
        int gain = Math.max(0, Math.min(STANDARD_CAP - cur, amount));
        if (gain <= 0) {
            player.displayClientMessage(Component.translatable("tc.node_feeder.capped").withStyle(ChatFormatting.YELLOW), true);
            return false;
        }
        node.getAspectsBase().add(aspect, gain);
        node.getAspects().add(aspect, gain);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            if (returnEmptyPhial) {
                ItemStack empty = new ItemStack(ModItems.GLASS_PHIAL.get());
                if (!player.getInventory().add(empty)) {
                    player.drop(empty, false);
                }
            }
        }
        finishFeed(level, node);
        player.displayClientMessage(
            Component.translatable("tc.node_feeder.fed", aspect.getName(), gain, node.getAspectsBase().getAmount(aspect)).withStyle(ChatFormatting.AQUA),
            true
        );
        return true;
    }

    private void finishFeed(ServerLevel level, NodeBlockEntity node) {
        node.setChanged();
        node.sync();
        BlockPos targetPos = node.getBlockPos();
        NodeZapPayload zap = new NodeZapPayload(
            worldPosition.getX() + 0.5F, worldPosition.getY() + 0.9F, worldPosition.getZ() + 0.5F,
            targetPos.getX() + 0.5F, targetPos.getY() + 0.5F, targetPos.getZ() + 0.5F
        );
        ModNetwork.sendToNear(level, null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 32.0, zap);
        level.playSound(null, targetPos, ModSounds.CRYSTAL.get(), SoundSource.BLOCKS, 0.9F, 1.15F);
        level.playSound(null, targetPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.3F);
    }

    private static @Nullable Aspect shardAspectFor(ItemStack stack) {
        if (stack.is(ModItems.AIR_SHARD.get())) return Aspect.AIR;
        if (stack.is(ModItems.FIRE_SHARD.get())) return Aspect.FIRE;
        if (stack.is(ModItems.WATER_SHARD.get())) return Aspect.WATER;
        if (stack.is(ModItems.EARTH_SHARD.get())) return Aspect.EARTH;
        if (stack.is(ModItems.ORDER_SHARD.get())) return Aspect.ORDER;
        if (stack.is(ModItems.ENTROPY_SHARD.get())) return Aspect.ENTROPY;
        return null;
    }

    private @Nullable NodeBlockEntity findTargetNode(ServerLevel level) {
        BlockPos above = worldPosition.above();
        if (level.getBlockState(above).is(ModBlocks.AURA_NODE.get()) && level.getBlockEntity(above) instanceof NodeBlockEntity direct) {
            return direct;
        }
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos pos = worldPosition.offset(dx, dy, dz);
                    if (level.hasChunkAt(pos)
                        && level.getBlockState(pos).is(ModBlocks.AURA_NODE.get())
                        && level.getBlockEntity(pos) instanceof NodeBlockEntity found) {
                        return found;
                    }
                }
            }
        }
        return null;
    }
}
