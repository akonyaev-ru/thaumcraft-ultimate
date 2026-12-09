package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.wand.WandItem;

public class OsmoticEnchanterBlockEntity extends TcBlockEntity {
    private static final int VIS_COST_PER_PRIMAL = 15; // 15 vis of each primal aspect (discounts apply)
    private ItemStack item = ItemStack.EMPTY;

    public OsmoticEnchanterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OSMOTIC_ENCHANTER.get(), pos, state);
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack stack) {
        this.item = stack;
        sync();
    }

    public ItemStack takeItem() {
        ItemStack removed = item;
        item = ItemStack.EMPTY;
        sync();
        return removed;
    }

    public boolean tryOsmoticEnchant(ServerLevel serverLevel, Player player, ItemStack wand) {
        if (item.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.osmotic.empty").withStyle(ChatFormatting.YELLOW), true);
            return false;
        }
        Registry<Enchantment> registry = serverLevel.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments current = EnchantmentHelper.getEnchantmentsForCrafting(item);
        List<Holder.Reference<Enchantment>> candidates = new ArrayList<>();
        for (Holder.Reference<Enchantment> holder : registry.holders().toList()) {
            Enchantment ench = holder.value();
            if (!ench.canEnchant(item)) {
                continue;
            }
            int curLevel = current.getLevel(holder);
            if (curLevel >= ench.getMaxLevel()) {
                continue;
            }
            boolean compatible = true;
            for (Holder<Enchantment> existing : current.keySet()) {
                if (!existing.equals(holder) && !Enchantment.areCompatible(existing, holder)) {
                    compatible = false;
                    break;
                }
            }
            if (compatible) {
                candidates.add(holder);
            }
        }
        if (candidates.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.osmotic.maxed").withStyle(ChatFormatting.GOLD), true);
            return false;
        }

        AspectList cost = new AspectList();
        for (Aspect primal : Aspect.getPrimalAspects()) {
            cost.add(primal, VIS_COST_PER_PRIMAL);
        }
        boolean paid = player.getAbilities().instabuild
            || (wand.getItem() instanceof WandItem wandItem && wandItem.consumeAllVis(wand, player, cost, true, true));
        if (!paid) {
            player.displayClientMessage(Component.translatable("tc.osmotic.novis").withStyle(ChatFormatting.RED), true);
            return false;
        }

        Holder.Reference<Enchantment> chosen = candidates.get(serverLevel.getRandom().nextInt(candidates.size()));
        int nextLevel = Math.min(chosen.value().getMaxLevel(), current.getLevel(chosen) + 1);
        item.enchant(chosen, nextLevel);
        sync();

        NodeZapPayload zap = new NodeZapPayload(
            worldPosition.getX() + 0.5F, worldPosition.getY() + 1.4F, worldPosition.getZ() + 0.5F,
            worldPosition.getX() + 0.5F, worldPosition.getY() + 0.85F, worldPosition.getZ() + 0.5F
        );
        ModNetwork.sendToNear(serverLevel, null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 24.0, zap);
        serverLevel.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.15F);
        player.displayClientMessage(
            Component.translatable("tc.osmotic.success", Enchantment.getFullname(chosen, nextLevel)).withStyle(ChatFormatting.AQUA),
            true
        );
        return true;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !item.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), item);
            item = ItemStack.EMPTY;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        item = input.read("item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("item", ItemStack.OPTIONAL_CODEC, item);
    }
}
