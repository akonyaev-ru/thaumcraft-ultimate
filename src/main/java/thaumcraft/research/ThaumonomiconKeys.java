package thaumcraft.research;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import thaumcraft.platform.StackKey;

public final class ThaumonomiconKeys {
    public static final StackKey<String> CATEGORY = StackKey.register("book_category", Codec.STRING, ByteBufCodecs.STRING_UTF8);

    private ThaumonomiconKeys() {
    }

    public static void init() {
    }
}
