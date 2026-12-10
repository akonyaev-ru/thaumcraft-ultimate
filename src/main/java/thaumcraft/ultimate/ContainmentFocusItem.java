package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.entity.boss.ThaumcraftBoss;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class ContainmentFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ORDER, 30)
        .add(Aspect.ENTROPY, 30)
        .add(Aspect.AIR, 20);

    public ContainmentFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xC084FC;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return false;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "CONTAINMENT" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        CompoundTag stored = UltimateKeys.CONTAINED_MOB.get(wand);
        if (stored != null && !stored.isEmpty()) {
            // Release contained mob at targeted block face or 3 blocks ahead
            Vec3 start = player.getEyePosition();
            Vec3 end = start.add(player.getLookAngle().scale(8.0));
            BlockHitResult blockHit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            Vec3 spawnVec = blockHit.getType() == HitResult.Type.BLOCK
                ? Vec3.atBottomCenterOf(blockHit.getBlockPos().relative(blockHit.getDirection()))
                : start.add(player.getLookAngle().scale(3.0));

            CompoundTag copy = stored.copy();
            copy.remove("UUID");
            Entity restored = EntityType.loadEntityRecursive(copy, serverLevel, entity -> {
                entity.moveTo(spawnVec.x, spawnVec.y, spawnVec.z, player.getYRot(), 0.0F);
                return entity;
            });
            if (restored != null && serverLevel.addFreshEntity(restored)) {
                UltimateKeys.CONTAINED_MOB.remove(wand);
                serverLevel.sendParticles(ParticleTypes.PORTAL, spawnVec.x, spawnVec.y + 0.6, spawnVec.z, 20, 0.4, 0.5, 0.4, 0.12);
                serverLevel.playSound(null, BlockPos.containing(spawnVec), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.3F);
                player.displayClientMessage(
                    Component.translatable("tc.focus_containment.released", restored.getType().getDescription()).withStyle(ChatFormatting.AQUA),
                    true
                );
                return InteractionResult.CONSUME;
            }
            return InteractionResult.FAIL;
        }

        // Capture a living non-boss entity along view ray
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(8.0));
        AABB box = new AABB(start, end).inflate(0.8);
        List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
            LivingEntity.class,
            box,
            e -> e != player && !(e instanceof Player) && !(e instanceof ThaumcraftBoss) && e.isAlive() && e.getMaxHealth() <= 150.0F
        );
        LivingEntity target = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : candidates) {
            if (e.getBoundingBox().inflate(0.4).clip(start, end).isPresent()) {
                double d = e.distanceToSqr(player);
                if (d < bestDist) {
                    bestDist = d;
                    target = e;
                }
            }
        }
        if (target == null) {
            player.displayClientMessage(Component.translatable("tc.focus_containment.no_target").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.PASS;
        }
        if (!player.getAbilities().instabuild && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false))) {
            return InteractionResult.FAIL;
        }

        CompoundTag tag = new CompoundTag();
        if (!target.save(tag)) {
            return InteractionResult.FAIL;
        }
        UltimateKeys.CONTAINED_MOB.set(wand, tag);
        Component name = target.getType().getDescription();
        serverLevel.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 22, 0.4, 0.5, 0.4, 0.08);
        serverLevel.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.35F);
        target.discard();
        player.displayClientMessage(Component.translatable("tc.focus_containment.captured", name).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return InteractionResult.CONSUME;
    }
}
