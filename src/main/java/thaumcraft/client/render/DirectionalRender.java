package thaumcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;

/**
 * Applies the matching 6-way block orientation transform around block center (0.5, 0.5, 0.5)
 * for BlockEntityRenderers whose default geometry assumes facing=UP.
 */
public final class DirectionalRender {
    private DirectionalRender() {
    }

    public static void applyFacing(PoseStack poseStack, Direction facing) {
        if (facing == Direction.UP) {
            return;
        }
        poseStack.translate(0.5F, 0.5F, 0.5F);
        switch (facing) {
            case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            case NORTH -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case SOUTH -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            }
            case EAST -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            }
            case WEST -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            }
            default -> {
            }
        }
        poseStack.translate(-0.5F, -0.5F, -0.5F);
    }
}
