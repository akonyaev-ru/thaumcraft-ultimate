package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.Comparator;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.eldritch.EldritchBlockEntity;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.registry.ModBlocks;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;
import thaumcraft.wand.focus.FocusItem;

/**
 * Focus: Node & Relic Seeker (Набалдашник «Искатель Узлов и Реликвий»).
 * - Shift+RMB cycles filter mode: Aura Nodes -> Eldritch Obelisks & Dungeons -> Rare Ores.
 * - RMB scans up to 48 blocks (20 blocks for rare ores), draws glowing guiding particle beams
 *   directly toward the nearest targets, and reports exact distance, direction, and node details.
 */
public class NodeSeekerFocusItem extends FocusItem {
    public static final int MODE_NODES = 0;
    public static final int MODE_DUNGEONS = 1;
    public static final int MODE_ORES = 2;

    private static final AspectList COST = new AspectList()
        .add(Aspect.AIR, 15)
        .add(Aspect.ORDER, 15);

    public NodeSeekerFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xF7D154;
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
        return "NODESEEKER" + super.getSortingHelper(focus);
    }

    private record TargetHit(BlockPos pos, double dist, Component detail) {}

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack focusStack = Wands.getFocusItem(wand);
        int mode = UltimateKeys.SEEKER_MODE.getOrDefault(focusStack, MODE_NODES);

        if (player.isShiftKeyDown()) {
            int nextMode = (mode + 1) % 3;
            UltimateKeys.SEEKER_MODE.set(focusStack, nextMode);
            Wands.setFocus(wand, focusStack);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.7F, 1.3F);
            player.displayClientMessage(
                Component.translatable("tc.focus_node_seeker.mode_changed", modeName(nextMode)).withStyle(ChatFormatting.GOLD),
                true
            );
            return InteractionResult.SUCCESS;
        }

        if (player.getCooldowns().isOnCooldown(wand.getItem())) {
            return InteractionResult.PASS;
        }
        if (!player.getAbilities().instabuild
            && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false))) {
            return InteractionResult.PASS;
        }

        BlockPos origin = player.blockPosition();
        List<TargetHit> found = switch (mode) {
            case MODE_NODES -> scanNodes(serverLevel, origin, 48);
            case MODE_DUNGEONS -> scanDungeons(serverLevel, origin, 48);
            default -> scanRareOres(serverLevel, origin, 20);
        };

        found.sort(Comparator.comparingDouble(TargetHit::dist));
        player.getCooldowns().addCooldown(wand.getItem(), 20);

        if (found.isEmpty()) {
            serverLevel.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5F, 0.7F);
            player.displayClientMessage(
                Component.translatable("tc.focus_node_seeker.none", modeName(mode)).withStyle(ChatFormatting.GRAY),
                true
            );
            return InteractionResult.SUCCESS;
        }

        serverLevel.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.85F, 1.35F);
        int showCount = Math.min(3, found.size());
        Vec3 eye = player.getEyePosition().add(0.0, -0.25, 0.0);

        for (int i = 0; i < showCount; i++) {
            TargetHit target = found.get(i);
            Vec3 dst = Vec3.atCenterOf(target.pos());
            // Guiding ray from player toward target (visible through caves & walls near player)
            double rayLen = Math.min(target.dist(), 14.0);
            Vec3 dir = dst.subtract(eye).normalize();
            int steps = (int) Math.max(8, rayLen * 2.2);
            for (int s = 2; s <= steps; s++) {
                Vec3 p = eye.add(dir.scale(rayLen * s / steps));
                serverLevel.sendParticles(
                    i == 0 ? ParticleTypes.END_ROD : ParticleTypes.ENCHANT,
                    p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0
                );
            }
            // Beacon highlight at target
            serverLevel.sendParticles(ParticleTypes.END_ROD, dst.x, dst.y + 0.3, dst.z, 14, 0.35, 0.85, 0.35, 0.02);
            String compass = compassDirection(origin, target.pos());
            int dy = target.pos().getY() - origin.getY();
            String vert = dy > 2 ? (" +" + dy + "y") : (dy < -2 ? (" " + dy + "y") : "");
            Component msg = Component.translatable(
                "tc.focus_node_seeker.found_entry",
                target.detail(),
                (int) Math.round(target.dist()),
                compass + vert
            ).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.AQUA);
            if (i == 0) {
                player.displayClientMessage(msg, true);
            }
            player.sendSystemMessage(msg);
        }
        return InteractionResult.SUCCESS;
    }

    private static List<TargetHit> scanNodes(ServerLevel level, BlockPos origin, int range) {
        List<TargetHit> hits = new ArrayList<>();
        int rangeSq = range * range;
        int minCx = (origin.getX() - range) >> 4;
        int maxCx = (origin.getX() + range) >> 4;
        int minCz = (origin.getZ() - range) >> 4;
        int maxCz = (origin.getZ() + range) >> 4;

        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof NodeBlockEntity node) {
                        BlockPos pos = node.getBlockPos();
                        double dSq = pos.distSqr(origin);
                        if (dSq <= rangeSq) {
                            String typeStr = node.getNodeType().name();
                            if (node.getSecondaryNodeType() != null) {
                                typeStr = typeStr + "+" + node.getSecondaryNodeType().name();
                            }
                            int vis = node.getAspectsBase().visSize();
                            Component detail = Component.translatable("tc.focus_node_seeker.node_label", typeStr, vis);
                            hits.add(new TargetHit(pos, Math.sqrt(dSq), detail));
                        }
                    }
                }
            }
        }
        return hits;
    }

    private static List<TargetHit> scanDungeons(ServerLevel level, BlockPos origin, int range) {
        List<TargetHit> hits = new ArrayList<>();
        int rangeSq = range * range;
        int minCx = (origin.getX() - range) >> 4;
        int maxCx = (origin.getX() + range) >> 4;
        int minCz = (origin.getZ() - range) >> 4;
        int maxCz = (origin.getZ() + range) >> 4;

        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos pos = be.getBlockPos();
                    double dSq = pos.distSqr(origin);
                    if (dSq > rangeSq) {
                        continue;
                    }
                    if (be instanceof EldritchBlockEntity) {
                        hits.add(new TargetHit(pos, Math.sqrt(dSq), Component.translatable("tc.focus_node_seeker.obelisk_label")));
                    } else if (be instanceof SpawnerBlockEntity) {
                        hits.add(new TargetHit(pos, Math.sqrt(dSq), Component.translatable("tc.focus_node_seeker.spawner_label")));
                    }
                }
            }
        }
        return hits;
    }

    private static List<TargetHit> scanRareOres(ServerLevel level, BlockPos origin, int range) {
        List<TargetHit> hits = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -range; dy <= range; dy++) {
            int y = origin.getY() + dy;
            if (y < level.getMinBuildHeight() || y > level.getMaxBuildHeight()) {
                continue;
            }
            for (int dx = -range; dx <= range; dx++) {
                for (int dz = -range; dz <= range; dz++) {
                    cursor.set(origin.getX() + dx, y, origin.getZ() + dz);
                    BlockState st = level.getBlockState(cursor);
                    if (isRareOre(st)) {
                        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (d <= range) {
                            hits.add(new TargetHit(cursor.immutable(), d, st.getBlock().getName()));
                        }
                    }
                }
            }
        }
        return hits;
    }

    private static boolean isRareOre(BlockState state) {
        return state.is(Blocks.DIAMOND_ORE)
            || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)
            || state.is(Blocks.ANCIENT_DEBRIS)
            || state.is(Blocks.EMERALD_ORE)
            || state.is(Blocks.DEEPSLATE_EMERALD_ORE)
            || state.is(ModBlocks.CINNABAR_ORE.get())
            || state.is(ModBlocks.AMBER_ORE.get());
    }

    private static Component modeName(int mode) {
        return switch (mode) {
            case MODE_NODES -> Component.translatable("tc.focus_node_seeker.mode.nodes");
            case MODE_DUNGEONS -> Component.translatable("tc.focus_node_seeker.mode.dungeons");
            default -> Component.translatable("tc.focus_node_seeker.mode.ores");
        };
    }

    private static String compassDirection(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dz = to.getZ() - from.getZ();
        if (dx == 0 && dz == 0) {
            return "•";
        }
        double angle = Math.toDegrees(Math.atan2(dz, dx));
        // East=0, South=90, West=180/-180, North=-90
        String[] dirs = {"E", "SE", "S", "SW", "W", "NW", "N", "NE"};
        int idx = (int) Math.floor(((angle + 22.5 + 360.0) % 360.0) / 45.0) % 8;
        return dirs[idx];
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = UltimateKeys.SEEKER_MODE.getOrDefault(stack, MODE_NODES);
        tooltip.add(Component.translatable("tc.focus_node_seeker.mode_changed", modeName(mode)).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tc.focus_node_seeker.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
