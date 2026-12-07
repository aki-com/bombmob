package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Keeps the generated bomb-TNT spawner intact through any explosion. */
public final class BombTntSpawnerProtectionEvents {
    @SubscribeEvent public void protectSpawner(ExplosionEvent.Detonate event) {
        if (event.getLevel().dimension() != Level.OVERWORLD) return;
        BlockPos spawner = new BlockPos(-3, event.getLevel().getMinBuildHeight() + 5, 0);
        if (event.getLevel().getBlockState(spawner).is(Blocks.SPAWNER)) event.getAffectedBlocks().remove(spawner);
    }
}
