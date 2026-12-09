package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.item.NodeJarData;
import thaumcraft.item.NodeJarItem;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.node.Node;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeGenerator;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModSounds;
import thaumcraft.wand.WandItem;

public class NodeBreederBlockEntity extends TcBlockEntity {
    private static final int VIS_COST = 30;
    private ItemStack firstJar = ItemStack.EMPTY;
    private ItemStack secondJar = ItemStack.EMPTY;

    public NodeBreederBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_BREEDER.get(), pos, state);
    }

    public boolean insertJar(ItemStack stack, Player player) {
        if (!stack.is(ModBlocks.NODE_JAR_ITEM.get()) || NodeJarItem.getAspects(stack) == null) {
            return false;
        }
        if (firstJar.isEmpty()) {
            firstJar = stack.split(1);
            sync();
            player.displayClientMessage(Component.translatable("tc.node_breeder.slot1").withStyle(ChatFormatting.AQUA), true);
            return true;
        }
        if (secondJar.isEmpty()) {
            secondJar = stack.split(1);
            sync();
            player.displayClientMessage(Component.translatable("tc.node_breeder.slot2").withStyle(ChatFormatting.AQUA), true);
            return true;
        }
        return false;
    }

    public ItemStack popJar() {
        if (!secondJar.isEmpty()) {
            ItemStack out = secondJar;
            secondJar = ItemStack.EMPTY;
            sync();
            return out;
        }
        if (!firstJar.isEmpty()) {
            ItemStack out = firstJar;
            firstJar = ItemStack.EMPTY;
            sync();
            return out;
        }
        return ItemStack.EMPTY;
    }

    public boolean tryBreed(ServerLevel level, Player player, ItemStack wand) {
        BlockPos targetPos = worldPosition.above();
        if (!level.isEmptyBlock(targetPos)) {
            player.displayClientMessage(Component.translatable("tc.node_breeder.blocked").withStyle(ChatFormatting.RED), true);
            return false;
        }

        // Mode 1: Two jarred nodes stored inside the altar
        if (!firstJar.isEmpty() && !secondJar.isEmpty()) {
            if (!payVis(player, wand)) {
                return false;
            }
            NodeJarData d1 = NodeJarItem.getData(firstJar);
            NodeJarData d2 = NodeJarItem.getData(secondJar);
            AspectList a1 = NodeJarItem.getAspects(firstJar);
            AspectList a2 = NodeJarItem.getAspects(secondJar);
            if (a1 == null || a2 == null) {
                return false;
            }
            NodeBreeding.Outcome outcome = NodeBreeding.breed(
                d1.type(), d1.modifier(), a1,
                d2.type(), d2.modifier(), a2,
                new Random(level.getRandom().nextLong())
            );
            firstJar = ItemStack.EMPTY;
            secondJar = ItemStack.EMPTY;
            sync();
            spawnHybrid(level, player, targetPos, outcome, worldPosition.west(), worldPosition.east());
            return true;
        }

        // Mode 2: Two live Aura Nodes within 4 blocks of the altar
        if (firstJar.isEmpty() && secondJar.isEmpty()) {
            List<BlockPos> found = findNearbyLiveNodes(level);
            if (found.size() < 2) {
                player.displayClientMessage(Component.translatable("tc.node_breeder.need_two").withStyle(ChatFormatting.YELLOW), true);
                return false;
            }
            if (!payVis(player, wand)) {
                return false;
            }
            BlockPos p1 = found.get(0);
            BlockPos p2 = found.get(1);
            NodeBlockEntity n1 = (NodeBlockEntity) level.getBlockEntity(p1);
            NodeBlockEntity n2 = (NodeBlockEntity) level.getBlockEntity(p2);
            if (n1 == null || n2 == null) {
                return false;
            }
            NodeBreeding.Outcome outcome = NodeBreeding.breed(
                n1.getNodeType(), n1.getNodeModifier(), n1.getAspectsBase(),
                n2.getNodeType(), n2.getNodeModifier(), n2.getAspectsBase(),
                new Random(level.getRandom().nextLong())
            );
            level.removeBlock(p1, false);
            level.removeBlock(p2, false);
            spawnHybrid(level, player, targetPos, outcome, p1, p2);
            return true;
        }

        player.displayClientMessage(Component.translatable("tc.node_breeder.need_two").withStyle(ChatFormatting.YELLOW), true);
        return false;
    }

    private boolean payVis(Player player, ItemStack wand) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        AspectList cost = new AspectList();
        for (Aspect primal : Aspect.getPrimalAspects()) {
            cost.add(primal, VIS_COST);
        }
        if (wand.getItem() instanceof WandItem wandItem && wandItem.consumeAllVis(wand, player, cost, true, true)) {
            return true;
        }
        player.displayClientMessage(Component.translatable("tc.node_breeder.novis").withStyle(ChatFormatting.RED), true);
        return false;
    }

    private void spawnHybrid(ServerLevel level, Player player, BlockPos targetPos, NodeBreeding.Outcome outcome, BlockPos src1, BlockPos src2) {
        NodeGenerator.createNodeAt(level, targetPos, outcome.primary(), outcome.modifier(), outcome.aspects());
        if (level.getBlockEntity(targetPos) instanceof Node node) {
            node.setSecondaryNodeType(outcome.secondary());
            if (node instanceof NodeBlockEntity be) {
                be.sync();
            }
        }
        sendZap(level, src1, targetPos);
        sendZap(level, src2, targetPos);
        level.playSound(null, targetPos, ModSounds.CRAFT_START.get(), SoundSource.BLOCKS, 1.0F, 1.1F);
        level.playSound(null, targetPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 1.25F);

        Component label = Component.translatable(outcome.primary().getTranslationKey());
        if (outcome.secondary() != null) {
            label = Component.empty().append(label).append(" + ").append(Component.translatable(outcome.secondary().getTranslationKey()));
        }
        if (outcome.synthesized() != null) {
            player.displayClientMessage(
                Component.translatable("tc.node_breeder.success_synth", label, outcome.synthesized().getName()).withStyle(ChatFormatting.GOLD),
                true
            );
        } else {
            player.displayClientMessage(
                Component.translatable("tc.node_breeder.success", label).withStyle(ChatFormatting.GOLD),
                true
            );
        }
    }

    private List<BlockPos> findNearbyLiveNodes(ServerLevel level) {
        List<BlockPos> result = new ArrayList<>();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos pos = worldPosition.offset(dx, dy, dz);
                    if (pos.equals(worldPosition.above())) {
                        continue;
                    }
                    if (level.hasChunkAt(pos)
                        && level.getBlockState(pos).is(ModBlocks.AURA_NODE.get())
                        && level.getBlockEntity(pos) instanceof NodeBlockEntity) {
                        result.add(pos);
                        if (result.size() == 2) {
                            return result;
                        }
                    }
                }
            }
        }
        return result;
    }

    private void sendZap(ServerLevel level, BlockPos from, BlockPos to) {
        NodeZapPayload zap = new NodeZapPayload(
            from.getX() + 0.5F, from.getY() + 0.5F, from.getZ() + 0.5F,
            to.getX() + 0.5F, to.getY() + 0.5F, to.getZ() + 0.5F
        );
        ModNetwork.sendToNear(level, null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 32.0, zap);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            if (!firstJar.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), firstJar);
                firstJar = ItemStack.EMPTY;
            }
            if (!secondJar.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), secondJar);
                secondJar = ItemStack.EMPTY;
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        firstJar = input.read("first_jar", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        secondJar = input.read("second_jar", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("first_jar", ItemStack.OPTIONAL_CODEC, firstJar);
        output.store("second_jar", ItemStack.OPTIONAL_CODEC, secondJar);
    }
}
