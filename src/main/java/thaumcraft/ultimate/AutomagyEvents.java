package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.platform.Baubles;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class AutomagyEvents {
    private AutomagyEvents() {
    }

    private static boolean hasItemAnywhere(Player player, net.minecraft.world.item.Item item) {
        if (Baubles.hasAnyEquipped(player, item)) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack findActiveMirror(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(ModItems.HUNGRY_HAND_MIRROR.get()) && HungryHandMirrorItem.isActive(s) && UltimateKeys.INVENTARIUM_TARGET.get(s) != null) {
                return s;
            }
        }
        for (ItemStack s : Baubles.stacks(player)) {
            if (s.is(ModItems.HUNGRY_HAND_MIRROR.get()) && HungryHandMirrorItem.isActive(s) && UltimateKeys.INVENTARIUM_TARGET.get(s) != null) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // 1. Ember Heart: permanent Fire Resistance + extinguish
        if (hasItemAnywhere(player, ModItems.EMBER_HEART.get())) {
            if (player.isOnFire()) {
                player.clearFire();
            }
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false));
            }
        }

        // 2. Avarice Pearl: Luck III
        if (player.tickCount % 20 == 0 && hasItemAnywhere(player, ModItems.AVARICE_PEARL.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 80, 2, true, false));
        }

        // 3. Crystal Brain: 12-block XP orb vacuum
        if (player.tickCount % 5 == 0 && hasItemAnywhere(player, ModItems.CRYSTAL_BRAIN.get())) {
            AABB area = player.getBoundingBox().inflate(12.0);
            for (ExperienceOrb orb : serverLevel.getEntitiesOfClass(ExperienceOrb.class, area, ExperienceOrb::isAlive)) {
                orb.setDeltaMovement(
                    (player.getX() - orb.getX()) * 0.25,
                    (player.getY() + 0.5 - orb.getY()) * 0.25,
                    (player.getZ() - orb.getZ()) * 0.25
                );
                orb.hurtMarked = true;
            }
        }

        // 4. Hungry Hand Mirror: teleport nearby drops straight into bound Inventarium / chest
        if (player.tickCount % 10 == 0) {
            ItemStack mirror = findActiveMirror(player);
            if (!mirror.isEmpty()) {
                GlobalPos target = UltimateKeys.INVENTARIUM_TARGET.get(mirror);
                if (target != null && target.dimension().equals(serverLevel.dimension())) {
                    BlockPos pos = target.pos();
                    if (serverLevel.isLoaded(pos)) {
                        boolean isInventarium = serverLevel.getBlockState(pos).is(ModBlocks.INVENTARIUM_CORE.get());
                        BlockEntity be = serverLevel.getBlockEntity(pos);
                        if (isInventarium || be instanceof Container) {
                            AABB area = player.getBoundingBox().inflate(6.0);
                            for (ItemEntity itemEntity : serverLevel.getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && !e.hasPickUpDelay())) {
                                ItemStack stack = itemEntity.getItem();
                                if (stack.isEmpty()) {
                                    continue;
                                }
                                ItemStack remainder = isInventarium
                                    ? InventariumCoreBlockEntity.depositStack(serverLevel, pos, stack)
                                    : InventariumCoreBlockEntity.depositIntoContainers(List.of((Container) be), stack);
                                if (remainder.getCount() < stack.getCount()) {
                                    serverLevel.sendParticles(ParticleTypes.PORTAL, itemEntity.getX(), itemEntity.getY() + 0.2, itemEntity.getZ(), 5, 0.12, 0.12, 0.12, 0.02);
                                    if (remainder.isEmpty()) {
                                        itemEntity.discard();
                                    } else {
                                        itemEntity.setItem(remainder);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    static void onMobKilled(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Enemy)) {
            return;
        }
        // Crystal Brain: +25% bonus XP on enemy kills
        if (hasItemAnywhere(player, ModItems.CRYSTAL_BRAIN.get())) {
            player.giveExperiencePoints(3);
        }
        // Avarice Pearl: 30% chance to drop Thaumcraft Gold Coin
        if (hasItemAnywhere(player, ModItems.AVARICE_PEARL.get()) && serverLevel.random.nextFloat() < 0.30F) {
            ItemEntity coin = new ItemEntity(serverLevel, victim.getX(), victim.getY() + 0.3, victim.getZ(), new ItemStack(ModItems.GOLD_COIN.get()));
            serverLevel.addFreshEntity(coin);
        }
    }

    @SubscribeEvent
    static void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
        if (!(event.getEntity().level() instanceof ServerLevel serverLevel)) {
            return;
        }
        // Ring of Ender Disjunction blocks Enderman / Shulker teleportation within 12 blocks
        AABB area = event.getEntity().getBoundingBox().inflate(12.0);
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, area, Player::isAlive)) {
            if (hasItemAnywhere(player, ModItems.ENDER_DISJUNCTION_RING.get())) {
                event.setCanceled(true);
                serverLevel.sendParticles(
                    ParticleTypes.WITCH,
                    event.getEntity().getX(), event.getEntity().getY() + 1.0, event.getEntity().getZ(),
                    10, 0.3, 0.5, 0.3, 0.03
                );
                return;
            }
        }
    }

    @SubscribeEvent
    static void onPlayerDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO) && hasItemAnywhere(player, ModItems.ENDER_DISJUNCTION_RING.get())) {
            event.setAmount(event.getAmount() * 0.85F);
        }
    }
}
