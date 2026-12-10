package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.item.NodeJarItem;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

/**
 * Focus: Node Capture (Набалдашник: Захват Узла).
 * Instantly jars any Aura Node (single or hybrid) directly into a Node in a Jar WITHOUT
 * degrading its modifier (Bright stays Bright, Normal stays Normal) and preserving both
 * primary and secondary hybrid types plus full base Vis capacity.
 */
public class NodeJarFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.AIR, 60)
        .add(Aspect.EARTH, 60)
        .add(Aspect.FIRE, 60)
        .add(Aspect.WATER, 60)
        .add(Aspect.ORDER, 60)
        .add(Aspect.ENTROPY, 60);

    public NodeJarFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x5CE6E6;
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
        return "NODE_JAR" + super.getSortingHelper(focus);
    }

    private @Nullable BlockPos findTargetedNode(ServerLevel level, Player player, @Nullable HitResult hit) {
        if (hit instanceof BlockHitResult bhr && level.getBlockEntity(bhr.getBlockPos()) instanceof NodeBlockEntity) {
            return bhr.getBlockPos();
        }
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(6.5));
        BlockHitResult ray = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (ray.getType() == HitResult.Type.BLOCK && level.getBlockEntity(ray.getBlockPos()) instanceof NodeBlockEntity) {
            return ray.getBlockPos();
        }
        for (double dist = 0.5; dist <= 6.5; dist += 0.35) {
            BlockPos stepPos = BlockPos.containing(start.add(look.scale(dist)));
            if (level.getBlockEntity(stepPos) instanceof NodeBlockEntity) {
                return stepPos;
            }
        }
        return null;
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos nodePos = findTargetedNode(serverLevel, player, hit);
        if (nodePos == null || !(serverLevel.getBlockEntity(nodePos) instanceof NodeBlockEntity node)) {
            player.displayClientMessage(Component.translatable("tc.focus_node_jar.no_node").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.PASS;
        }
        if (!player.getAbilities().instabuild
            && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false))) {
            player.displayClientMessage(Component.translatable("tc.focus_node_jar.no_vis").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }

        AspectList storedAspects = node.getAspectsBase().size() > 0 ? node.getAspectsBase() : node.getAspects();
        ItemStack jar = NodeJarItem.create(
            storedAspects,
            node.getNodeType(),
            node.getSecondaryNodeType(),
            node.getNodeModifier(),
            node.getId()
        );
        serverLevel.removeBlock(nodePos, false);

        if (!player.getInventory().add(jar)) {
            player.drop(jar, false);
        }
        serverLevel.sendParticles(
            ParticleTypes.END_ROD,
            nodePos.getX() + 0.5,
            nodePos.getY() + 0.5,
            nodePos.getZ() + 0.5,
            28,
            0.4,
            0.4,
            0.4,
            0.07
        );
        serverLevel.playSound(null, nodePos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.45F);
        player.displayClientMessage(Component.translatable("tc.focus_node_jar.captured").withStyle(ChatFormatting.AQUA), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.focus_node_jar.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
