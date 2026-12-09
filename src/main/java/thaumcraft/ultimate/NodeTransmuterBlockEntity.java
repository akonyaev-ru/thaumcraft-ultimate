package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeModifier;
import thaumcraft.node.NodeType;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;
import thaumcraft.registry.ModSounds;
import thaumcraft.wand.WandItem;

public class NodeTransmuterBlockEntity extends TcBlockEntity {
    private static final int VIS_COST = 25;
    private ItemStack catalyst = ItemStack.EMPTY;

    public NodeTransmuterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_TRANSMUTER.get(), pos, state);
    }

    public static @Nullable NodeType resolveNodeType(ItemStack stack) {
        if (stack.is(Items.LIGHTNING_ROD)) {
            return NodeType.STORM;
        }
        if (stack.is(Items.CLOCK)) {
            return NodeType.TEMPORAL;
        }
        if (stack.is(Items.ENDER_EYE)) {
            return NodeType.ELDRITCH;
        }
        if (stack.is(Items.BLAZE_POWDER)) {
            return NodeType.ALCHEMICAL;
        }
        if (stack.is(Items.MOSS_BLOCK) || stack.is(Items.BONE_BLOCK)) {
            return NodeType.VERDANT;
        }
        if (stack.is(Items.AMETHYST_SHARD)) {
            return NodeType.RESONANT;
        }
        return null;
    }

    public static boolean isModifierUpgradeCatalyst(ItemStack stack) {
        return stack.is(Items.NETHER_STAR) || stack.is(ModItems.ICHOR.get());
    }

    public static boolean isValidCatalyst(ItemStack stack) {
        return resolveNodeType(stack) != null || isModifierUpgradeCatalyst(stack);
    }

    public boolean insertCatalyst(ItemStack stack, Player player) {
        if (!catalyst.isEmpty() || !isValidCatalyst(stack)) {
            return false;
        }
        catalyst = stack.split(1);
        sync();
        NodeType target = resolveNodeType(catalyst);
        if (target != null) {
            player.displayClientMessage(
                Component.translatable("tc.node_transmuter.loaded_type", Component.translatable(target.getTranslationKey())).withStyle(ChatFormatting.AQUA),
                true
            );
        } else {
            player.displayClientMessage(
                Component.translatable("tc.node_transmuter.loaded_upgrade").withStyle(ChatFormatting.GOLD),
                true
            );
        }
        return true;
    }

    public ItemStack popCatalyst() {
        if (catalyst.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack out = catalyst;
        catalyst = ItemStack.EMPTY;
        sync();
        return out;
    }

    public boolean tryTransmute(ServerLevel level, Player player, ItemStack wand) {
        if (catalyst.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.node_transmuter.no_catalyst").withStyle(ChatFormatting.YELLOW), true);
            return false;
        }
        NodeBlockEntity node = findTargetNode(level);
        if (node == null) {
            player.displayClientMessage(Component.translatable("tc.node_transmuter.no_node").withStyle(ChatFormatting.RED), true);
            return false;
        }

        if (isModifierUpgradeCatalyst(catalyst)) {
            NodeModifier current = node.getNodeModifier();
            if (current == NodeModifier.BRIGHT) {
                player.displayClientMessage(Component.translatable("tc.node_transmuter.already_bright").withStyle(ChatFormatting.YELLOW), true);
                return false;
            }
            if (!payVis(player, wand)) {
                return false;
            }
            NodeModifier next;
            if (current == NodeModifier.FADING) {
                next = NodeModifier.PALE;
            } else if (current == NodeModifier.PALE) {
                next = null;
            } else {
                next = NodeModifier.BRIGHT;
            }
            node.setNodeModifier(next);
            node.setChanged();
            node.sync();
            catalyst = ItemStack.EMPTY;
            sync();
            sendEffect(level, node.getBlockPos());
            Component modLabel = next == null
                ? Component.translatable("nodetype.NORMAL")
                : Component.translatable(next.getTranslationKey());
            player.displayClientMessage(Component.translatable("tc.node_transmuter.upgraded", modLabel).withStyle(ChatFormatting.GOLD), true);
            return true;
        }

        NodeType targetType = resolveNodeType(catalyst);
        if (targetType == null) {
            return false;
        }
        if (node.hasNodeType(targetType)) {
            player.displayClientMessage(
                Component.translatable("tc.node_transmuter.already_type", Component.translatable(targetType.getTranslationKey())).withStyle(ChatFormatting.YELLOW),
                true
            );
            return false;
        }
        if (!payVis(player, wand)) {
            return false;
        }

        node.setNodeType(targetType);
        Aspect bonus = bonusAspectFor(targetType);
        if (bonus != null) {
            int curBase = node.getAspectsBase().getAmount(bonus);
            int gain = Math.max(0, Math.min(250 - curBase, 8));
            if (gain > 0) {
                node.getAspectsBase().add(bonus, gain);
                node.getAspects().add(bonus, gain);
            }
        }
        node.setChanged();
        node.sync();
        catalyst = ItemStack.EMPTY;
        sync();
        sendEffect(level, node.getBlockPos());
        player.displayClientMessage(
            Component.translatable("tc.node_transmuter.success", Component.translatable(targetType.getTranslationKey())).withStyle(ChatFormatting.GOLD),
            true
        );
        return true;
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

    private static @Nullable Aspect bonusAspectFor(NodeType type) {
        return switch (type) {
            case STORM -> Aspect.WEATHER;
            case TEMPORAL -> Aspect.ORDER;
            case ELDRITCH -> Aspect.ELDRITCH;
            case ALCHEMICAL -> Aspect.EXCHANGE;
            case VERDANT -> Aspect.PLANT;
            case RESONANT -> Aspect.AURA;
            default -> null;
        };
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
        player.displayClientMessage(Component.translatable("tc.node_transmuter.novis").withStyle(ChatFormatting.RED), true);
        return false;
    }

    private void sendEffect(ServerLevel level, BlockPos targetPos) {
        NodeZapPayload zap = new NodeZapPayload(
            worldPosition.getX() + 0.5F, worldPosition.getY() + 0.9F, worldPosition.getZ() + 0.5F,
            targetPos.getX() + 0.5F, targetPos.getY() + 0.5F, targetPos.getZ() + 0.5F
        );
        ModNetwork.sendToNear(level, null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 32.0, zap);
        level.playSound(null, targetPos, ModSounds.CRAFTSTART.get(), SoundSource.BLOCKS, 1.0F, 1.15F);
        level.playSound(null, targetPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !catalyst.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), catalyst);
            catalyst = ItemStack.EMPTY;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        catalyst = input.read("catalyst", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("catalyst", ItemStack.OPTIONAL_CODEC, catalyst);
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }
}
