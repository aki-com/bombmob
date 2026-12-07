package com.example.examplemod;

import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BlastArrowItem extends ArrowItem {
    public BlastArrowItem() { super(new Item.Properties()); }
    @Override public net.minecraft.world.entity.projectile.AbstractArrow createArrow(Level level, ItemStack stack, net.minecraft.world.entity.LivingEntity shooter) {
        var arrow = super.createArrow(level, stack, shooter);
        int levelValue = shooter instanceof Player p ? BlastPotionItem.getLevel(p) : 1;
        arrow.getPersistentData().putInt("BombBlastLevel", levelValue);
        return arrow;
    }
    public static class Events {
        @SubscribeEvent public void impact(ProjectileImpactEvent event) {
            if (!(event.getProjectile() instanceof Arrow arrow) || !arrow.getPersistentData().contains("BombBlastLevel")) return;
            if (!arrow.level().isClientSide) {
                float power = 2.0F + arrow.getPersistentData().getInt("BombBlastLevel") * 2.0F;
                arrow.level().explode(arrow, arrow.getX(), arrow.getY(), arrow.getZ(), power, net.minecraft.world.level.Level.ExplosionInteraction.NONE);
            }
            arrow.discard();
        }
    }
}
