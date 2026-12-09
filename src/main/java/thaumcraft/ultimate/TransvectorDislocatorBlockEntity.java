package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;

public class TransvectorDislocatorBlockEntity extends TcBlockEntity {
    public static final int MAX_RANGE = 16;
    private @Nullable BlockPos linkedTarget = null;

    public TransvectorDislocatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRANSVECTOR_DISLOCATOR.get(), pos, state);
    }

    public @Nullable BlockPos getLinkedTarget() {
        return linkedTarget;
    }

    public boolean setLinkedTarget(BlockPos target) {
        if (target.equals(worldPosition) || !target.closerThan(worldPosition, MAX_RANGE + 0.5)) {
            return false;
        }
        linkedTarget = target.immutable();
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
        return true;
    }

    public boolean dislocate(ServerLevel level, Direction facing) {
        if (linkedTarget == null) {
            return false;
        }
        BlockPos frontPos = worldPosition.relative(facing);
        BlockPos targetPos = linkedTarget;
        if (frontPos.equals(targetPos) || frontPos.equals(worldPosition) || targetPos.equals(worldPosition)) {
            return false;
        }
        if (!targetPos.closerThan(worldPosition, MAX_RANGE + 0.5)) {
            return false;
        }
        if (!level.hasChunkAt(frontPos) || !level.hasChunkAt(targetPos)) {
            return false;
        }

        BlockState stateA = level.getBlockState(frontPos);
        BlockState stateB = level.getBlockState(targetPos);
        if (!canMove(level, frontPos, stateA) || !canMove(level, targetPos, stateB)) {
            return false;
        }
        if (stateA.isAir() && stateB.isAir()) {
            return false;
        }

        BlockEntity beA = level.getBlockEntity(frontPos);
        BlockEntity beB = level.getBlockEntity(targetPos);
        CompoundTag tagA = beA != null ? beA.saveCustomOnly(level.registryAccess()) : null;
        CompoundTag tagB = beB != null ? beB.saveCustomOnly(level.registryAccess()) : null;

        // Remove BlockEntities before replacing blocks so inventories/nodes never drop items or duplicate
        if (beA != null) {
            level.removeBlockEntity(frontPos);
        }
        if (beB != null) {
            level.removeBlockEntity(targetPos);
        }

        level.setBlock(frontPos, stateB, Block.UPDATE_ALL);
        level.setBlock(targetPos, stateA, Block.UPDATE_ALL);

        if (tagB != null) {
            BlockEntity placedB = level.getBlockEntity(frontPos);
            if (placedB != null) {
                placedB.loadCustomOnly(tagB, level.registryAccess());
                placedB.setChanged();
                if (placedB instanceof NodeBlockEntity node) {
                    node.sync();
                } else {
                    level.sendBlockUpdated(frontPos, stateB, stateB, Block.UPDATE_ALL);
                }
            }
        }
        if (tagA != null) {
            BlockEntity placedA = level.getBlockEntity(targetPos);
            if (placedA != null) {
                placedA.loadCustomOnly(tagA, level.registryAccess());
                placedA.setChanged();
                if (placedA instanceof NodeBlockEntity node) {
                    node.sync();
                } else {
                    level.sendBlockUpdated(targetPos, stateA, stateA, Block.UPDATE_ALL);
                }
            }
        }

        NodeZapPayload zap = new NodeZapPayload(
            frontPos.getX() + 0.5F, frontPos.getY() + 0.5F, frontPos.getZ() + 0.5F,
            targetPos.getX() + 0.5F, targetPos.getY() + 0.5F, targetPos.getZ() + 0.5F
        );
        ModNetwork.sendToNear(level, null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 32.0, zap);
        level.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.7F, 1.35F);
        level.playSound(null, targetPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.7F, 1.35F);
        return true;
    }

    private static boolean canMove(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return true;
        }
        if (state.getBlock() instanceof TransvectorDislocatorBlock) {
            return false;
        }
        return state.getDestroySpeed(level, pos) >= 0.0F;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        linkedTarget = input.read("linked_target", BlockPos.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (linkedTarget != null) {
            output.store("linked_target", BlockPos.CODEC, linkedTarget);
        }
    }
}
