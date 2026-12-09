package thaumcraft.ultimate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModSounds;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class ShadowbeamFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ORDER, 25)
        .add(Aspect.ENTROPY, 25)
        .add(Aspect.AIR, 15);
    private static final ResourceLocation ORNAMENT = Thaumcraft.id("textures/item/focus_shadowbeam_orn.png");

    public ShadowbeamFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x6B21A8;
    }

    @Override
    public ResourceLocation getOrnamentTexture(ItemStack focus) {
        return ORNAMENT;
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
        return "SHADOWBEAM" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        player.startUsingItem(player.getUsedItemHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUsingFocusTick(ItemStack wand, Player player, int count) {
        if (!(player.level() instanceof ServerLevel serverLevel) || count % 4 != 0) {
            return;
        }
        if (!player.getAbilities().instabuild && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false))) {
            player.stopUsingItem();
            return;
        }

        Vec3 start = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        Set<Integer> hitIds = new HashSet<>();

        for (int bounce = 0; bounce < 3; bounce++) {
            Vec3 end = start.add(dir.scale(16.0));
            BlockHitResult blockHit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 actualEnd = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : end;

            AABB box = new AABB(start, actualEnd).inflate(0.75);
            List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
            for (LivingEntity target : entities) {
                if (hitIds.add(target.getId()) && target.getBoundingBox().inflate(0.4).clip(start, actualEnd).isPresent()) {
                    target.hurt(serverLevel.damageSources().indirectMagic(player, player), 10.0F);
                }
            }

            NodeZapPayload beam = new NodeZapPayload(
                (float) start.x, (float) start.y, (float) start.z,
                (float) actualEnd.x, (float) actualEnd.y, (float) actualEnd.z
            );
            ModNetwork.sendToNear(serverLevel, null, start.x, start.y, start.z, 36.0, beam);

            if (blockHit.getType() != HitResult.Type.BLOCK) {
                break;
            }
            Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
            dir = dir.subtract(normal.scale(2.0 * dir.dot(normal))).normalize();
            start = actualEnd.add(dir.scale(0.15));
        }

        serverLevel.playSound(null, player.blockPosition(), ModSounds.ZAP.get(), SoundSource.PLAYERS, 0.35F, 0.75F);
    }
}
