package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectKeys;
import thaumcraft.aspect.AspectList;
import thaumcraft.crafting.CrucibleCrafting;
import thaumcraft.essentia.FilledJarItem;
import thaumcraft.essentia.PhialItem;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;

/**
 * Essentia Ledger (Книга Запасов Эссенции):
 * - Shift+RMB on a Crystalline Essentia Vault to bind (64-block range, or unlimited in the same
 *   dimension while near an active Aura Beacon).
 * - RMB in air: prints a full sorted Essentia stock report, OR remotely fills an offhand empty
 *   Glass Phial / Warded Jar with the selected Aspect, OR remotely deposits an offhand filled
 *   Phial / Jar / Crystallized Essence into the Vault.
 * - Shift+RMB in air: cycles the selected Aspect (or copies the first Aspect from the offhand item).
 */
public class EssentiaLedgerItem extends Item {
    private static final double BASE_RANGE_SQ = 64.0 * 64.0;

    public EssentiaLedgerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player != null && level.getBlockState(pos).is(ModBlocks.ESSENTIA_CRYSTALLARIUM.get())) {
            if (level instanceof ServerLevel serverLevel) {
                ItemStack stack = context.getItemInHand();
                if (player.isShiftKeyDown() || UltimateKeys.ESSENTIA_VAULT_TARGET.get(stack) == null) {
                    UltimateKeys.ESSENTIA_VAULT_TARGET.set(stack, GlobalPos.of(serverLevel.dimension(), pos.immutable()));
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.essentia_ledger.bound", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA),
                        true
                    );
                } else if (serverLevel.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault) {
                    EssentiaCrystallariumBlock.sendVaultSummary(player, vault);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        EssentiaCrystallariumBlockEntity vault = resolveVault(serverLevel, player, stack);
        if (vault == null) {
            return InteractionResultHolder.consume(stack);
        }

        ItemStack offhand = hand == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();

        // Shift+RMB in air: copy Aspect from offhand item, or cycle Vault aspects
        if (player.isShiftKeyDown()) {
            Aspect copied = detectAspectFromStack(offhand);
            if (copied != null) {
                UltimateKeys.LEDGER_ASPECT.set(stack, copied.getTag());
                vault.setSelectedAspect(copied);
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.7F, 1.4F);
                player.displayClientMessage(
                    Component.translatable("tc.essentia_ledger.selected", copied.getName(), vault.containerContains(copied))
                        .withStyle(ChatFormatting.AQUA),
                    true
                );
                return InteractionResultHolder.success(stack);
            }
            List<Aspect> sorted = vault.getSortedAspects();
            if (sorted.isEmpty()) {
                player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.empty").withStyle(ChatFormatting.GRAY), true);
                return InteractionResultHolder.consume(stack);
            }
            String currentTag = UltimateKeys.LEDGER_ASPECT.get(stack);
            int idx = -1;
            if (currentTag != null) {
                for (int i = 0; i < sorted.size(); i++) {
                    if (sorted.get(i).getTag().equals(currentTag)) {
                        idx = i;
                        break;
                    }
                }
            }
            Aspect next = sorted.get((idx + 1) % sorted.size());
            UltimateKeys.LEDGER_ASPECT.set(stack, next.getTag());
            vault.setSelectedAspect(next);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.7F, 1.35F);
            player.displayClientMessage(
                Component.translatable("tc.essentia_ledger.selected", next.getName(), vault.containerContains(next))
                    .withStyle(ChatFormatting.AQUA),
                true
            );
            return InteractionResultHolder.success(stack);
        }

        // Normal RMB with empty Glass Phial in offhand -> withdraw 8
        if (offhand.is(ModItems.GLASS_PHIAL.get())) {
            Aspect selected = resolveSelectedAspect(stack, vault);
            if (selected != null && vault.takeFromContainer(selected, PhialItem.CAPACITY)) {
                ItemStack phial = new ItemStack(ModItems.ESSENTIA_PHIAL.get());
                AspectKeys.ASPECTS.set(phial, new AspectList().add(selected, PhialItem.CAPACITY));
                if (!player.getAbilities().instabuild) {
                    offhand.shrink(1);
                }
                giveItem(serverLevel, player, phial);
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8F, 1.25F);
                player.displayClientMessage(
                    Component.translatable("tc.essentia_crystallarium.withdrawn", PhialItem.CAPACITY, selected.getName(), vault.containerContains(selected))
                        .withStyle(ChatFormatting.AQUA),
                    true
                );
                return InteractionResultHolder.success(stack);
            }
            player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.not_enough_phial").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.consume(stack);
        }

        // Normal RMB with empty Warded / Void Jar in offhand -> withdraw up to 64
        if (offhand.is(ModBlocks.WARDED_JAR.asItem()) || offhand.is(ModBlocks.VOID_JAR.asItem())) {
            Aspect selected = resolveSelectedAspect(stack, vault);
            if (selected != null) {
                int pull = Math.min(64, vault.containerContains(selected));
                if (pull > 0 && vault.takeFromContainer(selected, pull)) {
                    boolean isVoid = offhand.is(ModBlocks.VOID_JAR.asItem());
                    ItemStack jar = new ItemStack(isVoid ? ModBlocks.FILLED_VOID_JAR.get() : ModBlocks.FILLED_JAR.get());
                    AspectKeys.ASPECTS.set(jar, new AspectList().add(selected, pull));
                    if (!player.getAbilities().instabuild) {
                        offhand.shrink(1);
                    }
                    giveItem(serverLevel, player, jar);
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.85F, 1.15F);
                    player.displayClientMessage(
                        Component.translatable("tc.essentia_crystallarium.withdrawn", pull, selected.getName(), vault.containerContains(selected))
                            .withStyle(ChatFormatting.AQUA),
                        true
                    );
                    return InteractionResultHolder.success(stack);
                }
            }
            player.displayClientMessage(Component.translatable("tc.essentia_crystallarium.empty").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.consume(stack);
        }

        // Normal RMB with filled Phial in offhand -> remote deposit
        if (offhand.is(ModItems.ESSENTIA_PHIAL.get())) {
            AspectList contents = AspectKeys.ASPECTS.get(offhand);
            if (contents != null && !contents.isEmpty()) {
                Aspect aspect = contents.getAspects().get(0);
                int amt = contents.getAmount(aspect);
                int leftover = vault.addToContainer(aspect, amt);
                if (leftover < amt) {
                    if (!player.getAbilities().instabuild) {
                        offhand.shrink(1);
                        giveItem(serverLevel, player, new ItemStack(ModItems.GLASS_PHIAL.get()));
                    }
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.essentia_crystallarium.deposited", amt - leftover, aspect.getName(), vault.containerContains(aspect))
                            .withStyle(ChatFormatting.GREEN),
                        true
                    );
                    return InteractionResultHolder.success(stack);
                }
            }
        }

        // Normal RMB with Filled Jar in offhand -> remote deposit
        if (offhand.getItem() instanceof FilledJarItem filledJar) {
            AspectList contents = AspectKeys.ASPECTS.get(offhand);
            if (contents != null && !contents.isEmpty()) {
                Aspect aspect = contents.getAspects().get(0);
                int amt = contents.getAmount(aspect);
                int leftover = vault.addToContainer(aspect, amt);
                if (leftover < amt) {
                    if (!player.getAbilities().instabuild) {
                        offhand.shrink(1);
                        if (leftover > 0) {
                            ItemStack partial = new ItemStack(filledJar);
                            AspectKeys.ASPECTS.set(partial, new AspectList().add(aspect, leftover));
                            giveItem(serverLevel, player, partial);
                        } else {
                            giveItem(serverLevel, player, new ItemStack(filledJar.jar()));
                        }
                    }
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.essentia_crystallarium.deposited", amt - leftover, aspect.getName(), vault.containerContains(aspect))
                            .withStyle(ChatFormatting.GREEN),
                        true
                    );
                    return InteractionResultHolder.success(stack);
                }
            }
        }

        // Normal RMB with Crystallized Essence in offhand -> remote deposit
        if (offhand.is(ModItems.CRYSTALLIZED_ESSENCE.get())) {
            AspectList contents = AspectKeys.ASPECTS.get(offhand);
            if (contents != null && !contents.isEmpty()) {
                Aspect aspect = contents.getAspects().get(0);
                int perItem = Math.max(1, contents.getAmount(aspect));
                int leftover = vault.addToContainer(aspect, perItem);
                if (leftover < perItem) {
                    if (!player.getAbilities().instabuild) {
                        offhand.shrink(1);
                    }
                    serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.essentia_crystallarium.deposited", perItem - leftover, aspect.getName(), vault.containerContains(aspect))
                            .withStyle(ChatFormatting.GREEN),
                        true
                    );
                    return InteractionResultHolder.success(stack);
                }
            }
        }

        // Default: open full sorted stock summary in chat
        EssentiaCrystallariumBlock.sendVaultSummary(player, vault);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.85F, 1.1F);
        return InteractionResultHolder.success(stack);
    }

    private static @Nullable Aspect resolveSelectedAspect(ItemStack ledger, EssentiaCrystallariumBlockEntity vault) {
        String tag = UltimateKeys.LEDGER_ASPECT.get(ledger);
        if (tag != null) {
            Aspect a = Aspect.getAspect(tag);
            if (a != null && vault.containerContains(a) > 0) {
                return a;
            }
        }
        return vault.getSelectedAspect();
    }

    private static @Nullable Aspect detectAspectFromStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        AspectList direct = AspectKeys.ASPECTS.get(stack);
        if (direct != null && !direct.isEmpty()) {
            return direct.getAspects().get(0);
        }
        AspectList itemAspects = CrucibleCrafting.dissolveTags(stack);
        if (!itemAspects.isEmpty()) {
            return itemAspects.getAspects().get(0);
        }
        return null;
    }

    private static @Nullable EssentiaCrystallariumBlockEntity resolveVault(ServerLevel level, Player player, ItemStack stack) {
        GlobalPos target = UltimateKeys.ESSENTIA_VAULT_TARGET.get(stack);
        if (target == null) {
            player.displayClientMessage(Component.translatable("tc.essentia_ledger.unbound").withStyle(ChatFormatting.YELLOW), true);
            return null;
        }
        if (!target.dimension().equals(level.dimension())) {
            player.displayClientMessage(Component.translatable("tc.essentia_ledger.wrong_dim").withStyle(ChatFormatting.RED), true);
            return null;
        }
        BlockPos pos = target.pos();
        boolean beaconBoost = AuraBeaconBlockEntity.isNearActiveBeacon(level, pos)
            || AuraBeaconBlockEntity.isNearActiveBeacon(level, player.blockPosition());
        if (!beaconBoost && pos.distToCenterSqr(player.position()) > BASE_RANGE_SQ) {
            player.displayClientMessage(Component.translatable("tc.essentia_ledger.out_of_range").withStyle(ChatFormatting.RED), true);
            return null;
        }
        if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault)) {
            player.displayClientMessage(Component.translatable("tc.essentia_ledger.missing").withStyle(ChatFormatting.RED), true);
            return null;
        }
        return vault;
    }

    private static void giveItem(ServerLevel level, Player player, ItemStack result) {
        if (!player.getInventory().add(result)) {
            level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), result));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos target = UltimateKeys.ESSENTIA_VAULT_TARGET.get(stack);
        if (target != null) {
            BlockPos p = target.pos();
            tooltip.add(Component.translatable("tc.essentia_ledger.bound", p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tc.essentia_ledger.unbound").withStyle(ChatFormatting.GRAY));
        }
        String tag = UltimateKeys.LEDGER_ASPECT.get(stack);
        if (tag != null) {
            Aspect a = Aspect.getAspect(tag);
            if (a != null) {
                tooltip.add(Component.translatable("tc.essentia_ledger.selected_tooltip", a.getName()).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
        tooltip.add(Component.translatable("tc.essentia_ledger.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
