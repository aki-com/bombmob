package com.example.examplemod;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;

/** A reusable level selector; use it on an arrow in the offhand to coat the next shot. */
public class BlastPotionItem extends Item {
    public static int getLevel(Player player) { return Math.max(1, Math.min(5, player.getPersistentData().getInt("BombBlastLevel"))); }
    public BlastPotionItem() { super(new Item.Properties().stacksTo(1)); }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }
    @Override public int getUseDuration(ItemStack stack) { return 32; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if (!level.isClientSide) {
            int n=stack.getOrCreateTag().getInt("Level");
            stack.getOrCreateTag().putInt("Level", n % 5 + 1);
            player.getPersistentData().putInt("BombBlastLevel", n % 5 + 1);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("爆風レベル " + (n % 5 + 1)), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
