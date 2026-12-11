package net.mokus.sanctuary.block;

import com.google.common.collect.Maps;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.material.MapColor;
import net.mokus.sanctuary.Sanctuary;
import net.mokus.sanctuary.block.beacons.ModifiedBeaconBlock;
import net.mokus.sanctuary.block.beacons.PirateBeaconBlock;
import net.mokus.sanctuary.item.SanctuaryItems;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;

public class SanctuaryBlocks {

    public static final Block MODIFIED_DIRT = registerBlock("modified_dirt",
            ModifiedDirt::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).randomTicks()
                    .emissiveRendering(Blocks::always)
                    .hasPostProcess(Blocks::always)
                    .lightLevel(blockStatex -> 3)
            ,true,null);

    public static final Block MODIFIED_LOG = registerBlock("modified_log",
            RotatedPillarBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG),true, null);

    public static final Block MODIFIED_WOOD = registerBlock("modified_wood",
            RotatedPillarBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG),true, null);

    public static final Block MODIFIED_LEAVES = registerBlock("modified_leaves",
            Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES),true, null);

    public static final Block MODIFIED_PLANKS = registerBlock("modified_planks",
            Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_PLANKS),true, null);

    public static final Block MODIFIED_PLANKS_STAIRS = registerStair("modified_planks_stairs",
            MODIFIED_PLANKS,true,null);

    public static final Block MODIFIED_PLANKS_SLAB = registerBlock(
            "modified_planks_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD),
            true,null);

    public static final Block MODIFIED_STONE = registerBlock("modified_stone",
            Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.STONE),true, null);

    public static final Block MODIFIED_STONE_STAIRS = registerStair("modified_stone_stairs",
            MODIFIED_STONE,true,null);

    public static final Block MODIFIED_STONE_SLAB = registerBlock(
            "modified_stone_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.STONE),
            true,null);



    public static final Block MODIFIED_BEACON = registerBlock("modified_beacon",
            ModifiedBeaconBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BEACON).strength(-1.0F, 3600000.0F)
                    .lightLevel(blockStatex -> 0),true,null);

    public static final Block REUSED_BEACON = registerBlock("reused_beacon",
            PirateBeaconBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BEACON).strength(-1.0F, 3600000.0F)
                    .lightLevel(blockStatex -> 0),true,null);

    public static final Block GILDED_OBSIDIAN = registerBlock("gilded_obsidian",
            Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN),true, SanctuaryItems.ATE_KEY);

    public static final Block GILDED_GLASS = registerBlock("gilded_glass",
            Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS),true, SanctuaryItems.ATE_KEY);

    public static final Block GILDED_GLASS_PANE = registerBlock("gilded_glass_pane",
            IronBarsBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE),true, SanctuaryItems.ATE_KEY);

    public static final Block GLINT_TABLE = registerBlock("glint_table",
            GlintTableBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE),true, SanctuaryItems.ATE_KEY);

    public static final BlockFamily MODIFIED_S = new BlockFamily.Builder(MODIFIED_STONE)
            .slab(MODIFIED_STONE_SLAB)
            .stairs(MODIFIED_STONE_STAIRS)
            .getFamily();

    public static final BlockFamily MODIFIED_WOOD_PLANKS = new BlockFamily.Builder(MODIFIED_PLANKS)
            .slab(MODIFIED_PLANKS_SLAB)
            .stairs(MODIFIED_PLANKS_STAIRS)
            .getFamily();


    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings,boolean hasBlockItem,  @Nullable ResourceKey<CreativeModeTab> group) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, name));
        Block block = factory.apply(settings.setId(key));
        if (hasBlockItem){
            registerBlockItem(name, block);
        }
        Block registeredBlock = Registry.register(BuiltInRegistries.BLOCK, key, block);
        if (!(group == null)){
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.accept(registeredBlock));
        }
        return registeredBlock;
    }

    private static Block registerStair(String string, Block block, boolean hasBlockItem, @Nullable ResourceKey<CreativeModeTab> group) {
        return registerBlock(string, properties -> new StairBlock(block.defaultBlockState(), properties), BlockBehaviour.Properties.ofFullCopy(block),hasBlockItem,group);
    }

    private static void registerBlockItem(String name, Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, name));
        Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(block, new Item.Properties().setId(key)));
    }

    public static void init(){
    }
}