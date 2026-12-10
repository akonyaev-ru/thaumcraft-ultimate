package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Automagy Mending Font: passively repairs worn armor and held items of players within 5 blocks,
 * and instantly fully repairs any held damaged item on Right-Click for 1 XP level.
 */
public class MendingFontBlockEntity extends TcBlockEntity {
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private int ticks;

    public MendingFontBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MENDING_FONT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MendingFontBlockEntity font) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        font.ticks++;
        if (font.ticks % 40 != 0) {
            return;
        }
        boolean repairedAny = false;
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, new AABB(pos).inflate(5.0), Player::isAlive)) {
            for (EquipmentSlot slot : SLOTS) {
                ItemStack s = player.getItemBySlot(slot);
                if (!s.isEmpty() && s.isDamageableItem() && s.isDamaged()) {
                    s.setDamageValue(Math.max(0, s.getDamageValue() - 2));
                    repairedAny = true;
                }
            }
        }
        if (repairedAny) {
            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 8, 0.35, 0.35, 0.35, 0.05);
        }
    }
}
