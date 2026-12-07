package com.example.examplemod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Activates the structure's TNT spawner after chunks are live, never inside worldgen workers. */
public final class BombTntSpawnerEvents {
    private final Map<ServerLevel,Set<Long>> configured=new WeakHashMap<>();
    @SubscribeEvent public void tick(TickEvent.LevelTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension()!=Level.OVERWORLD || level.getGameTime()%20!=0)return;
        int y=level.getMinBuildHeight()+2;
        var spawnerPos=new net.minecraft.core.BlockPos(-3,y+3,0);
        if(level.players().stream().noneMatch(p->p.distanceToSqr(spawnerPos.getX()+0.5,spawnerPos.getY()+0.5,spawnerPos.getZ()+0.5)<16*16))return;
        if(!level.getBlockState(spawnerPos).is(Blocks.SPAWNER) || !(level.getBlockEntity(spawnerPos) instanceof SpawnerBlockEntity spawner))return;
        Set<Long> positions=configured.computeIfAbsent(level,ignored->new HashSet<>());
        if(positions.add(spawnerPos.asLong())){
            // The real spawner emits BombTntMob on a fixed short delay.
            spawner.setEntityId(ExampleMod.BOMB_TNT.get(),level.random);
            var settings=spawner.getSpawner().save(new net.minecraft.nbt.CompoundTag());
            settings.putShort("Delay",(short)7);
            settings.putShort("MinSpawnDelay",(short)7);
            settings.putShort("MaxSpawnDelay",(short)7);
            settings.putShort("SpawnCount",(short)1);
            settings.putShort("MaxNearbyEntities",(short)64);
            settings.putShort("RequiredPlayerRange",(short)16);
            settings.putShort("SpawnRange",(short)2);
            spawner.getSpawner().load(level,spawnerPos,settings);
            spawner.setChanged();
            level.sendBlockUpdated(spawnerPos,level.getBlockState(spawnerPos),level.getBlockState(spawnerPos),3);
        }
    }
}
