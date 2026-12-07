package com.example.examplemod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Fires the corridor trap only while a player is actually attempting the Nether room. */
public final class BombArrowTrapEvents {
    private final Map<ServerLevel,Integer> timers = new WeakHashMap<>();
    @SubscribeEvent public void tick(TickEvent.LevelTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension()!=Level.NETHER) return;
        int y=level.getMaxBuildHeight()-10;
        boolean active=level.players().stream().anyMatch(p->p.getY()>=y+1&&p.getY()<y+4&&p.getX()>=-7&&p.getX()<=6&&Math.abs(p.getZ())<0.8);
        if(!active){timers.remove(level);return;}
        int time=timers.getOrDefault(level,0)+1;
        if(time<80){timers.put(level,time);return;}
        timers.put(level,0);
        var arrow=EntityType.ARROW.create(level);
        if(arrow==null)return;
        arrow.setPos(-7.5,y+1.2,0.5);
        arrow.setDeltaMovement(1.35,0,0);
        arrow.getPersistentData().putInt("BombBlastLevel",5);
        level.addFreshEntity(arrow);
    }
}
