package thaumcraft.ultimate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import thaumcraft.platform.StackKey;

public final class UltimateKeys {
    public record BlackHoleData(String blockId, int count, boolean active) {
        public static final BlackHoleData EMPTY = new BlackHoleData("", 0, false);
        public static final Codec<BlackHoleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("block").forGetter(BlackHoleData::blockId),
            Codec.INT.fieldOf("count").forGetter(BlackHoleData::count),
            Codec.BOOL.fieldOf("active").forGetter(BlackHoleData::active)
        ).apply(instance, BlackHoleData::new));
    }

    public static final StackKey<List<ItemStack>> POUCH_ITEMS = StackKey.register(
        "ichor_pouch_items",
        ItemStack.OPTIONAL_CODEC.listOf(),
        ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list())
    );

    public static final StackKey<BlackHoleData> BLACK_HOLE = StackKey.register(
        "black_hole_data",
        BlackHoleData.CODEC,
        ByteBufCodecs.fromCodec(BlackHoleData.CODEC)
    );

    public static final StackKey<GlobalPos> SKY_PEARL_TARGET = StackKey.register(
        "sky_pearl_target",
        GlobalPos.CODEC,
        GlobalPos.STREAM_CODEC
    );

    public static final StackKey<BlockPos> BINDER_SOURCE = StackKey.register(
        "transvector_binder_source",
        BlockPos.CODEC,
        BlockPos.STREAM_CODEC
    );

    public static final StackKey<String> SYRINGE_ENTITY = StackKey.register(
        "th_syringe_entity",
        Codec.STRING,
        ByteBufCodecs.STRING_UTF8
    );

    public static final StackKey<CompoundTag> CONTAINED_MOB = StackKey.register(
        "th_contained_mob",
        CompoundTag.CODEC,
        ByteBufCodecs.COMPOUND_TAG
    );

    public static final StackKey<GlobalPos> INVENTARIUM_TARGET = StackKey.register(
        "am_inventarium_target",
        GlobalPos.CODEC,
        GlobalPos.STREAM_CODEC
    );

    public static final StackKey<GlobalPos> ESSENTIA_VAULT_TARGET = StackKey.register(
        "ult_essentia_vault_target",
        GlobalPos.CODEC,
        GlobalPos.STREAM_CODEC
    );

    public static final StackKey<String> LEDGER_ASPECT = StackKey.register(
        "ult_ledger_aspect",
        Codec.STRING,
        ByteBufCodecs.STRING_UTF8
    );

    public static final StackKey<Integer> SEEKER_MODE = StackKey.register(
        "ult_seeker_mode",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<List<GlobalPos>> RIFT_WAYPOINTS = StackKey.register(
        "ult_rift_waypoints",
        GlobalPos.CODEC.listOf(),
        GlobalPos.STREAM_CODEC.apply(ByteBufCodecs.list())
    );

    public static final StackKey<Integer> RIFT_INDEX = StackKey.register(
        "ult_rift_index",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<String> ARCHITECT_BLOCK = StackKey.register(
        "ult_architect_block",
        Codec.STRING,
        ByteBufCodecs.STRING_UTF8
    );

    public static final StackKey<Integer> ARCHITECT_SIZE = StackKey.register(
        "ult_architect_size",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<Integer> GRIMOIRE_INDEX = StackKey.register(
        "ult_grimoire_index",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public record GauntletSpell(int medium, int modifier, int effect) {
        public static final GauntletSpell DEFAULT = new GauntletSpell(0, 0, 0);
        public static final Codec<GauntletSpell> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("medium").forGetter(GauntletSpell::medium),
            Codec.INT.fieldOf("modifier").forGetter(GauntletSpell::modifier),
            Codec.INT.fieldOf("effect").forGetter(GauntletSpell::effect)
        ).apply(instance, GauntletSpell::new));
    }

    public static final StackKey<GauntletSpell> GAUNTLET_SPELL = StackKey.register(
        "tc6_gauntlet_spell",
        GauntletSpell.CODEC,
        ByteBufCodecs.fromCodec(GauntletSpell.CODEC)
    );

    public static final StackKey<Integer> GRAPPLE_MODE = StackKey.register(
        "tc6_grapple_mode",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<Integer> RIFT_CAPTURED = StackKey.register(
        "tc6_rift_captured",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<Integer> IMPULSE_LENS = StackKey.register(
        "tc6_impulse_lens",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<Integer> CELESTIAL_NOTE_TYPE = StackKey.register(
        "tc6_celestial_note_type",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    public static final StackKey<Integer> ARCHMAGE_SEAL = StackKey.register(
        "archmage_seal",
        Codec.INT,
        ByteBufCodecs.VAR_INT
    );

    private UltimateKeys() {
    }

    public static void init() {
    }
}
