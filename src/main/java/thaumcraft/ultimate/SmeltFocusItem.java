package thaumcraft.ultimate;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class SmeltFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.FIRE, 40)
        .add(Aspect.ENTROPY, 20);
    private static final ResourceLocation ORNAMENT = Thaumcraft.id("textures/item/focus_smelt_orn.png");

    public SmeltFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xFF5500;
    }

    @Override
    public ResourceLocation getOrnamentTexture(ItemStack focus) {
        return ORNAMENT;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return true;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "SMELT" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        player.startUsingItem(player.getUsedItemHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUsingFocusTick(ItemStack wand, Player player, int count) {
        if (!(player.level() instanceof ServerLevel serverLevel) || count % 8 != 0) {
            return;
        }
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(7.0));

        // 1. Check living target along beam
        AABB box = new AABB(start, end).inflate(0.75);
        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
        for (LivingEntity target : entities) {
            if (target.getBoundingBox().inflate(0.35).clip(start, end).isPresent()) {
                if (!consumeVis(wand, player)) {
                    player.stopUsingItem();
                    return;
                }
                target.igniteForSeconds(6.0F);
                target.hurt(serverLevel.damageSources().onFire(), 6.0F);
                serverLevel.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 14, 0.35, 0.45, 0.35, 0.05);
                serverLevel.playSound(null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.65F, 1.1F);
                return;
            }
        }

        // 2. Otherwise smelt the targeted block in-world
        BlockHitResult hit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = serverLevel.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(serverLevel, pos) < 0.0F) {
            return;
        }

        ItemStack blockStack = new ItemStack(state.getBlock().asItem());
        if (blockStack.isEmpty()) {
            return;
        }
        SingleRecipeInput input = new SingleRecipeInput(blockStack);
        Optional<RecipeHolder<SmeltingRecipe>> recipe = serverLevel.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, serverLevel);
        if (recipe.isEmpty()) {
            return;
        }
        ItemStack result = recipe.get().value().assemble(input, serverLevel.registryAccess());
        if (result.isEmpty()) {
            return;
        }
        if (!consumeVis(wand, player)) {
            player.stopUsingItem();
            return;
        }

        if (result.getItem() instanceof BlockItem blockItem) {
            serverLevel.setBlock(pos, blockItem.getBlock().defaultBlockState(), Block.UPDATE_ALL);
        } else {
            serverLevel.removeBlock(pos, false);
            Block.popResource(serverLevel, pos, result.copy());
            int xp = Math.max(1, Math.round(recipe.get().value().getExperience()));
            ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), xp);
        }
        serverLevel.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16, 0.35, 0.35, 0.35, 0.04);
        serverLevel.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.02);
        serverLevel.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.65F, 1.2F);
    }

    private boolean consumeVis(ItemStack wand, Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        return wand.getItem() instanceof WandItem wandItem && wandItem.consumeAllVis(wand, player, COST, true, false);
    }
}
