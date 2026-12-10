package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModSounds;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class DisintegrationFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ENTROPY, 25)
        .add(Aspect.FIRE, 15)
        .add(Aspect.EARTH, 15);

    public DisintegrationFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x9333EA;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return true;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "DISINTEGRATION" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        player.startUsingItem(player.getUsedItemHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUsingFocusTick(ItemStack wand, Player player, int count) {
        if (!(player.level() instanceof ServerLevel serverLevel) || count % 6 != 0) {
            return;
        }
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(10.0));

        // 1. Living targets along disintegration beam
        AABB box = new AABB(start, end).inflate(0.7);
        List<LivingEntity> mobs = serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
        for (LivingEntity target : mobs) {
            if (target.getBoundingBox().inflate(0.35).clip(start, end).isPresent()) {
                if (!consumeVis(wand, player)) {
                    player.stopUsingItem();
                    return;
                }
                target.hurt(serverLevel.damageSources().indirectMagic(player, player), 8.0F);
                sendBeam(serverLevel, start, target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
                serverLevel.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 12, 0.3, 0.4, 0.3, 0.04);
                serverLevel.playSound(null, target.blockPosition(), ModSounds.ZAP.get(), SoundSource.PLAYERS, 0.4F, 0.7F);
                return;
            }
        }

        // 2. 3x3 block disintegration along targeted face
        BlockHitResult hit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        if (!consumeVis(wand, player)) {
            player.stopUsingItem();
            return;
        }

        BlockPos center = hit.getBlockPos();
        Direction face = hit.getDirection();
        boolean brokenAny = false;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos p = switch (face.getAxis()) {
                    case Y -> center.offset(a, 0, b);
                    case X -> center.offset(0, a, b);
                    case Z -> center.offset(a, b, 0);
                };
                BlockState state = serverLevel.getBlockState(p);
                float hardness = state.getDestroySpeed(serverLevel, p);
                if (!state.isAir() && hardness >= 0.0F && hardness <= 15.0F && serverLevel.mayInteract(player, p)) {
                    serverLevel.destroyBlock(p, true, player);
                    brokenAny = true;
                }
            }
        }
        if (brokenAny) {
            sendBeam(serverLevel, start, hit.getLocation());
            serverLevel.sendParticles(ParticleTypes.WITCH, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 16, 0.8, 0.8, 0.8, 0.05);
            serverLevel.playSound(null, center, ModSounds.ZAP.get(), SoundSource.BLOCKS, 0.45F, 0.8F);
        }
    }

    private boolean consumeVis(ItemStack wand, Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        return wand.getItem() instanceof WandItem wandItem && wandItem.consumeAllVis(wand, player, COST, true, false);
    }

    private static void sendBeam(ServerLevel level, Vec3 from, Vec3 to) {
        NodeZapPayload zap = new NodeZapPayload(
            (float) from.x, (float) from.y, (float) from.z,
            (float) to.x, (float) to.y, (float) to.z
        );
        ModNetwork.sendToNear(level, null, from.x, from.y, from.z, 36.0, zap);
    }
}
