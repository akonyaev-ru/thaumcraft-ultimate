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
    private static final ResourceLocation ELDRITCH_PORTAL = Thaumcraft.id("textures/misc/eldritch_portal.png");
    private static final ResourceLocation CULTIST_PORTAL = Thaumcraft.id("textures/misc/cultist_portal.png");
    private static final ResourceLocation RING = Thaumcraft.id("textures/item/lightningringv.png");
    private static final int LIGHT = 0xF000F0;

    public AuraAvatarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(AuraAvatarEntity entity) {
        return ELDRITCH_PORTAL;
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
            case 2 -> 0xD946EF;
            default -> 0xFFD447;
        };
        int portalTint = switch (phase) {
            case 1 -> 0x70E0FF;
            case 2 -> 0xFFFFFF;
            default -> 0xFFE866;
        };
        if (entity.hurtTime > 0) {
            auraColor = 0xFFFFFF;
            portalTint = 0xFFFFFF;
        }

        int portalFrame = ((int) (age * 0.5F)) & 15;
        float pu0 = portalFrame / 16.0F;
        float pu1 = (portalFrame + 1.0F) / 16.0F;

        int nodeFrame = ((int) (age * 0.75F)) & 31;
        float nu0 = nodeFrame / 32.0F;
        float nu1 = (nodeFrame + 1.0F) / 32.0F;

        int coreRow = switch (phase) {
            case 1 -> 7;  // STORM
            case 2 -> 9;  // ELDRITCH
            default -> 8; // TEMPORAL
        };
        float pulse = 1.0F + 0.06F * (float) Math.sin(age * 0.14F);
        ResourceLocation portalTex = phase == 1 ? ELDRITCH_PORTAL : CULTIST_PORTAL;

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.55F, 0.0F);

        // 1. Massive breathing Aura Rift (eldritch_portal / cultist_portal, no orbiting motes)
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.translucent(portalTex),
            pu0, pu1, 0.0F, 1.0F,
            2.9F * pulse, 0xF2000000 | portalTint, LIGHT
        );

        // 2. Soft inner Aura glow matching current phase
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.additive(NODES),
            nu0, nu1, 0.0F, 1.0F / 32.0F,
            2.6F * pulse, 0xB8000000 | auraColor, LIGHT
        );

        // 3. Colossal central Node Core inside the Rift
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.translucent(NODES),
            nu0, nu1, coreRow / 32.0F, (coreRow + 1.0F) / 32.0F,
            1.65F, 0xFFFFFFFF, LIGHT
        );

        // 4. Crackling storm discharge halo tightly framing the Rift core
        int rFrame = ((int) (age * 0.85F)) & 15;
        Billboards.submit(
            poseStack, buffers, camera,
            TcRenderTypes.additive(RING),
            rFrame / 16.0F, (rFrame + 1.0F) / 16.0F, 0.0F, 1.0F,
            2.15F, 0xDD000000 | auraColor, LIGHT
        );

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }
}
