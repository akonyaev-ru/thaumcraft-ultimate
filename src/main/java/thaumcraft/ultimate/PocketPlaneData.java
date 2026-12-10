package thaumcraft.ultimate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import thaumcraft.Thaumcraft;
import thaumcraft.platform.Teleport;
import thaumcraft.registry.ModBlocks;

/**
 * Persistent data & sanctuary generator for the personal Pocket Plane dimension (thaumcraft:pocket_plane).
 * Each player receives their own peaceful floating 21x21 Arcane Stone & Silverwood island
 * (spaced 512 blocks apart) with zero hostile mob spawning and automatic void-fall rescue.
 */
public final class PocketPlaneData extends SavedData {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, Thaumcraft.id("pocket_plane"));
    private static final String DATA_NAME = "thaumcraft_pocket_plane";
    private static final int ISLAND_Y = 64;
    private static final int ISLAND_SPACING = 512;

    public record PlayerPocket(int slotIndex, BlockPos homePos, Optional<GlobalPos> returnPos, boolean generated) {
        public static final Codec<PlayerPocket> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("slot").forGetter(PlayerPocket::slotIndex),
            BlockPos.CODEC.fieldOf("home").forGetter(PlayerPocket::homePos),
            GlobalPos.CODEC.optionalFieldOf("return_pos").forGetter(PlayerPocket::returnPos),
            Codec.BOOL.optionalFieldOf("generated", false).forGetter(PlayerPocket::generated)
        ).apply(instance, PlayerPocket::new));
    }

    public static final Codec<PocketPlaneData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.unboundedMap(Codec.STRING, PlayerPocket.CODEC).fieldOf("players").forGetter(d -> d.players),
        Codec.INT.optionalFieldOf("next_slot", 0).forGetter(d -> d.nextSlot)
    ).apply(instance, PocketPlaneData::new));

    public static final SavedData.Factory<PocketPlaneData> TYPE = new SavedData.Factory<>(
        PocketPlaneData::new,
        (tag, lookup) -> CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow()
    );

    private final Map<String, PlayerPocket> players;
    private int nextSlot;

    public PocketPlaneData() {
        this.players = new HashMap<>();
        this.nextSlot = 0;
    }

    private PocketPlaneData(Map<String, PlayerPocket> players, int nextSlot) {
        this.players = new HashMap<>(players);
        this.nextSlot = nextSlot;
    }

    public static PocketPlaneData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE, DATA_NAME);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        tag.merge((CompoundTag) CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow());
        return tag;
    }

    public PlayerPocket getOrCreate(UUID playerId) {
        String key = playerId.toString();
        PlayerPocket existing = players.get(key);
        if (existing != null) {
            return existing;
        }
        int slot = nextSlot++;
        BlockPos defaultHome = new BlockPos(slot * ISLAND_SPACING, ISLAND_Y + 1, 3);
        PlayerPocket created = new PlayerPocket(slot, defaultHome, Optional.empty(), false);
        players.put(key, created);
        setDirty();
        return created;
    }

    public void setCustomHome(UUID playerId, BlockPos newHome) {
        PlayerPocket p = getOrCreate(playerId);
        players.put(playerId.toString(), new PlayerPocket(p.slotIndex(), newHome.immutable(), p.returnPos(), p.generated()));
        setDirty();
    }

    public BlockPos getHomePos(UUID playerId) {
        return getOrCreate(playerId).homePos();
    }

    public boolean enterPocketPlane(ServerPlayer player) {
        ServerLevel pocketLevel = player.server.getLevel(DIMENSION);
        if (pocketLevel == null) {
            player.displayClientMessage(Component.translatable("tc.pocket_plane.unavailable").withStyle(ChatFormatting.RED), true);
            return false;
        }
        PlayerPocket p = getOrCreate(player.getUUID());
        BlockPos islandCenter = new BlockPos(p.slotIndex() * ISLAND_SPACING, ISLAND_Y, 0);
        boolean generated = p.generated();
        if (!generated) {
            generateSanctuaryIsland(pocketLevel, islandCenter);
            generated = true;
        }

        GlobalPos returnFrom = GlobalPos.of(player.serverLevel().dimension(), player.blockPosition().immutable());
        players.put(player.getUUID().toString(), new PlayerPocket(p.slotIndex(), p.homePos(), Optional.of(returnFrom), generated));
        setDirty();

        ServerLevel srcLevel = player.serverLevel();
        srcLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 26, 0.45, 0.75, 0.45, 0.08);
        BlockPos destPos = p.homePos();
        Vec3 dest = new Vec3(destPos.getX() + 0.5, destPos.getY() + 0.1, destPos.getZ() + 0.5);
        Teleport.to(player, pocketLevel, dest, 180.0F, 0.0F);
        player.resetFallDistance();
        pocketLevel.sendParticles(ParticleTypes.END_ROD, dest.x, dest.y + 1.0, dest.z, 28, 0.5, 0.8, 0.5, 0.05);
        pocketLevel.playSound(null, destPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.95F, 1.25F);
        pocketLevel.playSound(null, destPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75F, 1.1F);
        player.displayClientMessage(Component.translatable("tc.pocket_plane.entered").withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    public boolean leavePocketPlane(ServerPlayer player) {
        PlayerPocket p = getOrCreate(player.getUUID());
        ServerLevel destLevel = player.server.overworld();
        BlockPos destPos = destLevel.getSharedSpawnPos();

        if (p.returnPos().isPresent()) {
            GlobalPos ret = p.returnPos().get();
            ServerLevel candidate = player.server.getLevel(ret.dimension());
            if (candidate != null && !ret.dimension().equals(DIMENSION)) {
                destLevel = candidate;
                destPos = ret.pos();
            }
        }

        ServerLevel srcLevel = player.serverLevel();
        srcLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.4, 0.7, 0.4, 0.08);
        Vec3 dest = new Vec3(destPos.getX() + 0.5, destPos.getY() + 0.2, destPos.getZ() + 0.5);
        Teleport.to(player, destLevel, dest, player.getYRot(), player.getXRot());
        player.resetFallDistance();
        destLevel.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y + 1.0, dest.z, 26, 0.45, 0.75, 0.45, 0.12);
        destLevel.playSound(null, destPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.15F);
        player.displayClientMessage(Component.translatable("tc.pocket_plane.left").withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return true;
    }

    /**
     * Generates a serene 21x21 floating Arcane Sanctuary island with tapered stone underside,
     * Silverwood inlays, Amethyst compass accents, corner lantern pillars, and central Pocket Anchor.
     */
    private static void generateSanctuaryIsland(ServerLevel level, BlockPos center) {
        BlockState arcaneStone = ModBlocks.ARCANE_STONE.get().defaultBlockState();
        BlockState arcaneBricks = ModBlocks.ARCANE_STONE_BRICKS.get().defaultBlockState();
        BlockState silverwoodPlanks = ModBlocks.SILVERWOOD_PLANKS.get().defaultBlockState();
        BlockState silverwoodLog = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState();
        BlockState arcaneSlab = ModBlocks.ARCANE_STONE_SLAB.get().defaultBlockState();
        BlockState amethyst = Blocks.AMETHYST_BLOCK.defaultBlockState();
        BlockState nitor = ModBlocks.NITOR_LIGHT.get().defaultBlockState();

        int radius = 10;
        // 1. Main circular-octagonal 21x21 platform (y = 0) + sculpted tapered underside (y = -1..-3)
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > radius + 0.35) {
                    continue;
                }
                BlockPos top = center.offset(dx, 0, dz);
                BlockState surface;
                if (dist > radius - 1.1) {
                    surface = arcaneBricks;
                } else if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    surface = (dx == 0 && dz == 0) ? amethyst : arcaneBricks;
                } else if (dx == 0 || dz == 0) {
                    surface = Math.abs(dx) == 5 || Math.abs(dz) == 5 ? amethyst : silverwoodPlanks;
                } else if (Math.abs(dx) == Math.abs(dz) && Math.abs(dx) <= 6) {
                    surface = arcaneBricks;
                } else {
                    surface = ((dx + dz) & 1) == 0 ? arcaneStone : arcaneBricks;
                }
                level.setBlock(top, surface, Block.UPDATE_ALL);

                // Tapered floating island underside
                if (dist <= radius - 1.2) {
                    level.setBlock(center.offset(dx, -1, dz), arcaneStone, Block.UPDATE_ALL);
                }
                if (dist <= radius - 3.5) {
                    level.setBlock(center.offset(dx, -2, dz), arcaneBricks, Block.UPDATE_ALL);
                }
                if (dist <= radius - 6.2) {
                    level.setBlock(center.offset(dx, -3, dz), arcaneStone, Block.UPDATE_ALL);
                }
            }
        }

        // 2. Four Silverwood lantern pillars at cardinal-diagonal corners with glowing Nitor crowns
        int[][] pillars = {{-6, -6}, {6, -6}, {-6, 6}, {6, 6}};
        for (int[] p : pillars) {
            BlockPos base = center.offset(p[0], 1, p[1]);
            level.setBlock(base, arcaneBricks, Block.UPDATE_ALL);
            level.setBlock(base.above(1), silverwoodLog, Block.UPDATE_ALL);
            level.setBlock(base.above(2), silverwoodLog, Block.UPDATE_ALL);
            level.setBlock(base.above(3), arcaneSlab, Block.UPDATE_ALL);
            level.setBlock(base.above(4), nitor, Block.UPDATE_ALL);
        }

        // 3. Low perimeter edge markers at N/S/E/W
        for (BlockPos edge : new BlockPos[]{
            center.offset(0, 1, -9), center.offset(0, 1, 9),
            center.offset(-9, 1, 0), center.offset(9, 1, 0)
        }) {
            level.setBlock(edge, arcaneSlab, Block.UPDATE_ALL);
        }

        // 4. Central Pocket Plane Anchor right at center+1
        level.setBlock(center.above(), ModBlocks.POCKET_PLANE_ANCHOR.get().defaultBlockState(), Block.UPDATE_ALL);
    }
}
