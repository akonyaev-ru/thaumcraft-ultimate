package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModItems;

public class CurativeVatBlockEntity extends TcBlockEntity {
    public CurativeVatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CURATIVE_VAT.get(), pos, state);
    }

    public boolean tryApplyItem(ServerLevel level, Player player, ItemStack stack) {
        // 1. Self-Infusion catalysts
        String key = infusionKeyFor(stack);
        if (key != null) {
            CompoundTag data = player.getPersistentData();
            if (data.getBoolean(key)) {
                player.displayClientMessage(Component.translatable("tc.curative_vat.already_infused").withStyle(ChatFormatting.YELLOW), true);
                return false;
            }
            data.putBoolean(key, true);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.sendParticles(ParticleTypes.ENCHANT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 32, 0.5, 0.6, 0.5, 0.4);
            level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.25F);
            player.displayClientMessage(
                Component.translatable("tc.curative_vat.infused", stack.getHoverName()).withStyle(ChatFormatting.GOLD),
                true
            );
            return true;
        }

        // 2. Mob cloning via filled Blood Syringe + 2x Awakened Blood
        if (stack.is(ModItems.BLOOD_SYRINGE.get())) {
            String entityId = UltimateKeys.SYRINGE_ENTITY.get(stack);
            if (entityId == null || entityId.isEmpty()) {
                player.displayClientMessage(Component.translatable("tc.curative_vat.empty_syringe").withStyle(ChatFormatting.YELLOW), true);
                return false;
            }
            BlockPos spawnPos = worldPosition.above();
            if (!level.isEmptyBlock(spawnPos)) {
                player.displayClientMessage(Component.translatable("tc.curative_vat.blocked").withStyle(ChatFormatting.RED), true);
                return false;
            }
            if (!player.getAbilities().instabuild && !consumeAwakenedBlood(player, 2)) {
                player.displayClientMessage(Component.translatable("tc.curative_vat.need_blood").withStyle(ChatFormatting.RED), true);
                return false;
            }
            Optional<EntityType<?>> optType = EntityType.byString(entityId);
            if (optType.isEmpty()) {
                return false;
            }
            Entity clone = optType.get().create(level);
            if (clone == null) {
                return false;
            }
            clone.moveTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.1, spawnPos.getZ() + 0.5, player.getYRot(), 0.0F);
            level.addFreshEntity(clone);
            if (!player.getAbilities().instabuild) {
                UltimateKeys.SYRINGE_ENTITY.remove(stack);
            }
            level.sendParticles(ParticleTypes.HEART, spawnPos.getX() + 0.5, spawnPos.getY() + 0.6, spawnPos.getZ() + 0.5, 12, 0.4, 0.4, 0.4, 0.04);
            level.playSound(null, spawnPos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.15F);
            player.displayClientMessage(
                Component.translatable("tc.curative_vat.cloned", optType.get().getDescription()).withStyle(ChatFormatting.AQUA),
                true
            );
            return true;
        }

        return false;
    }

    public void interactEmptyHand(ServerLevel level, Player player) {
        CompoundTag data = player.getPersistentData();
        if (player.isShiftKeyDown()) {
            data.remove(HorizonsEvents.KEY_QUICKSILVER);
            data.remove(HorizonsEvents.KEY_DIAMOND);
            data.remove(HorizonsEvents.KEY_CHAMELEON);
            data.remove(HorizonsEvents.KEY_ENDER);
            level.playSound(null, worldPosition, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.8F, 1.1F);
            player.displayClientMessage(Component.translatable("tc.curative_vat.cleared").withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        // Full curative restoration
        player.setHealth(player.getMaxHealth());
        player.getFoodData().eat(20, 20.0F);
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.HUNGER);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.CONFUSION);

        List<Component> active = new ArrayList<>();
        if (data.getBoolean(HorizonsEvents.KEY_QUICKSILVER)) active.add(Component.translatable("item.thaumcraft.quicksilver_limbs"));
        if (data.getBoolean(HorizonsEvents.KEY_DIAMOND)) active.add(Component.translatable("item.thaumcraft.diamond_skin"));
        if (data.getBoolean(HorizonsEvents.KEY_CHAMELEON)) active.add(Component.translatable("item.thaumcraft.chameleon_skin"));
        if (data.getBoolean(HorizonsEvents.KEY_ENDER)) active.add(Component.translatable("item.thaumcraft.ender_heart"));

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.5, 0.5, 0.5, 0.04);
        level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.2F);
        if (active.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.curative_vat.healed").withStyle(ChatFormatting.GREEN), true);
        } else {
            net.minecraft.network.chat.MutableComponent joined = Component.empty();
            for (int i = 0; i < active.size(); i++) {
                if (i > 0) {
                    joined.append(", ");
                }
                joined.append(active.get(i));
            }
            player.displayClientMessage(
                Component.translatable("tc.curative_vat.healed_status", joined).withStyle(ChatFormatting.GREEN),
                true
            );
        }
    }

    private static String infusionKeyFor(ItemStack stack) {
        if (stack.is(ModItems.QUICKSILVER_LIMBS.get())) return HorizonsEvents.KEY_QUICKSILVER;
        if (stack.is(ModItems.DIAMOND_SKIN.get())) return HorizonsEvents.KEY_DIAMOND;
        if (stack.is(ModItems.CHAMELEON_SKIN.get())) return HorizonsEvents.KEY_CHAMELEON;
        if (stack.is(ModItems.ENDER_HEART.get())) return HorizonsEvents.KEY_ENDER;
        return null;
    }

    private static boolean consumeAwakenedBlood(Player player, int needed) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.AWAKENED_BLOOD.get())) {
                total += s.getCount();
            }
        }
        if (total < needed) {
            return false;
        }
        int remaining = needed;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.AWAKENED_BLOOD.get())) {
                int take = Math.min(remaining, s.getCount());
                s.shrink(take);
                remaining -= take;
            }
        }
        return true;
    }
}
