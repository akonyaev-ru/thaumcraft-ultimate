package thaumcraft.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import thaumcraft.Thaumcraft;
import thaumcraft.item.ThaumonomiconItem;
import thaumcraft.research.ResearchCategories;
import thaumcraft.research.ResearchCategory;
import thaumcraft.research.ResearchManager;
import thaumcraft.research.ThaumonomiconKeys;

public record ThaumonomiconTabPayload(int handOrdinal, String category) implements CustomPacketPayload {
    public static final Type<ThaumonomiconTabPayload> TYPE = new Type<>(Thaumcraft.id("thaumonomicon_tab"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ThaumonomiconTabPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ThaumonomiconTabPayload::handOrdinal,
        ByteBufCodecs.STRING_UTF8, ThaumonomiconTabPayload::category,
        ThaumonomiconTabPayload::new
    );

    @Override
    public Type<ThaumonomiconTabPayload> type() {
        return TYPE;
    }

    public static void handle(ThaumonomiconTabPayload payload, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        InteractionHand preferred = payload.handOrdinal() == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stack = serverPlayer.getItemInHand(preferred);
        if (!(stack.getItem() instanceof ThaumonomiconItem)) {
            InteractionHand fallback = preferred == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            stack = serverPlayer.getItemInHand(fallback);
            if (!(stack.getItem() instanceof ThaumonomiconItem)) {
                return;
            }
        }
        ResearchCategory target = ResearchCategories.get(payload.category());
        if (target == null) {
            return;
        }
        if ("ELDRITCH".equals(target.key()) && !ResearchManager.isComplete(serverPlayer, "ELDRITCHMINOR")) {
            return;
        }
        if (target.unlockResearch() != null && !ResearchManager.isComplete(serverPlayer, target.unlockResearch())) {
            return;
        }
        ThaumonomiconKeys.CATEGORY.set(stack, target.key());
    }
}
