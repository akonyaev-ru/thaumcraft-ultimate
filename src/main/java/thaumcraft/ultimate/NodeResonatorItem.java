package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeModifier;
import thaumcraft.node.NodeType;

/**
 * Node Resonator: diagnostic & harmonization tuning fork for Aura Nodes.
 * RMB on any Aura Node prints full localized diagnostics (primary/hybrid types, modifier,
 * aspects current/base, Prism safety status).
 * Shift+RMB triggers a Harmonization Pulse restoring 25% of the node's base Vis (30s cooldown).
 */
public class NodeResonatorItem extends Item {
    public NodeResonatorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.getBlockEntity(pos) instanceof NodeBlockEntity node) {
            if (level instanceof ServerLevel serverLevel) {
                if (player.isShiftKeyDown()) {
                    if (player.getCooldowns().isOnCooldown(this)) {
                        return InteractionResult.CONSUME;
                    }
                    AspectList base = node.getAspectsBase();
                    AspectList cur = node.getAspects();
                    int restored = 0;
                    for (Aspect a : base.getAspects()) {
                        int max = base.getAmount(a);
                        int have = cur.getAmount(a);
                        if (have < max) {
                            int add = Math.min(max - have, Math.max(1, max / 4));
                            node.addToContainer(a, add);
                            restored += add;
                        }
                    }
                    node.sync();
                    serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 24, 0.5, 0.5, 0.5, 0.06);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);
                    player.displayClientMessage(Component.translatable("tc.node_resonator.harmonized", restored).withStyle(ChatFormatting.AQUA), true);
                    player.getCooldowns().addCooldown(this, 600);
                } else {
                    NodeType primary = node.getNodeType();
                    NodeType secondary = node.getSecondaryNodeType();
                    NodeModifier mod = node.getNodeModifier();
                    MutableComponent header = Component.translatable("nodetype." + primary.name() + ".name").withStyle(ChatFormatting.GOLD);
                    if (secondary != null) {
                        header.append(Component.literal(" + ").withStyle(ChatFormatting.GRAY))
                            .append(Component.translatable("nodetype." + secondary.name() + ".name").withStyle(ChatFormatting.LIGHT_PURPLE));
                    }
                    if (mod != null) {
                        header.append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                            .append(Component.translatable("nodemod." + mod.name() + ".name").withStyle(ChatFormatting.AQUA))
                            .append(Component.literal(")").withStyle(ChatFormatting.GRAY));
                    }
                    MutableComponent aspectsLine = Component.empty();
                    List<Aspect> list = node.getAspectsBase().getAspects();
                    for (int i = 0; i < list.size(); i++) {
                        Aspect a = list.get(i);
                        if (i > 0) {
                            aspectsLine.append(", ");
                        }
                        aspectsLine.append(a.getName() + " " + node.getAspects().getAmount(a) + "/" + node.getAspectsBase().getAmount(a));
                    }
                    Component prismTag = Component.translatable(
                        node.isPrismProtected(serverLevel) ? "tc.node_resonator.prism_yes" : "tc.node_resonator.prism_no"
                    );
                    player.sendSystemMessage(Component.translatable("tc.node_resonator.info", header, prismTag));
                    player.sendSystemMessage(Component.translatable("tc.node_resonator.aspects", aspectsLine).withStyle(ChatFormatting.GRAY));
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.25F);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useOn(context);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.node_resonator.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
