package com.example.examplemod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Cannot be mined, but has low blast resistance and breaks to explosions. */
public final class BombSealBlock extends Block {
    public BombSealBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.CRYING_OBSIDIAN)
                .strength(-1.0F, 0.2F)
                .noLootTable());
    }
}
