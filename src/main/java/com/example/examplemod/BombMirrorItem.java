package com.example.examplemod;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.function.Consumer;

public class BombMirrorItem extends ShieldItem {
    public BombMirrorItem() { super(new Properties().stacksTo(1).durability(512)); }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return BombMirrorRenderer.INSTANCE;
            }
            @Override public HumanoidModel.ArmPose getArmPose(LivingEntity entity, net.minecraft.world.InteractionHand hand, ItemStack stack) {
                return entity.isUsingItem() && entity.getUsedItemHand() == hand && stack.getItem() == BombMirrorItem.this
                        ? HumanoidModel.ArmPose.BLOCK : HumanoidModel.ArmPose.ITEM;
            }
        });
    }

    public static class Events {
        @SubscribeEvent public void absorbExplosion(LivingHurtEvent event) {
            LivingEntity entity = event.getEntity();
            if (!(entity instanceof Player player) || !event.getSource().is(DamageTypeTags.IS_EXPLOSION)) return;
            ItemStack shield = player.getUseItem();
            if (!(shield.getItem() instanceof BombMirrorItem)) return;
            DamageSource source = event.getSource();
            if (source.getSourcePosition() != null) {
                var toBlast = source.getSourcePosition().subtract(player.position()).normalize();
                if (player.getLookAngle().dot(toBlast) < 0.15) return;
            }
            // Absorbed force only charges a bomb ball the player already owns.
            ItemStack ball = BombBallItem.findInInventory(player);
            if (!ball.isEmpty()) BombBallItem.addCharge(ball, Math.max(1, Math.round(event.getAmount() * 2.0F)));
            shield.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            event.setAmount(0.0F);
            event.setCanceled(true);
        }
    }
}
