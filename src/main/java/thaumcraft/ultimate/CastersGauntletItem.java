package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;
import thaumcraft.wand.WandItem;

/**
 * Thaumcraft 6 Caster's Gauntlet (Перчатка Заклинателя) with Modular Spell Crafting!
 * 96 unique spell combinations (4 Delivery Media x 4 Modifiers x 6 Elemental Effects):
 * - Medium (Shift+RMB in air): 0=Bolt, 1=Projectile Burst, 2=Lingering Cloud, 3=Nova Wave
 * - Modifier (RMB on Focal Manipulator or Shift+RMB on any block): 0=Standard, 1=Split x3, 2=Empowered, 3=Chain Bounce
 * - Effect (Shift+RMB on Focal Manipulator, OR hold an Elemental Shard in offhand + Shift+RMB):
 *     0=Fire, 1=Frost, 2=Flux/Lightning, 3=Heal, 4=Curse, 5=Rift Implosion
 * Draws modest primal Vis from any Wand in inventory (free in creative).
 */
public class CastersGauntletItem extends Item {
    public static final int MED_BOLT = 0;
    public static final int MED_BURST = 1;
    public static final int MED_CLOUD = 2;
    public static final int MED_NOVA = 3;

    public static final int MOD_BASE = 0;
    public static final int MOD_SPLIT = 1;
    public static final int MOD_EMPOWER = 2;
    public static final int MOD_CHAIN = 3;

    public static final int EFF_FIRE = 0;
    public static final int EFF_FROST = 1;
    public static final int EFF_SHOCK = 2;
    public static final int EFF_HEAL = 3;
    public static final int EFF_CURSE = 4;
    public static final int EFF_RIFT = 5;

    public CastersGauntletItem(Properties properties) {
        super(properties);
    }

    private static UltimateKeys.GauntletSpell getSpell(ItemStack stack) {
        return UltimateKeys.GAUNTLET_SPELL.getOrDefault(stack, UltimateKeys.GauntletSpell.DEFAULT);
    }

    private static int detectOffhandShardEffect(Player player) {
        ItemStack off = player.getOffhandItem();
        if (off.is(ModItems.FIRE_SHARD.get())) return EFF_FIRE;
        if (off.is(ModItems.WATER_SHARD.get())) return EFF_FROST;
        if (off.is(ModItems.AIR_SHARD.get())) return EFF_SHOCK;
        if (off.is(ModItems.ORDER_SHARD.get())) return EFF_HEAL;
        if (off.is(ModItems.ENTROPY_SHARD.get())) return EFF_CURSE;
        if (off.is(ModItems.EARTH_SHARD.get()) || off.is(ModItems.BALANCED_SHARD.get())) return EFF_RIFT;
        return -1;
    }

    private static void announceFormula(Player player, UltimateKeys.GauntletSpell s) {
        Component msg = Component.translatable(
            "tc.gauntlet.formula",
            Component.translatable("tc.gauntlet.medium." + s.medium()),
            Component.translatable("tc.gauntlet.mod." + s.modifier()),
            Component.translatable("tc.gauntlet.effect." + s.effect())
        ).withStyle(ChatFormatting.GOLD);
        player.displayClientMessage(msg, true);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        UltimateKeys.GauntletSpell cur = getSpell(stack);

        boolean isManipulator = level.getBlockState(pos).is(ModBlocks.FOCAL_MANIPULATOR.get());
        if (isManipulator) {
            if (!level.isClientSide()) {
                UltimateKeys.GauntletSpell next = player.isShiftKeyDown()
                    ? new UltimateKeys.GauntletSpell(cur.medium(), cur.modifier(), (cur.effect() + 1) % 6)
                    : new UltimateKeys.GauntletSpell(cur.medium(), (cur.modifier() + 1) % 4, cur.effect());
                UltimateKeys.GAUNTLET_SPELL.set(stack, next);
                announceFormula(player, next);
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.7F, 1.35F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int shardEff = detectOffhandShardEffect(player);
                UltimateKeys.GauntletSpell next = shardEff >= 0
                    ? new UltimateKeys.GauntletSpell(cur.medium(), cur.modifier(), shardEff)
                    : new UltimateKeys.GauntletSpell(cur.medium(), (cur.modifier() + 1) % 4, cur.effect());
                UltimateKeys.GAUNTLET_SPELL.set(stack, next);
                announceFormula(player, next);
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 1.25F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        UltimateKeys.GauntletSpell spell = getSpell(stack);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int shardEff = detectOffhandShardEffect(player);
                UltimateKeys.GauntletSpell next = shardEff >= 0
                    ? new UltimateKeys.GauntletSpell(spell.medium(), spell.modifier(), shardEff)
                    : new UltimateKeys.GauntletSpell((spell.medium() + 1) % 4, spell.modifier(), spell.effect());
                UltimateKeys.GAUNTLET_SPELL.set(stack, next);
                announceFormula(player, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 1.4F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!consumeVis(player, spell)) {
                player.displayClientMessage(Component.translatable("tc.gauntlet.novis").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
            castSpell(serverLevel, player, spell);
            int cd = spell.medium() == MED_NOVA || spell.medium() == MED_CLOUD ? 20 : 10;
            player.getCooldowns().addCooldown(this, cd);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static Aspect aspectForEffect(int effect) {
        return switch (effect) {
            case EFF_FIRE -> Aspect.FIRE;
            case EFF_FROST -> Aspect.WATER;
            case EFF_SHOCK -> Aspect.AIR;
            case EFF_HEAL -> Aspect.ORDER;
            case EFF_CURSE -> Aspect.ENTROPY;
            default -> Aspect.EARTH;
        };
    }

    private static int colorForEffect(int effect) {
        return switch (effect) {
            case EFF_FIRE -> 0xFF5A18;
            case EFF_FROST -> 0x70E8FF;
            case EFF_SHOCK -> 0xFFE866;
            case EFF_HEAL -> 0x55FF88;
            case EFF_CURSE -> 0x8A2BE2;
            default -> 0xC030FF;
        };
    }

    private static ParticleOptions particleForEffect(int effect) {
        return switch (effect) {
            case EFF_FIRE -> ParticleTypes.FLAME;
            case EFF_FROST -> ParticleTypes.SNOWFLAKE;
            case EFF_SHOCK -> ParticleTypes.ELECTRIC_SPARK;
            case EFF_HEAL -> ParticleTypes.HEART;
            case EFF_CURSE -> ParticleTypes.WITCH;
            default -> ParticleTypes.REVERSE_PORTAL;
        };
    }

    private static boolean consumeVis(Player player, UltimateKeys.GauntletSpell spell) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        int baseCost = spell.modifier() == MOD_BASE ? 200 : 350;
        if (spell.medium() == MED_CLOUD || spell.medium() == MED_NOVA) {
            baseCost += 150;
        }
        AspectList cost = new AspectList().add(aspectForEffect(spell.effect()), baseCost);
        // Check any wand in inventory
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.getItem() instanceof WandItem wand && wand.consumeAllVis(s, player, cost, true, true)) {
                return true;
            }
        }
        // Fallback: if wearing full Ultimate Ichor Armor (passive infinite aura conduit), allow casting directly!
        int ultPieces = 0;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof UltimateIchorArmorItem) {
                ultPieces++;
            }
        }
        return ultPieces >= 4;
    }

    private static void castSpell(ServerLevel level, Player player, UltimateKeys.GauntletSpell spell) {
        float powerMult = spell.modifier() == MOD_EMPOWER ? 1.65F : 1.0F;
        double radiusMult = spell.modifier() == MOD_EMPOWER ? 1.4 : 1.0;

        if (spell.medium() == MED_NOVA) {
            double r = 6.0 * radiusMult;
            spawnRing(level, player.position().add(0.0, 0.9, 0.0), r, particleForEffect(spell.effect()));
            if (spell.effect() == EFF_HEAL) {
                player.heal(6.0F * powerMult);
            }
            AABB box = player.getBoundingBox().inflate(r, 3.5, r);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                applyEffectToEntity(level, player, target, spell.effect(), 10.0F * powerMult, player.position());
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, 1.0F);
            return;
        }

        // Aimed media: Bolt, Burst, or Cloud — Split x3 fires a 3-way horizontal fan!
        Vec3 eye = player.getEyePosition();
        Vec3 forward = player.getLookAngle();
        List<Vec3> dirs = new ArrayList<>();
        dirs.add(forward);
        if (spell.modifier() == MOD_SPLIT) {
            dirs.add(forward.yRot((float) Math.toRadians(12.0)));
            dirs.add(forward.yRot((float) Math.toRadians(-12.0)));
        }

        for (Vec3 dir : dirs) {
            double range = spell.medium() == MED_BOLT ? 36.0 : 40.0;
            Vec3 end = eye.add(dir.scale(range));
            AABB search = player.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.2);
            EntityHitResult eHit = ProjectileUtil.getEntityHitResult(
                level, player, eye, end, search,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator()
            );
            HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 hitPos;
            LivingEntity directTarget = null;
            double bDist = bHit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : eye.distanceToSqr(bHit.getLocation());
            if (eHit != null && eye.distanceToSqr(eHit.getLocation()) < bDist && eHit.getEntity() instanceof LivingEntity living) {
                hitPos = eHit.getLocation();
                directTarget = living;
            } else if (bHit.getType() != HitResult.Type.MISS) {
                hitPos = bHit.getLocation();
            } else {
                hitPos = end;
            }

            // Render beam / bolt particles
            Vec3 start = eye.add(dir.scale(0.6)).add(0.0, -0.15, 0.0);
            if (spell.medium() == MED_BOLT) {
                ModNetwork.sendToNear(
                    level, null, hitPos.x, hitPos.y, hitPos.z, 48.0,
                    new NodeZapPayload((float) start.x, (float) start.y, (float) start.z, (float) hitPos.x, (float) hitPos.y, (float) hitPos.z)
                );
            }
            int steps = Math.max(8, (int) (start.distanceTo(hitPos) * 2.2));
            ParticleOptions part = particleForEffect(spell.effect());
            for (int i = 0; i <= steps; i += 2) {
                Vec3 p = start.lerp(hitPos, i / (double) steps);
                level.sendParticles(part, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.01);
            }

            float baseDmg = (spell.medium() == MED_BOLT ? 11.0F : 9.0F) * powerMult;
            if (spell.medium() == MED_CLOUD) {
                double cr = 4.5 * radiusMult;
                spawnRing(level, hitPos.add(0.0, 0.3, 0.0), cr, part);
                level.sendParticles(part, hitPos.x, hitPos.y + 0.5, hitPos.z, 28, cr * 0.45, 0.6, cr * 0.45, 0.03);
                AABB area = new AABB(hitPos.x - cr, hitPos.y - 2.0, hitPos.z - cr, hitPos.x + cr, hitPos.y + 3.0, hitPos.z + cr);
                for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
                    if (mob == player && spell.effect() != EFF_HEAL) continue;
                    applyEffectToEntity(level, player, mob, spell.effect(), baseDmg, hitPos);
                }
            } else {
                if (directTarget != null) {
                    applyEffectToEntity(level, player, directTarget, spell.effect(), baseDmg, hitPos);
                    if (spell.modifier() == MOD_CHAIN) {
                        chainBounce(level, player, directTarget, spell.effect(), baseDmg * 0.8F);
                    }
                }
                final LivingEntity hitTarget = directTarget;
                if (spell.medium() == MED_BURST || spell.effect() == EFF_RIFT) {
                    double br = (spell.effect() == EFF_RIFT ? 4.2 : 3.0) * radiusMult;
                    level.sendParticles(part, hitPos.x, hitPos.y, hitPos.z, 22, br * 0.3, 0.4, br * 0.3, 0.08);
                    AABB area = new AABB(hitPos.x - br, hitPos.y - 2.0, hitPos.z - br, hitPos.x + br, hitPos.y + 2.5, hitPos.z + br);
                    for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e != hitTarget && e.isAlive())) {
                        applyEffectToEntity(level, player, mob, spell.effect(), baseDmg * 0.75F, hitPos);
                    }
                }
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.85F, 1.15F);
    }

    private static void chainBounce(ServerLevel level, Player player, LivingEntity first, int effect, float dmg) {
        Set<Integer> hit = new HashSet<>();
        hit.add(first.getId());
        LivingEntity prev = first;
        for (int bounce = 0; bounce < 3; bounce++) {
            AABB area = prev.getBoundingBox().inflate(7.5);
            LivingEntity curPrev = prev;
            List<Monster> near = level.getEntitiesOfClass(Monster.class, area, m -> m.isAlive() && !hit.contains(m.getId()));
            if (near.isEmpty()) {
                break;
            }
            near.sort(Comparator.comparingDouble(m -> m.distanceToSqr(curPrev)));
            Monster next = near.get(0);
            hit.add(next.getId());
            ModNetwork.sendToNear(
                level, null, next.getX(), next.getY() + 1.0, next.getZ(), 48.0,
                new NodeZapPayload((float) prev.getX(), (float) (prev.getY() + 1.0), (float) prev.getZ(),
                    (float) next.getX(), (float) (next.getY() + 1.0), (float) next.getZ())
            );
            applyEffectToEntity(level, player, next, effect, dmg, next.position());
            prev = next;
        }
    }

    private static void applyEffectToEntity(ServerLevel level, Player caster, LivingEntity target, int effect, float amount, Vec3 center) {
        switch (effect) {
            case EFF_FIRE -> {
                target.igniteForSeconds(6);
                target.hurt(level.damageSources().indirectMagic(caster, caster), amount);
            }
            case EFF_FROST -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 80, target.getTicksFrozen() + 100));
                target.hurt(level.damageSources().freeze(), amount);
            }
            case EFF_SHOCK -> {
                target.hurt(level.damageSources().indirectMagic(caster, caster), amount * 1.15F);
                level.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.35F, 1.5F);
            }
            case EFF_HEAL -> {
                if (target.getType().is(EntityTypeTags.UNDEAD)) {
                    target.hurt(level.damageSources().indirectMagic(caster, caster), amount * 1.35F);
                } else {
                    target.heal(amount * 0.7F);
                    level.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + 1.2, target.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
                }
            }
            case EFF_CURSE -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
                target.hurt(level.damageSources().indirectMagic(caster, caster), amount);
            }
            default -> {
                // Rift Implosion: pulls enemies into center and deals high void damage
                Vec3 pull = center.subtract(target.position());
                if (pull.lengthSqr() > 0.05) {
                    target.setDeltaMovement(pull.normalize().scale(0.85).add(0.0, 0.2, 0.0));
                    target.hurtMarked = true;
                }
                target.hurt(level.damageSources().indirectMagic(caster, caster), amount * 1.2F);
            }
        }
    }

    private static void spawnRing(ServerLevel level, Vec3 center, double radius, ParticleOptions particle) {
        int pts = 28;
        for (int i = 0; i < pts; i++) {
            double ang = (Math.PI * 2.0 * i) / pts;
            level.sendParticles(particle, center.x + Math.cos(ang) * radius, center.y, center.z + Math.sin(ang) * radius, 1, 0, 0.05, 0, 0.01);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        UltimateKeys.GauntletSpell s = getSpell(stack);
        tooltip.add(Component.translatable(
            "tc.gauntlet.formula",
            Component.translatable("tc.gauntlet.medium." + s.medium()),
            Component.translatable("tc.gauntlet.mod." + s.modifier()),
            Component.translatable("tc.gauntlet.effect." + s.effect())
        ).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.casters_gauntlet.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.thaumcraft.casters_gauntlet.2").withStyle(ChatFormatting.GRAY));
    }
}
