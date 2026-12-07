package com.example.examplemod;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BombMirrorClientEvents {
    private BombMirrorClientEvents() {}

    @SubscribeEvent public static void registerShieldPredicates(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ExampleMod.BOMB_MIRROR.get(),
                new ResourceLocation("minecraft", "blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                        && entity.getUseItem().getItem() == ExampleMod.BOMB_MIRROR.get() ? 1.0F : 0.0F));
    }
}
