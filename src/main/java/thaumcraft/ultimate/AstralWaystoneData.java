package thaumcraft.ultimate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import thaumcraft.platform.Teleport;
import thaumcraft.registry.ModBlocks;

/**
 * World-persistent registry of all placed Astral Waystones across all dimensions.
 */
public final class AstralWaystoneData extends SavedData {
    private static final String DATA_NAME = "thaumcraft_astral_waystones";

    public record Entry(String name, GlobalPos pos) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(Entry::name),
            GlobalPos.CODEC.fieldOf("pos").forGetter(Entry::pos)
        ).apply(instance, Entry::new));
    }

    public static final Codec<AstralWaystoneData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Entry.CODEC.listOf().fieldOf("entries").forGetter(d -> d.entries),
        Codec.INT.optionalFieldOf("counter", 0).forGetter(d -> d.counter)
    ).apply(instance, AstralWaystoneData::new));

    public static final SavedData.Factory<AstralWaystoneData> TYPE = new SavedData.Factory<>(
        AstralWaystoneData::new,
        (tag, lookup) -> CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow()
    );

    private final List<Entry> entries;
    private int counter;

    public AstralWaystoneData() {
        this.entries = new ArrayList<>();
        this.counter = 0;
    }

    private AstralWaystoneData(List<Entry> entries, int counter) {
        this.entries = new ArrayList<>(entries);
        this.counter = counter;
    }

    public static AstralWaystoneData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE, DATA_NAME);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        tag.merge((CompoundTag) CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow());
        return tag;
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }

    public List<Entry> others(GlobalPos self) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) {
            if (!e.pos().equals(self)) {
                out.add(e);
            }
        }
        return out;
    }

    public @Nullable Entry find(GlobalPos pos) {
        for (Entry e : entries) {
            if (e.pos().equals(pos)) {
                return e;
            }
        }
        return null;
    }

    public Entry register(GlobalPos pos, @Nullable String customName) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).pos().equals(pos)) {
                String name = (customName != null && !customName.isBlank()) ? customName : entries.get(i).name();
                Entry updated = new Entry(name, pos);
                entries.set(i, updated);
                setDirty();
                return updated;
            }
        }
        counter++;
        String name = (customName != null && !customName.isBlank()) ? customName : ("#" + counter);
        Entry added = new Entry(name, pos);
        entries.add(added);
        setDirty();
        return added;
    }

    public void remove(GlobalPos pos) {
        if (entries.removeIf(e -> e.pos().equals(pos))) {
            setDirty();
        }
    }

    public static Component formatDimension(ResourceKey<Level> dim) {
        if (dim.equals(Level.OVERWORLD)) {
            return Component.translatable("tc.astral_waystone.dim.overworld");
        }
        if (dim.equals(Level.NETHER)) {
            return Component.translatable("tc.astral_waystone.dim.nether");
        }
        if (dim.equals(Level.END)) {
            return Component.translatable("tc.astral_waystone.dim.end");
        }
        if (dim.equals(PocketPlaneData.DIMENSION)) {
            return Component.translatable("tc.astral_waystone.dim.pocket_plane");
        }
        return Component.literal(dim.location().getPath());
    }

    public static boolean teleportTo(ServerPlayer player, Entry target) {
        ServerLevel destLevel = player.server.getLevel(target.pos().dimension());
        if (destLevel == null) {
            player.displayClientMessage(Component.translatable("tc.astral_waystone.missing").withStyle(ChatFormatting.RED), true);
            return false;
        }
        BlockPos p = target.pos().pos();
        if (!destLevel.getBlockState(p).is(ModBlocks.ASTRAL_WAYSTONE.get())) {
            get(player.server).remove(target.pos());
            player.displayClientMessage(Component.translatable("tc.astral_waystone.missing").withStyle(ChatFormatting.RED), true);
            return false;
        }

        // Find safe landing spot right next to or above the Waystone
        BlockPos landing = findSafeLanding(destLevel, p);
        Vec3 dest = new Vec3(landing.getX() + 0.5, landing.getY() + 0.1, landing.getZ() + 0.5);

        ServerLevel srcLevel = player.serverLevel();
        srcLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.4, 0.7, 0.4, 0.08);
        if (destLevel == srcLevel) {
            player.teleportTo(dest.x, dest.y, dest.z);
        } else {
            Teleport.to(player, destLevel, dest, player.getYRot(), player.getXRot());
        }
        player.resetFallDistance();
        destLevel.sendParticles(ParticleTypes.END_ROD, dest.x, dest.y + 1.0, dest.z, 26, 0.45, 0.75, 0.45, 0.05);
        destLevel.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y + 1.0, dest.z, 24, 0.45, 0.75, 0.45, 0.12);
        destLevel.playSound(null, landing, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.15F);
        destLevel.playSound(null, landing, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
        player.displayClientMessage(
            Component.translatable("tc.astral_waystone.teleported", target.name(), formatDimension(target.pos().dimension()))
                .withStyle(ChatFormatting.AQUA),
            true
        );
        return true;
    }

    private static BlockPos findSafeLanding(ServerLevel level, BlockPos waystone) {
        BlockPos[] candidates = {
            waystone.south(), waystone.north(), waystone.east(), waystone.west(), waystone.above()
        };
        for (BlockPos cand : candidates) {
            if (level.getBlockState(cand).getCollisionShape(level, cand).isEmpty()
                && level.getBlockState(cand.above()).getCollisionShape(level, cand.above()).isEmpty()) {
                return cand;
            }
        }
        return waystone.above();
    }
}
