package com.example.examplemod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/** Places a structure start in the origin chunk only. */
public final class OriginPlacement extends StructurePlacement {
    public static final Codec<OriginPlacement> CODEC = RecordCodecBuilder.create(instance ->
            placementCodec(instance).apply(instance, OriginPlacement::new));
    public OriginPlacement(Vec3i offset, FrequencyReductionMethod reduction, float frequency, int salt,
                           java.util.Optional<ExclusionZone> exclusion) {
        super(offset, reduction, frequency, salt, exclusion);
    }
    @Override protected boolean isPlacementChunk(net.minecraft.world.level.chunk.ChunkGeneratorStructureState state, int x, int z) {
        return x == 0 && z == 0;
    }
    @Override public StructurePlacementType<?> type() { return ExampleMod.ORIGIN_PLACEMENT.get(); }
}
