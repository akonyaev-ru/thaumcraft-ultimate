package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.Thaumcraft;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;

/**
 * Thaumcraft 6 Causality Collapser (Коллапсер Причинности):
 * - Use near a Flux Rift (within 12 blocks): collapses the rift in a dramatic arcane implosion,
 *   yielding 1 Primordial Pearl + 2-4 Void Seeds!
 * - Use away from any Flux Rift: triggers a tactical void implosion pulling and damaging nearby monsters.
 */
public class CausalityCollapserItem extends Item {
    private static final int RIFT_SEARCH_RANGE = 12;

    public CausalityCollapserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            BlockPos riftPos = findNearestRift(serverLevel, player.blockPosition());
            if (riftPos != null) {
                collapseRift(serverLevel, player, riftPos);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
            // Tactical void implosion at aim point
            Vec3 target = player.getEyePosition().add(player.getLookAngle().scale(6.0));
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, target.x, target.y, target.z, 1, 0, 0, 0, 0);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, target.x, target.y, target.z, 40, 1.5, 1.5, 1.5, 0.15);
            serverLevel.playSound(null, BlockPos.containing(target), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 0.65F);
            AABB area = new AABB(target.x - 5.5, target.y - 4.0, target.z - 5.5, target.x + 5.5, target.y + 4.0, target.z + 5.5);
            for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e instanceof Monster && e.isAlive())) {
                Vec3 pull = target.subtract(mob.position()).normalize().scale(0.85);
                mob.setDeltaMovement(pull);
                mob.hurtMarked = true;
                mob.hurt(serverLevel.damageSources().indirectMagic(player, player), 16.0F);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.getCooldowns().addCooldown(this, 30);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static BlockPos findNearestRift(ServerLevel level, BlockPos origin) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -8; dy <= 8; dy++) {
            for (int dx = -RIFT_SEARCH_RANGE; dx <= RIFT_SEARCH_RANGE; dx++) {
                for (int dz = -RIFT_SEARCH_RANGE; dz <= RIFT_SEARCH_RANGE; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockState(cursor).is(ModBlocks.FLUX_RIFT.get())) {
                        double d = origin.distSqr(cursor);
                        if (d < bestDist) {
                            bestDist = d;
                            best = cursor.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    private static void collapseRift(ServerLevel level, Player player, BlockPos riftPos) {
        level.removeBlock(riftPos, false);
        double x = riftPos.getX() + 0.5;
        double y = riftPos.getY() + 0.5;
        double z = riftPos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 2, 0.3, 0.3, 0.3, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 48, 1.2, 1.2, 1.2, 0.14);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 64, 1.4, 1.4, 1.4, 0.18);
        level.playSound(null, riftPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.8F, 1.25F);
        level.playSound(null, riftPos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 0.7F);

        Item pearlItem = BuiltInRegistries.ITEM.get(Thaumcraft.id("primordial_pearl"));
        if (pearlItem != null && pearlItem != net.minecraft.world.item.Items.AIR) {
            level.addFreshEntity(new ItemEntity(level, x, y, z, new ItemStack(pearlItem, 1)));
        }
        int seeds = 2 + level.getRandom().nextInt(3);
        level.addFreshEntity(new ItemEntity(level, x, y, z, new ItemStack(ModItems.VOID_SEED.get(), seeds)));
        player.displayClientMessage(Component.translatable("tc.causality_collapser.collapsed").withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumcraft.causality_collapser.1").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.thaumcraft.causality_collapser.2").withStyle(ChatFormatting.GRAY));
    }
}
