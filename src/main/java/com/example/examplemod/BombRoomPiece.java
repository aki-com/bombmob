package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;

public final class BombRoomPiece extends StructurePiece {
    private final boolean nether;
    private final int topY;
    public BombRoomPiece(StructurePieceType type,int x,int y,int z,boolean nether,int topY) {
        super(type,0,new BoundingBox(nether?-12:-14,y,nether?-5:-3,nether?12:4,nether?y+7:topY,nether?5:3));
        this.nether=nether;this.topY=topY;
    }
    public BombRoomPiece(StructurePieceSerializationContext context,CompoundTag tag) {
        super(ExampleMod.ROOM_PIECE.get(),tag);this.nether=tag.getBoolean("Nether");this.topY=tag.getInt("TopY");
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){tag.putBoolean("Nether",nether);tag.putInt("TopY",topY);}
    @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator generator,RandomSource random,BoundingBox box,ChunkPos chunk,BlockPos pivot){
        int y=boundingBox.minY();
        if(nether)buildNether(level,box,y);else buildOverworld(level,box,y);
    }
    private void buildOverworld(WorldGenLevel l,BoundingBox clip,int y){
        // Both rooms are five blocks tall. TNT room interior is 5x5x5;
        // the adjoining mirror room is 3x3x5. The shared wall is one block thick.
        room(l,clip,-6,y,-3,0,y+6,3);
        room(l,clip,0,y,-2,4,y+6,2);
        for(int yy=y;yy<=y+6;yy++)for(int z=-3;z<=3;z++)put(l,clip,0,yy,z,Blocks.BEDROCK.defaultBlockState());
        put(l,clip,0,y+3,0,Blocks.OBSIDIAN.defaultBlockState());
        // Lower side entrance: a narrow surface shaft descends outside the room,
        // then a short lined passage reaches the explosion-only gate.
        for(int yy=y+3;yy<topY;yy++)put(l,clip,-14,yy,0,Blocks.AIR.defaultBlockState());
        for(int x=-14;x<=-7;x++)for(int yy=y+1;yy<=y+2;yy++)put(l,clip,x,yy,0,Blocks.AIR.defaultBlockState());
        for(int yy=y+1;yy<=y+2;yy++)put(l,clip,-6,yy,0,Blocks.AIR.defaultBlockState());
        for(int x=-13;x<=-7;x++){
            put(l,clip,x,y,0,Blocks.BEDROCK.defaultBlockState());
            put(l,clip,x,y+3,0,Blocks.BEDROCK.defaultBlockState());
            for(int yy=y+1;yy<=y+2;yy++){
                put(l,clip,x,yy,-1,Blocks.BEDROCK.defaultBlockState());
                put(l,clip,x,yy,1,Blocks.BEDROCK.defaultBlockState());
            }
        }
        put(l,clip,-6,y+1,0,ExampleMod.BOMB_SEAL.get().defaultBlockState());
        put(l,clip,-6,y+2,0,ExampleMod.BOMB_SEAL.get().defaultBlockState());
        // The mob spawner is at the geometric center of the 5x5x5 chamber.
        put(l,clip,-3,y+3,0,Blocks.SPAWNER.defaultBlockState());
        put(l,clip,2,y+1,0,ExampleMod.BOMB_MIRROR_BLOCK.get().defaultBlockState());
    }
    private void room(WorldGenLevel l,BoundingBox clip,int x1,int y1,int z1,int x2,int y2,int z2){
        for(int x=x1;x<=x2;x++)for(int yy=y1;yy<=y2;yy++)for(int z=z1;z<=z2;z++){
            boolean wall=x==x1||x==x2||yy==y1||yy==y2||z==z1||z==z2;
            put(l,clip,x,yy,z,(wall?Blocks.BEDROCK:Blocks.AIR).defaultBlockState());
        }
    }
    private void buildNether(WorldGenLevel l,BoundingBox clip,int y){
        // Portal arrival chamber, one-block-wide/two-block-high arrow corridor,
        // and a reward chamber. No oversized empty bedrock box.
        room(l,clip,6,y,-2,12,y+5,2);
        room(l,clip,-12,y,-2,-7,y+5,2);
        for(int x=-7;x<=6;x++)for(int z=-1;z<=1;z++){
            put(l,clip,x,y,z,Blocks.BEDROCK.defaultBlockState());
            put(l,clip,x,y+3,z,Blocks.BEDROCK.defaultBlockState());
        }
        for(int x=-7;x<=6;x++)for(int yy=y+1;yy<=y+2;yy++){
            put(l,clip,x,yy,-1,Blocks.BEDROCK.defaultBlockState());
            put(l,clip,x,yy,1,Blocks.BEDROCK.defaultBlockState());
        }
        for(int yy=y+1;yy<=y+2;yy++){
            put(l,clip,-7,yy,0,Blocks.AIR.defaultBlockState());
            put(l,clip,6,yy,0,Blocks.AIR.defaultBlockState());
        }
        // The wall portal is a single 3x3 opening. AXIS.X makes its face lie
        // along the Z/Y plane of the X=12 wall; the requested frame is bedrock.
        for(int z=-1;z<=1;z++)for(int yy=y+1;yy<=y+3;yy++)put(l,clip,12,yy,z,Blocks.AIR.defaultBlockState());
        for(int z=-2;z<=2;z++){put(l,clip,12,y,z,Blocks.BEDROCK.defaultBlockState());put(l,clip,12,y+4,z,Blocks.BEDROCK.defaultBlockState());}
        for(int yy=y;yy<=y+4;yy++){put(l,clip,12,yy,-2,Blocks.BEDROCK.defaultBlockState());put(l,clip,12,yy,2,Blocks.BEDROCK.defaultBlockState());}
        for(int yy=y+1;yy<=y+3;yy++)for(int z=-1;z<=1;z++)put(l,clip,12,yy,z,Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS,Direction.Axis.X));
        BlockPos chestPos=new BlockPos(-10,y+1,0);
        put(l,clip,-10,y,0,Blocks.LODESTONE.defaultBlockState());
        put(l,clip,chestPos.getX(),chestPos.getY(),chestPos.getZ(),Blocks.CHEST.defaultBlockState());
        if(clip.isInside(chestPos)&&l.getBlockEntity(chestPos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest)chest.setItem(13,ExampleMod.BOMB_BALL.get().getDefaultInstance());
    }
    private void put(WorldGenLevel l,BoundingBox clip,int x,int y,int z,net.minecraft.world.level.block.state.BlockState state){
        BlockPos p=new BlockPos(x,y,z);
        if(clip.isInside(p))l.setBlock(p,state,2);
    }
}
