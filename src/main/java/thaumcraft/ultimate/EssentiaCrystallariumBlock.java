package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectKeys;
import thaumcraft.aspect.AspectList;
import thaumcraft.block.DirectionalPlacement;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.essentia.FilledJarItem;
import thaumcraft.essentia.PhialItem;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;

public class EssentiaCrystallariumBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = DirectionalPlacement.FACING;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);
    private static final VoxelShape[] SHAPES = DirectionalPlacement.sixWayShapes(SHAPE);

    public EssentiaCrystallariumBlock(Properties properties) {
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
        return new EssentiaCrystallariumBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.ESSENTIA_CRYSTALLARIUM.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> EssentiaCrystallariumBlockEntity.serverTick(lvl, pos, st, (EssentiaCrystallariumBlockEntity) be);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault) {
            AspectList stored = AspectKeys.ASPECTS.get(stack);
            if (stored != null && !stored.isEmpty()) {
                vault.setAspects(stored);
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack drop = new ItemStack(this);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof EssentiaCrystallariumBlockEntity vault && vault.getTotalEssentia() > 0) {
            AspectKeys.ASPECTS.set(drop, vault.getAspects().copy());
        }
        return List.of(drop);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        TcBlockEntity.beforeRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault ? vault.getComparatorSignal() : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
    ) {
        if (stack.is(ModItems.ESSENTIA_LEDGER.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }

        // 1. Deposit filled Essentia Phial
        if (stack.is(ModItems.ESSENTIA_PHIAL.get())) {
            if (level instanceof ServerLevel serverLevel) {
                AspectList contents = AspectKeys.ASPECTS.get(stack);
                if (contents != null && !contents.isEmpty()) {
                    Aspect aspect = contents.getAspects().get(0);
                    int amt = contents.getAmount(aspect);
                    int leftover = vault.addToContainer(aspect, amt);
                    if (leftover < amt) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                            giveItem(serverLevel, pos, player, new ItemStack(ModItems.GLASS_PHIAL.get()));
                        }
                        playDepositFx(serverLevel, pos, player, aspect, amt - leftover, vault.containerContains(aspect));
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 2. Deposit Filled Jar / Void Jar
        if (stack.getItem() instanceof FilledJarItem filledJar) {
            if (level instanceof ServerLevel serverLevel) {
                AspectList contents = AspectKeys.ASPECTS.get(stack);
                if (contents != null && !contents.isEmpty()) {
                    Aspect aspect = contents.getAspects().get(0);
                    int amt = contents.getAmount(aspect);
                    int leftover = vault.addToContainer(aspect, amt);
                    if (leftover < amt) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                            if (leftover > 0) {
                                ItemStack partial = new ItemStack(filledJar);
                                AspectKeys.ASPECTS.set(partial, new AspectList().add(aspect, leftover));
                                giveItem(serverLevel, pos, player, partial);
                            } else {
                                giveItem(serverLevel, pos, player, new ItemStack(filledJar.jar()));
                            }
                        }
                        playDepositFx(serverLevel, pos, player, aspect, amt - leftover, vault.containerContains(aspect));
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 3. Deposit Crystallized Essence
        if (stack.is(ModItems.CRYSTALLIZED_ESSENCE.get())) {
            if (level instanceof ServerLevel serverLevel) {
                AspectList contents = AspectKeys.ASPECTS.get(stack);
                if (contents != null && !contents.isEmpty()) {
                    Aspect aspect = contents.getAspects().get(0);
                    int perItem = Math.max(1, contents.getAmount(aspect));
                    int countToTake = player.isShiftKeyDown() ? stack.getCount() : 1;
                    int totalAdded = 0;
                    for (int i = 0; i < countToTake; i++) {
                        int leftover = vault.addToContainer(aspect, perItem);
                        if (leftover < perItem) {
                            totalAdded += (perItem - leftover);
                            if (!player.getAbilities().instabuild) {
                                stack.shrink(1);
                            }
                        } else {
                            break;
                        }
                    }
                    if (totalAdded > 0) {
                        playDepositFx(serverLevel, pos, player, aspect, totalAdded, vault.containerContains(aspect));
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 4. Withdraw into empty Glass Phial (8 units of selected aspect)
        if (stack.is(ModItems.GLASS_PHIAL.get())) {
            if (level instanceof ServerLevel serverLevel) {
                Aspect aspect = vault.getSelectedAspect();
                if (aspect != null && vault.takeFromContainer(aspect, PhialItem.CAPACITY)) {
                    ItemStack phial = new ItemStack(ModItems.ESSENTIA_PHIAL.get());
                    AspectKeys.ASPECTS.set(phial, new AspectList().add(aspect, PhialItem.CAPACITY));
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    giveItem(serverLevel, pos, player, phial);
                    playWithdrawFx(serverLevel, pos, player, aspect, PhialItem.CAPACITY, vault.containerContains(aspect));
                } else {
                    player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.not_enough_phial").withStyle(ChatFormatting.YELLOW), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        // 5. Withdraw into empty Warded Jar or Void Jar (up to 64 units of selected aspect)
        if (stack.is(ModBlocks.WARDED_JAR.asItem()) || stack.is(ModBlocks.VOID_JAR.asItem())) {
            if (level instanceof ServerLevel serverLevel) {
                Aspect aspect = vault.getSelectedAspect();
                if (aspect != null) {
                    int available = vault.containerContains(aspect);
                    int pull = Math.min(64, available);
                    if (pull > 0 && vault.takeFromContainer(aspect, pull)) {
                        boolean isVoid = stack.is(ModBlocks.VOID_JAR.asItem());
                        ItemStack jarStack = new ItemStack(isVoid ? ModBlocks.FILLED_VOID_JAR.get() : ModBlocks.FILLED_JAR.get());
                        AspectKeys.ASPECTS.set(jarStack, new AspectList().add(aspect, pull));
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        giveItem(serverLevel, pos, player, jarStack);
                        playWithdrawFx(serverLevel, pos, player, aspect, pull, vault.containerContains(aspect));
                    } else {
                        player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.empty").withStyle(ChatFormatting.YELLOW), true);
                    }
                } else {
                    player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.empty").withStyle(ChatFormatting.YELLOW), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault) {
            if (player.isShiftKeyDown()) {
                Aspect next = vault.cycleSelectedAspect();
                if (next != null) {
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.BLOCKS, 0.65F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.essentia_crystallarium.selected", next.getName(), vault.containerContains(next)).withStyle(ChatFormatting.AQUA),
                        true
                    );
                } else {
                    player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.empty").withStyle(ChatFormatting.GRAY), true);
                }
            } else {
                sendVaultSummary(player, vault);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    public static void sendVaultSummary(Player player, EssentiaCrystallariumBlockEntity vault) {
        List<Aspect> sorted = vault.getSortedAspects();
        if (sorted.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.empty").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        Aspect selected = vault.getSelectedAspect();
        player.sendSystemMessage(
            Component.translatable(
                "tc.essentia_crystallarium.summary_header",
                vault.getUniqueAspectCount(),
                vault.getTotalEssentia(),
                selected != null ? selected.getName() : "-"
            ).withStyle(ChatFormatting.GOLD)
        );
        int limit = Math.min(sorted.size(), 18);
        MutableComponent line = Component.empty();
        for (int i = 0; i < limit; i++) {
            Aspect a = sorted.get(i);
            int amt = vault.containerContains(a);
            if (i > 0) {
                line.append(Component.literal("  •  ").withStyle(ChatFormatting.DARK_GRAY));
            }
            ChatFormatting color = a == selected ? ChatFormatting.AQUA : ChatFormatting.LIGHT_PURPLE;
            line.append(Component.literal(a.getName() + ": ").withStyle(color))
                .append(Component.literal(String.valueOf(amt)).withStyle(ChatFormatting.WHITE));
            if ((i + 1) % 3 == 0 || i == limit - 1) {
                player.sendSystemMessage(line);
                line = Component.empty();
            }
        }
        if (sorted.size() > limit) {
            player.sendSystemMessage(
                Component.translatable("tc.essentia_crystallarium.more_aspects", sorted.size() - limit).withStyle(ChatFormatting.GRAY)
            );
        }
    }

    private static void playDepositFx(ServerLevel level, BlockPos pos, Player player, Aspect aspect, int added, int total) {
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.35F);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 10, 0.25, 0.25, 0.25, 0.03);
        player.displayClientMessage(
            Component.translatable("tc.essentia_crystallarium.deposited", added, aspect.getName(), total).withStyle(ChatFormatting.GREEN),
            true
        );
    }

    private static void playWithdrawFx(ServerLevel level, BlockPos pos, Player player, Aspect aspect, int taken, int left) {
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85F, 1.2F);
        level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 10, 0.25, 0.25, 0.25, 0.03);
        player.displayClientMessage(
            Component.translatable("tc.essentia_crystallarium.withdrawn", taken, aspect.getName(), left).withStyle(ChatFormatting.AQUA),
            true
        );
    }

    private static void giveItem(ServerLevel level, BlockPos pos, Player player, ItemStack result) {
        if (!player.getInventory().add(result)) {
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, result));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        AspectList stored = AspectKeys.ASPECTS.get(stack);
        if (stored != null && stored.visSize() > 0) {
            tooltip.add(
                Component.translatable("tc.essentia_crystallarium.stored_tooltip", stored.size(), stored.visSize())
                    .withStyle(ChatFormatting.AQUA)
            );
        }
        tooltip.add(Component.translatable("tc.essentia_crystallarium.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
