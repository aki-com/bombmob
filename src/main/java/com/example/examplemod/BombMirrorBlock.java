package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The bomb mirror itself, placed upright as the room's worldgen artifact. */
public final class BombMirrorBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1, 0, 7, 15, 16, 9);

    public BombMirrorBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_TILES).noOcclusion().strength(3.5F).noLootTable());
    }

    @Override public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                                         BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            ItemStack mirror = ExampleMod.BOMB_MIRROR.get().getDefaultInstance();
            if (!player.getInventory().add(mirror)) player.drop(mirror, false);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
