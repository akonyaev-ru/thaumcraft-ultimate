package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thaumcraft.blockentity.ResearchTableBlockEntity;
import thaumcraft.item.ScribingToolsItem;
import thaumcraft.registry.ModItems;
import thaumcraft.registry.ModSounds;
import thaumcraft.research.ResearchCategories;
import thaumcraft.research.ResearchItem;
import thaumcraft.research.ResearchNote;
import thaumcraft.research.ResearchNoteKeys;

/**
 * Quill of Insight (Перо Озарения):
 * - RMB with an incomplete Research Note (in offhand or inventory): completes the Research Note
 *   instantly into a ready-to-learn Discovery for 2 XP levels.
 * - RMB on a Research Table: completes any Research Note inside the table AND refills the
 *   table's Scribing Tools ink to 100%!
 */
public class InsightQuillItem extends Item {
    private static final int XP_LEVEL_COST = 2;

    public InsightQuillItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player != null && level.getBlockEntity(pos) instanceof ResearchTableBlockEntity table) {
            if (level instanceof ServerLevel serverLevel) {
                boolean didSomething = false;

                // 1. Refill Scribing Tools in slot 0 for free
                ItemStack scribe = table.getItem(ResearchTableBlockEntity.SCRIBE_SLOT);
                if (scribe.getItem() instanceof ScribingToolsItem && scribe.getDamageValue() > 0) {
                    scribe.setDamageValue(0);
                    table.setChanged();
                    didSomething = true;
                }

                // 2. Complete any incomplete Research Note placed in the table
                ItemStack noteStack = table.getItem(ResearchTableBlockEntity.NOTE_SLOT);
                if (isIncompleteNote(noteStack)) {
                    if (completeNoteInPlace(serverLevel, player, noteStack, completed -> {
                        table.setItem(ResearchTableBlockEntity.NOTE_SLOT, completed);
                        table.setChanged();
                    })) {
                        return InteractionResult.SUCCESS;
                    }
                    return InteractionResult.CONSUME;
                }

                if (didSomething) {
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
                    player.displayClientMessage(Component.translatable("tc.insight_quill.ink_refilled").withStyle(ChatFormatting.AQUA), true);
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack quill = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(quill, true);
        }

        // Check offhand first, then main inventory
        ItemStack offhand = hand == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();
        if (isIncompleteNote(offhand)) {
            InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (completeNoteInPlace(serverLevel, player, offhand, completed -> player.setItemInHand(otherHand, completed))) {
                return InteractionResultHolder.success(quill);
            }
            return InteractionResultHolder.consume(quill);
        }

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack cand = player.getInventory().getItem(i);
            if (isIncompleteNote(cand)) {
                final int slot = i;
                if (completeNoteInPlace(serverLevel, player, cand, completed -> player.getInventory().setItem(slot, completed))) {
                    return InteractionResultHolder.success(quill);
                }
                return InteractionResultHolder.consume(quill);
            }
        }

        player.displayClientMessage(Component.translatable("tc.insight_quill.no_note").withStyle(ChatFormatting.YELLOW), true);
        return InteractionResultHolder.pass(quill);
    }

    private static boolean isIncompleteNote(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ModItems.RESEARCH_NOTES.get())) {
            return false;
        }
        ResearchNote note = ResearchNoteKeys.NOTE.get(stack);
        return note != null && !note.complete();
    }

    private static boolean completeNoteInPlace(
        ServerLevel level,
        Player player,
        ItemStack noteStack,
        java.util.function.Consumer<ItemStack> replacer
    ) {
        ResearchNote note = ResearchNoteKeys.NOTE.get(noteStack);
        if (note == null || note.complete()) {
            return false;
        }
        if (!player.getAbilities().instabuild && player.experienceLevel < XP_LEVEL_COST) {
            player.displayClientMessage(
                Component.translatable("tc.insight_quill.need_xp", XP_LEVEL_COST).withStyle(ChatFormatting.RED),
                true
            );
            return false;
        }
        if (!player.getAbilities().instabuild) {
            player.giveExperienceLevels(-XP_LEVEL_COST);
        }

        ItemStack discovery = new ItemStack(ModItems.DISCOVERY.get());
        ResearchNoteKeys.NOTE.set(discovery, new ResearchNote(note.key(), note.color(), true, note.copies(), note.hexes()));
        replacer.accept(discovery);

        ResearchItem research = ResearchCategories.getResearch(note.key());
        Component name = research != null ? Component.translatable(research.nameKey()) : Component.literal(note.key());
        level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.2, player.getZ(), 24, 0.45, 0.5, 0.45, 0.08);
        level.playSound(null, player.blockPosition(), ModSounds.LEARN.get(), SoundSource.PLAYERS, 0.85F, 1.2F);
        player.displayClientMessage(
            Component.translatable("tc.insight_quill.completed", name).withStyle(ChatFormatting.GOLD),
            true
        );
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.insight_quill.tooltip", XP_LEVEL_COST).withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
