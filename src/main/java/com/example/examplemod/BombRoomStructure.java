package com.example.examplemod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class BombRoomStructure extends Structure {
    public static final Codec<BombRoomStructure> CODEC = Structure.simpleCodec(s -> new BombRoomStructure(s,false));
    protected final boolean nether;
    public BombRoomStructure(StructureSettings settings, boolean nether) { super(settings); this.nether=nether; }
    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (context.chunkPos().x != 0 || context.chunkPos().z != 0) return Optional.empty();
        int y = nether ? context.heightAccessor().getMaxBuildHeight()-10 : context.heightAccessor().getMinBuildHeight()+2;
        return Optional.of(new GenerationStub(new BlockPos(0,y,0), builder ->
                builder.addPiece(new BombRoomPiece(ExampleMod.ROOM_PIECE.get(), 0,y,0,nether,context.heightAccessor().getMaxBuildHeight()))));
    }
    @Override public StructureType<?> type() { return ExampleMod.BOMB_ROOM_TYPE.get(); }
}
