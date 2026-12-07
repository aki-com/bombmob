package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
public final class BombPowerHud {
    private BombPowerHud() {}

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var ball = BombBallItem.findInInventory(mc.player);
        if (ball.isEmpty()) return;
        int charge = BombBallItem.getCharge(ball);
        int x = event.getWindow().getGuiScaledWidth() - 112;
        int y = event.getWindow().getGuiScaledHeight() - 25;
        var gui = event.getGuiGraphics();
        gui.fill(x, y, x + 102, y + 17, 0xA0000000);
        gui.fill(x + 2, y + 11, x + 100, y + 15, 0xFF383838);
        gui.fill(x + 2, y + 11, x + 2 + (98 * charge / 100), y + 15, charge >= 90 ? 0xFFFFAA22 : 0xFFAA55FF);
        gui.drawString(mc.font, Component.translatable("hud.bombmob.power", charge), x + 4, y + 2, 0xFFFFFFFF, false);
    }
}
