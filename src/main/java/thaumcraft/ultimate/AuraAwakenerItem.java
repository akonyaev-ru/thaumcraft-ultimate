package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeModifier;
import thaumcraft.node.NodeType;
import thaumcraft.registry.EldritchEntities;
import thaumcraft.registry.ModBlocks;

public class AuraAwakenerItem extends Item {
    public AuraAwakenerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(ModBlocks.AURA_NODE.get()) || !(level.getBlockEntity(pos) instanceof NodeBlockEntity node)) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("tc.aura_awakener.need_node").withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        boolean isHybrid = node.getSecondaryNodeType() != null && node.getSecondaryNodeType() != node.getNodeType();
        boolean isEligible = isHybrid || node.getNodeType() != NodeType.NORMAL || node.getNodeModifier() == NodeModifier.BRIGHT;
        if (!isEligible) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("tc.aura_awakener.too_weak").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (level instanceof ServerLevel serverLevel) {
            level.removeBlock(pos, false);

            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
            if (bolt != null) {
                bolt.moveTo(Vec3.atBottomCenterOf(pos));
                bolt.setVisualOnly(true);
                serverLevel.addFreshEntity(bolt);
            }

            AuraAvatarEntity boss = EldritchEntities.AURA_AVATAR.get().create(serverLevel);
            if (boss != null) {
                boss.moveTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0F, 0.0F);
                boss.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
                boss.setFromHybrid(isHybrid);
                boss.setSpawnTimer(40);
                boss.restrictTo(pos, 36);
                serverLevel.addFreshEntity(boss);
            }

            if (!player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            serverLevel.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.4F, 0.85F);

            Component msg = Component.translatable(isHybrid ? "tc.aura_awakener.summoned_hybrid" : "tc.aura_awakener.summoned")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
            for (Player near : serverLevel.getEntitiesOfClass(Player.class, new AABB(pos).inflate(48.0))) {
                near.sendSystemMessage(msg);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.aura_awakener.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
