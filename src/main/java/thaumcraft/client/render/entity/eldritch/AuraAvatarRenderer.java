package thaumcraft.client.render.entity.eldritch;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import thaumcraft.Thaumcraft;
import thaumcraft.client.platform.Billboards;
import thaumcraft.client.platform.TcRenderTypes;
import thaumcraft.ultimate.AuraAvatarEntity;

public final class AuraAvatarRenderer extends EntityRenderer<AuraAvatarEntity> {
    private static final ResourceLocation TEXTURE = Thaumcraft.id("textures/entity/aura_avatar.png");
    private static final int FRAMES = 16;
    private static final int PHASES = 3;
    private static final int LIGHT = 0xF000F0;

    public AuraAvatarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(AuraAvatarEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(AuraAvatarEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        if (entity.getHealth() <= 0.0F) {
            return;
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        float age = entity.tickCount + partialTick;
        int row = Math.max(0, Math.min(PHASES - 1, entity.getPhase() - 1));
        int frame = ((int) (age * (row == 2 ? 0.85F : 0.60F))) % FRAMES;

        float u0 = frame / (float) FRAMES;
        float u1 = (frame + 1.0F) / FRAMES;
        float v0 = row / (float) PHASES;
        float v1 = (row + 1.0F) / PHASES;

        float pulse = 1.0F + 0.04F * (float) Math.sin(age * 0.14F);
        int tint = entity.hurtTime > 0 ? 0xFFFFB0B0 : 0xFFFFFFFF;

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.65F, 0.0F);
        Billboards.submit(
            poseStack,
            buffers,
            camera,
            TcRenderTypes.translucent(TEXTURE),
            u0,
            u1,
            v0,
            v1,
            3.35F * pulse,
            tint,
            LIGHT
        );
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }
}
