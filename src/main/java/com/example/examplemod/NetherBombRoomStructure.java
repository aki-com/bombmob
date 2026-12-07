package com.example.examplemod;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class NetherBombRoomStructure extends BombRoomStructure {
    public static final Codec<NetherBombRoomStructure> CODEC = Structure.simpleCodec(NetherBombRoomStructure::new);
    public NetherBombRoomStructure(StructureSettings settings) { super(settings,true); }
}
