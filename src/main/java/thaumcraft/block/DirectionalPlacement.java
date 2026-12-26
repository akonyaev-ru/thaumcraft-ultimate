package thaumcraft.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Shared 6-way orientation helper for Thaumcraft tables, workbenches, and magical stations.
 * - Normal placement on floor: facing UP (classic look, full backward compatibility).
 * - Placement on wall or ceiling: working face points outward from the clicked surface.
 * - Shift + placement: working face points directly toward the player (like Piston/Observer),
 *   making it effortless to embed workbenches flush into wall niches.
 */
public final class DirectionalPlacement {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    private DirectionalPlacement() {
    }

    public static Direction placementFacing(BlockPlaceContext context) {
        if (context.isSecondaryUseActive()) {
            return context.getNearestLookingDirection().getOpposite();
        }
        return context.getClickedFace();
    }

    public static BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public static BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public static VoxelShape[] sixWayShapes(VoxelShape upShape) {
        VoxelShape[] out = new VoxelShape[6];
        for (Direction dir : Direction.values()) {
            out[dir.get3DDataValue()] = rotateShapeFromUp(upShape, dir);
        }
        return out;
    }

    public static VoxelShape shapeFor(VoxelShape[] shapes, BlockState state) {
        return shapes[state.getValue(FACING).get3DDataValue()];
    }

    private static VoxelShape rotateShapeFromUp(VoxelShape upShape, Direction dir) {
        if (dir == Direction.UP) {
            return upShape;
        }
        VoxelShape[] acc = new VoxelShape[]{Shapes.empty()};
        upShape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double x1, y1, z1, x2, y2, z2;
            switch (dir) {
                case DOWN -> {
                    x1 = minX;      x2 = maxX;
                    y1 = 1.0 - maxY; y2 = 1.0 - minY;
                    z1 = 1.0 - maxZ; z2 = 1.0 - minZ;
                }
                case NORTH -> {
                    x1 = minX;      x2 = maxX;
                    y1 = minZ;      y2 = maxZ;
                    z1 = 1.0 - maxY; z2 = 1.0 - minY;
                }
                case SOUTH -> {
                    x1 = 1.0 - maxX; x2 = 1.0 - minX;
                    y1 = minZ;      y2 = maxZ;
                    z1 = minY;      z2 = maxY;
                }
                case EAST -> {
                    x1 = minY;      x2 = maxY;
                    y1 = minZ;      y2 = maxZ;
                    z1 = minX;      z2 = maxX;
                }
                case WEST -> {
                    x1 = 1.0 - maxY; x2 = 1.0 - minY;
                    y1 = minZ;      y2 = maxZ;
                    z1 = 1.0 - maxX; z2 = 1.0 - minX;
                }
                default -> {
                    x1 = minX; x2 = maxX;
                    y1 = minY; y2 = maxY;
                    z1 = minZ; z2 = maxZ;
                }
            }
            acc[0] = Shapes.or(acc[0], Shapes.box(
                Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)
            ));
        });
        return acc[0];
    }
}
