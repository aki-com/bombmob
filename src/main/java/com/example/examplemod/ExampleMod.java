package com.example.examplemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.common.ForgeSpawnEggItem;

@Mod(ExampleMod.MODID)
public class ExampleMod {
    public static final String MODID = "bombmob";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);
    public static final DeferredRegister<StructurePlacementType<?>> PLACEMENT_TYPES = DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES = DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    public static final RegistryObject<Item> BOMB_MIRROR = ITEMS.register("bomb_mirror", BombMirrorItem::new);
    public static final RegistryObject<Block> BOMB_MIRROR_BLOCK = BLOCKS.register("bomb_mirror_block", BombMirrorBlock::new);
    public static final RegistryObject<Block> BOMB_SEAL = BLOCKS.register("bomb_seal", BombSealBlock::new);
    public static final RegistryObject<Item> BOMB_SEAL_ITEM = ITEMS.register("bomb_seal", () -> new BlockItem(BOMB_SEAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> BOMB_BALL = ITEMS.register("bomb_ball", BombBallItem::new);
    public static final RegistryObject<EntityType<BombTntMob>> BOMB_TNT = ENTITY_TYPES.register("bomb_tnt", () -> EntityType.Builder.of(BombTntMob::new, MobCategory.MONSTER).sized(0.98F, 0.98F).clientTrackingRange(8).updateInterval(1).build("bombmob:bomb_tnt"));
    public static final RegistryObject<Item> BOMB_TNT_SPAWN_EGG = ITEMS.register("bomb_tnt_spawn_egg", () -> new ForgeSpawnEggItem(BOMB_TNT, 0xD92818, 0x272727, new Item.Properties()));
    public static final RegistryObject<Item> BLAST_POTION = ITEMS.register("blast_potion", BlastPotionItem::new);
    public static final RegistryObject<Item> BLAST_ARROW = ITEMS.register("blast_arrow", BlastArrowItem::new);
    public static final RegistryObject<StructureType<BombRoomStructure>> BOMB_ROOM_TYPE = STRUCTURE_TYPES.register("bomb_room", () -> () -> BombRoomStructure.CODEC);
    public static final RegistryObject<StructureType<NetherBombRoomStructure>> NETHER_ROOM_TYPE = STRUCTURE_TYPES.register("nether_bomb_room", () -> () -> NetherBombRoomStructure.CODEC);
    public static final RegistryObject<StructurePlacementType<OriginPlacement>> ORIGIN_PLACEMENT = PLACEMENT_TYPES.register("origin", () -> () -> OriginPlacement.CODEC);
    public static final RegistryObject<StructurePieceType> ROOM_PIECE = PIECE_TYPES.register("bomb_room", () -> BombRoomPiece::new);
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.bombmob"))
            .icon(() -> BOMB_MIRROR.get().getDefaultInstance())
            .displayItems((parameters, output) -> { output.accept(BOMB_MIRROR.get()); output.accept(BOMB_BALL.get()); output.accept(BOMB_TNT_SPAWN_EGG.get()); output.accept(BOMB_SEAL_ITEM.get()); output.accept(BLAST_POTION.get()); output.accept(BLAST_ARROW.get()); })
            .build());

    public ExampleMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITY_TYPES.register(bus);
        BLOCKS.register(bus);
        TABS.register(bus);
        STRUCTURE_TYPES.register(bus);
        PLACEMENT_TYPES.register(bus);
        PIECE_TYPES.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BombMirrorItem.Events());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BlastArrowItem.Events());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BombArrowTrapEvents());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BombTntSpawnerEvents());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BombTntSpawnerProtectionEvents());
    }
}
