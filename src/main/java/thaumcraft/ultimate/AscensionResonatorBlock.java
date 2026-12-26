package thaumcraft.ultimate;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.block.DirectionalPlacement;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.platform.ModNetwork;

/**
 * Ascension Resonator (Резонатор Вознесения):
 * Place within 8 blocks of a Mega-Node and RMB with any enchanted weapon, tool, or armor:
 * - Node >= 5,000 Vis: Archmage Seal I (+1 to EVERY enchantment above vanilla cap + Unbreakable!)
 * - Node >= 10,000 Vis: Archmage Seal II (+2 to EVERY enchantment above vanilla cap!)
 */
public class AscensionResonatorBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = DirectionalPlacement.FACING;
    public static final MapCodec<AscensionResonatorBlock> CODEC = simpleCodec(AscensionResonatorBlock::new);

    public AscensionResonatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, DirectionalPlacement.placementFacing(context));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return DirectionalPlacement.rotate(state, rotation);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return DirectionalPlacement.mirror(state, mirror);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AscensionResonatorBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return ItemInteractionResult.SUCCESS;
        }

        NodeBlockEntity node = SingularityForgeBlockEntity.findStrongestNode(serverLevel, pos);
        int vis = MegaNodeEvents.totalVis(node);
        if (player instanceof ServerPlayer sp && vis >= MegaNodeEvents.TIER_1_VIS) {
            MegaNodeEvents.awardMilestones(sp, vis);
        }

        int currentSeal = UltimateKeys.ARCHMAGE_SEAL.getOrDefault(stack, 0);
        if (currentSeal >= 2) {
            player.displayClientMessage(Component.translatable("tc.ascension.already_max").withStyle(ChatFormatting.GOLD), true);
            return ItemInteractionResult.CONSUME;
        }

        ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (ench.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.ascension.need_enchanted").withStyle(ChatFormatting.YELLOW), true);
            return ItemInteractionResult.CONSUME;
        }

        int requiredVis = currentSeal == 0 ? MegaNodeEvents.TIER_3_VIS : MegaNodeEvents.TIER_4_VIS;
        if (node == null || vis < requiredVis) {
            player.displayClientMessage(
                Component.translatable("tc.ascension.low_vis", vis, requiredVis).withStyle(ChatFormatting.RED),
                true
            );
            return ItemInteractionResult.CONSUME;
        }

        // Upgrade every enchantment on the item by +1 level (beyond vanilla caps!)
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : ench.entrySet()) {
            mutable.set(entry.getKey(), Math.min(10, entry.getIntValue() + 1));
        }
        stack.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        if (stack.isDamageableItem()) {
            stack.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
        }

        int nextSeal = currentSeal + 1;
        UltimateKeys.ARCHMAGE_SEAL.set(stack, nextSeal);
        updateSealLore(stack, nextSeal);

        BlockPos np = node.getBlockPos();
        ModNetwork.sendToNear(
            serverLevel, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 48.0,
            new NodeZapPayload(np.getX() + 0.5F, np.getY() + 0.5F, np.getZ() + 0.5F,
                pos.getX() + 0.5F, pos.getY() + 0.85F, pos.getZ() + 0.5F)
        );
        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 35, 0.5, 0.6, 0.5, 0.15);
        serverLevel.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 0.9F, nextSeal == 2 ? 1.25F : 1.0F);
        player.displayClientMessage(Component.translatable("tc.ascension.upgraded." + nextSeal).withStyle(ChatFormatting.GOLD), true);
        return ItemInteractionResult.CONSUME;
    }

    private static void updateSealLore(ItemStack stack, int sealLevel) {
        ItemLore existing = stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        List<Component> lines = new ArrayList<>();
        for (Component line : existing.lines()) {
            String plain = line.getString();
            if (!plain.contains("Печать Архимага") && !plain.contains("Archmage Seal")) {
                lines.add(line);
            }
        }
        lines.add(Component.translatable("tooltip.thaumcraft.archmage_seal." + sealLevel)
            .withStyle(sealLevel >= 2 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        stack.set(DataComponents.LORE, new ItemLore(lines));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            NodeBlockEntity node = SingularityForgeBlockEntity.findStrongestNode(serverLevel, pos);
            int vis = MegaNodeEvents.totalVis(node);
            player.displayClientMessage(
                Component.translatable("tc.ascension.status", vis).withStyle(vis >= MegaNodeEvents.TIER_3_VIS ? ChatFormatting.AQUA : ChatFormatting.YELLOW),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
