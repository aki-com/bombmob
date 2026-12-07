package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BombBallItem extends Item {
    private static final String CHARGE = "BombPower";
    public BombBallItem() { super(new Item.Properties().stacksTo(1)); }
    public static int getCharge(ItemStack stack) { return stack.getOrCreateTag().getInt(CHARGE); }
    public static void addCharge(ItemStack stack, int amount) {
        stack.getOrCreateTag().putInt(CHARGE, Math.max(0, Math.min(100, getCharge(stack) + amount)));
    }
    public static ItemStack findInInventory(Player player) {
        for (ItemStack stack : player.getInventory().items) if (stack.getItem() instanceof BombBallItem) return stack;
        for (ItemStack stack : player.getInventory().offhand) if (stack.getItem() instanceof BombBallItem) return stack;
        return ItemStack.EMPTY;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (getCharge(stack) < 5) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            Vec3 start = player.getEyePosition();
            Vec3 end = start.add(player.getLookAngle().scale(32.0));
            BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 landing = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().add(0, 0.15, 0);
            if (hit.getType() == HitResult.Type.BLOCK && hit.getDirection() == Direction.UP)
                landing = hit.getLocation().add(0, 0.05, 0);
            player.teleportTo(landing.x, landing.y, landing.z);
            player.fallDistance = 0;
            addCharge(stack, -5);
            // Preserve the specified five point cost; the blast is harmless to its owner.
            level.explode(player, landing.x, landing.y, landing.z, 2.0F, Level.ExplosionInteraction.NONE);
            level.playSound(null, BlockPos.containing(landing), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
