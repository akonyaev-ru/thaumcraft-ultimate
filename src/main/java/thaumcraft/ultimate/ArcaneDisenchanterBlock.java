package thaumcraft.ultimate;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.block.DirectionalPlacement;

/**
 * Arcane Disenchanter (Магический Сниматель Чар):
 * - RMB with an enchanted item (with a plain Book in offhand or inventory): cleanly transfers the
 *   top enchantment into an Enchanted Book WITHOUT destroying the item! Powered by 8 Praecantatio
 *   from any nearby Crystalline Vault/Jar (24b), or 3 XP levels.
 * - Shift+RMB with any tool/armor: purges its Anvil Repair Cost penalty back to 0!
 */
public class ArcaneDisenchanterBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = DirectionalPlacement.FACING;
    private static final int ESSENTIA_COST = 8;
    private static final int XP_FALLBACK_COST = 3;
    private static final VoxelShape SHAPE = Block.box(1.5, 0.0, 1.5, 14.5, 15.0, 14.5);
    private static final VoxelShape[] SHAPES = DirectionalPlacement.sixWayShapes(SHAPE);

    public ArcaneDisenchanterBlock(Properties properties) {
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return DirectionalPlacement.shapeFor(SHAPES, state);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcaneDisenchanterBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
    ) {
        if (stack.isEmpty()) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!(level instanceof ServerLevel serverLevel) || !(level.getBlockEntity(pos) instanceof ArcaneDisenchanterBlockEntity be)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // Shift+RMB: clear Anvil repair cost penalty on the held item
        if (player.isShiftKeyDown()) {
            int repairCost = stack.getOrDefault(DataComponents.REPAIR_COST, 0);
            if (repairCost > 0) {
                stack.set(DataComponents.REPAIR_COST, 0);
                serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.04);
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.4F);
                player.displayClientMessage(Component.translatable("tc.arcane_disenchanter.repair_reset").withStyle(ChatFormatting.GREEN), true);
            } else {
                player.displayClientMessage(Component.translatable("tc.arcane_disenchanter.no_penalty").withStyle(ChatFormatting.GRAY), true);
            }
            return ItemInteractionResult.SUCCESS;
        }

        // Normal RMB: strip the top enchantment into an Enchanted Book without damaging the item
        ItemEnchantments current = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (current.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.arcane_disenchanter.no_enchants").withStyle(ChatFormatting.YELLOW), true);
            return ItemInteractionResult.SUCCESS;
        }

        ItemStack bookStack = findPlainBook(player, hand);
        if (bookStack.isEmpty() && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.translatable("tc.arcane_disenchanter.need_book").withStyle(ChatFormatting.YELLOW), true);
            return ItemInteractionResult.SUCCESS;
        }

        boolean paid = player.getAbilities().instabuild || be.tryDrainPraecantatio(ESSENTIA_COST);
        if (!paid) {
            if (player.experienceLevel >= XP_FALLBACK_COST) {
                player.giveExperienceLevels(-XP_FALLBACK_COST);
                paid = true;
            } else {
                player.displayClientMessage(
                    Component.translatable("tc.arcane_disenchanter.need_cost", ESSENTIA_COST, XP_FALLBACK_COST).withStyle(ChatFormatting.RED),
                    true
                );
                return ItemInteractionResult.SUCCESS;
            }
        }

        Object2IntMap.Entry<Holder<Enchantment>> first = current.entrySet().iterator().next();
        Holder<Enchantment> stripped = first.getKey();
        int strippedLvl = first.getIntValue();

        // Remove only that single enchantment from the item
        ItemEnchantments.Mutable remaining = new ItemEnchantments.Mutable(current);
        remaining.set(stripped, 0);
        stack.set(DataComponents.ENCHANTMENTS, remaining.toImmutable());
        stack.set(DataComponents.REPAIR_COST, 0);

        // Create Enchanted Book holding the extracted enchantment
        ItemStack enchBook = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(stripped, strippedLvl);
        enchBook.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());

        if (!player.getAbilities().instabuild && !bookStack.isEmpty()) {
            bookStack.shrink(1);
        }
        if (!player.getInventory().add(enchBook)) {
            serverLevel.addFreshEntity(new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, enchBook));
        }

        serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 24, 0.35, 0.35, 0.35, 0.08);
        serverLevel.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.9F, 1.35F);
        player.displayClientMessage(
            Component.translatable("tc.arcane_disenchanter.extracted", Enchantment.getFullname(stripped, strippedLvl))
                .withStyle(ChatFormatting.LIGHT_PURPLE),
            true
        );
        return ItemInteractionResult.SUCCESS;
    }

    private static ItemStack findPlainBook(Player player, InteractionHand usedHand) {
        ItemStack offhand = usedHand == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();
        if (offhand.is(Items.BOOK)) {
            return offhand;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(Items.BOOK)) {
                return st;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.arcane_disenchanter.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
