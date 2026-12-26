package thaumcraft.research;

import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;

public final class ResearchClientHooks {
    private static Runnable bookOpener = () -> {
    };
    private static BiConsumer<InteractionHand, String> handBookOpener = (hand, category) -> bookOpener.run();

    private ResearchClientHooks() {
    }

    public static void setBookOpener(Runnable opener) {
        bookOpener = opener;
    }

    public static void setHandBookOpener(BiConsumer<InteractionHand, String> opener) {
        handBookOpener = opener;
    }

    public static void openBook() {
        bookOpener.run();
    }

    public static void openBook(InteractionHand hand, @Nullable String category) {
        handBookOpener.accept(hand, category);
    }
}
