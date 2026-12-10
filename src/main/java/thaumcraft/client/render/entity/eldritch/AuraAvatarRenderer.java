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
    private static final ResourceLocation NODES = Thaumcraft.id("textures/misc/nodes.png");
    private static final ResourceLocation VORTEX = Thaumcraft.id("textures/misc/vortex.png");
    private static final ResourceLocation RING = Thaumcraft.id("textures/item/lightningringv.png");
    private static final ResourceLocation WISP = Thaumcraft.id("textures/misc/wisp.png");
    private static final int LIGHT = 0xF000F0;

    public AuraAvatarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(AuraAvatarEntity entity) {
        return NODES;
    }

    @Override
    public void render(AuraAvatarEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        if (entity.getHealth() <= 0.0F) {
            return;
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        float age = entity.tickCount + partialTick;
        int phase = entity.getPhase();

        int auraColor = switch (phase) {
            case 1 -> 0x4CE8FF;
            case 2 -> 0xC060FF;
            default -> 0xFFD447;
        };
        int secondaryColor = switch (phase) {
            case 1 -> 0xA855F7;
            case 2 -> 0xFF7B3B;
            default -> 0x4CE8FF;
        };
        if (entity.hurtTime > 0) {
            auraColor = 0xFFFFFF;
        }

        int nodeFrame = ((int) (age * 0.75F)) & 31;
        float nu0 = nodeFrame / 32.0F;
        float nu1 = (nodeFrame + 1.0F) / 32.0F;

        int coreRow = switch (phase) {
            case 1 -> 7;  // STORM
            case 2 -> 9;  // ELDRITCH
            default -> 8; // TEMPORAL
        };
        float pulse = 1.0F + 0.08F * (float) Math.sin(age * 0.16F);

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.55F, 0.0F);

        // 1. Huge pulsing outer Aura halo (nodes.png row 0)
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.additive(NODES),
            nu0, nu1, 0.0F, 1.0F / 32.0F,
            3.0F * pulse, 0xCC000000 | auraColor, LIGHT
        );

        // 2. Swirling arcane vortex layer
        int vFrame = ((int) (age * 0.5F)) & 15;
        float vu0 = (vFrame % 4) / 4.0F;
        float vu1 = (vFrame % 4 + 1.0F) / 4.0F;
        float vv0 = (vFrame / 4) / 4.0F;
        float vv1 = (vFrame / 4 + 1.0F) / 4.0F;
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.additive(VORTEX),
            vu0, vu1, vv0, vv1,
            2.35F * pulse, 0xB0000000 | secondaryColor, LIGHT
        );

        // 3. Colossal animated Node Core (nodes.png coreRow)
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.translucent(NODES),
            nu0, nu1, coreRow / 32.0F, (coreRow + 1.0F) / 32.0F,
            1.85F, 0xFFFFFFFF, LIGHT
        );

        // 4. Crackling storm lightning ring
        int rFrame = ((int) (age * 0.85F)) & 15;
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.additive(RING),
            rFrame / 16.0F, (rFrame + 1.0F) / 16.0F, 0.0F, 1.0F,
            2.45F, 0xEE000000 | auraColor, LIGHT
        );

        // 5. Three orbiting primal aura motes
        int wFrame = ((int) age) & 15;
        float wu0 = (wFrame % 4) / 4.0F;
        float wu1 = (wFrame % 4 + 0.99F) / 4.0F;
        float wv0 = (wFrame / 4) / 4.0F;
        float wv1 = (wFrame / 4 + 0.99F) / 4.0F;
        int[] moteColors = {0x4CE8FF, 0xFFD447, 0xC060FF};
        for (int i = 0; i < 3; i++) {
            double a = age * (0.07 + phase * 0.025) + i * (Math.PI * 2.0 / 3.0);
            float ox = (float) Math.cos(a) * 1.65F;
            float oy = (float) Math.sin(a * 2.0) * 0.45F;
            float oz = (float) Math.sin(a) * 1.65F;
            poseStack.pushPose();
            poseStack.translate(ox, oy, oz);
            Billboards.submit(
                poseStack, buffers, camera,
                TcRenderTypes.additive(WISP),
                wu0, wu1, wv0, wv1,
                0.75F, 0xFF000000 | moteColors[i], LIGHT
            );
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }
}
