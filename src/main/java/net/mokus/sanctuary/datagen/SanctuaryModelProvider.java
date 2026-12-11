package net.mokus.sanctuary.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.mokus.sanctuary.Sanctuary;
import net.mokus.sanctuary.block.ModifiedDirt;
import net.mokus.sanctuary.block.SanctuaryBlocks;
import net.mokus.sanctuary.item.SanctuaryItems;
import net.mokus.sanctuary.util.SanctuaryDataComponents;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

public class SanctuaryModelProvider extends FabricModelProvider {
    public SanctuaryModelProvider(FabricDataOutput output) {
        super(output);
    }

    public static final ModelTemplate REFORGED_BEACON = block("reforged_beacon_model", TextureSlot.ALL);
    public static final ModelTemplate LONG_SWORD_MODEL = createItem("long_sword", TextureSlot.LAYER0);
    public static final ModelTemplate LONG_SWORD_USE_MODEL = createItem("long_sword_use", TextureSlot.LAYER0);

    public static Identifier getBlockTexture(Block block, String string) {
        Identifier identifier = BuiltInRegistries.BLOCK.getKey(block);
        return identifier.withPath(string2 -> "block/" + string2 + string);
    }

    private static ModelTemplate createItem(final String id, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID,"item/" + id)), Optional.empty(), slots);
    }

    public static Identifier registerSwordModel(Item item, ItemModelGenerators generator, ModelTemplate model, String name, String texture) {
        Identifier modelId = ModelLocationUtils.getModelLocation(item, name);
        return model.create(modelId, TextureMapping.singleSlot(TextureSlot.LAYER0, new Material(TextureAtlas.LOCATION_ITEMS,ModelLocationUtils.getModelLocation(item, texture)).texture()), generator.modelOutput);
    }

    public static TextureMapping glint_table(Block block) {
        return new TextureMapping()
                .put(TextureSlot.PARTICLE, getBlockTexture(block, "_top"))
                .put(TextureSlot.DOWN, getBlockTexture(block, "_bottom"))
                .put(TextureSlot.UP, getBlockTexture(block, "_top"))
                .put(TextureSlot.NORTH, getBlockTexture(block, "_side"))
                .put(TextureSlot.SOUTH, getBlockTexture(block, "_side"))
                .put(TextureSlot.EAST, getBlockTexture(block, "_side"))
                .put(TextureSlot.WEST, getBlockTexture(block, "_side"));
    }

    public final void createGlintTable(Block block, Function<Block, TextureMapping> function, BlockModelGenerators generators) {
        TextureMapping textureMapping = function.apply(block);
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(ModelTemplates.CUBE.create(block, textureMapping, generators.modelOutput))));
    }

    public final void generateSwordItem(Item punch, ItemModelGenerators itemModelGenerators) {
        ItemModel.Unbaked inHandModel = ItemModelUtils.plainModel(registerSwordModel(punch, itemModelGenerators, LONG_SWORD_MODEL, "_in_hand","_in_hand"));
        ItemModel.Unbaked inUseModel = ItemModelUtils.plainModel(registerSwordModel(punch, itemModelGenerators, LONG_SWORD_USE_MODEL,"_in_use","_in_hand"));
        ItemModel.Unbaked inGuiModel = ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(punch, ModelTemplates.FLAT_ITEM));
        itemModelGenerators.itemModelOutput.accept(
                punch,
                ItemModelUtils.select(
                        new DisplayContext(),
                        ItemModelUtils.conditional(
                                ItemModelUtils.isUsingItem(),
                                inUseModel,
                                inHandModel
                        ),
                        ItemModelUtils.when(ItemDisplayContext.GUI, inGuiModel)
                )
        );
    }

    public final void createModifiedBlock(Block block, BlockModelGenerators generators) {
        Identifier unlit = ModelTemplates.CUBE_ALL.create(block, TextureMapping.cube(block), generators.modelOutput);
        Identifier lit = ModelTemplates.CUBE_ALL.createWithSuffix(block, "_glow", TextureMapping.cube(TextureMapping.getBlockTexture(block, "_glow")), generators.modelOutput);
        Identifier wave1 = ModelTemplates.CUBE_ALL.createWithSuffix(block, "_fade_1", TextureMapping.cube(TextureMapping.getBlockTexture(block, "_fade_1")), generators.modelOutput);
        Identifier wave2 = ModelTemplates.CUBE_ALL.createWithSuffix(block, "_fade_2", TextureMapping.cube(TextureMapping.getBlockTexture(block, "_fade_2")), generators.modelOutput);
        Identifier wave3 = ModelTemplates.CUBE_ALL.createWithSuffix(block, "_fade_3", TextureMapping.cube(TextureMapping.getBlockTexture(block, "_fade_3")), generators.modelOutput);
        Identifier wave4 = ModelTemplates.CUBE_ALL.createWithSuffix(block, "_fade_4", TextureMapping.cube(TextureMapping.getBlockTexture(block, "_fade_4")), generators.modelOutput);

        generators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block)
                        .with(PropertyDispatch.initial(ModifiedDirt.LIT, ModifiedDirt.WAVE, ModifiedDirt.HELD, ModifiedDirt.SPREAD)
                                .generate((isLit, wave, held, spread) -> BlockModelGenerators.plainVariant(
                                        switch (wave) {
                                            case 4 -> wave1;
                                            case 3 -> wave2;
                                            case 2 -> wave3;
                                            case 1 -> wave4;
                                            default -> isLit ? lit : unlit;
                                        }))));

        generators.registerSimpleItemModel(block, unlit);
    }

    private static ModelTemplate block(String parent, TextureSlot... requiredTextureKeys) {
        return new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "block/" + parent)), Optional.empty(), requiredTextureKeys);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        blockStateModelGenerator.createTrivialCube(SanctuaryBlocks.GILDED_OBSIDIAN);
        blockStateModelGenerator.createTrivialCube(SanctuaryBlocks.MODIFIED_LEAVES);

        blockStateModelGenerator.family(SanctuaryBlocks.MODIFIED_PLANKS).generateFor(SanctuaryBlocks.MODIFIED_WOOD_PLANKS);
        blockStateModelGenerator.family(SanctuaryBlocks.MODIFIED_STONE).generateFor(SanctuaryBlocks.MODIFIED_S);


        blockStateModelGenerator.woodProvider(SanctuaryBlocks.MODIFIED_LOG).logWithHorizontal(SanctuaryBlocks.MODIFIED_LOG).wood(SanctuaryBlocks.MODIFIED_WOOD);
        createModifiedBlock(SanctuaryBlocks.MODIFIED_DIRT,blockStateModelGenerator);
        blockStateModelGenerator.createGlassBlocks(SanctuaryBlocks.GILDED_GLASS,SanctuaryBlocks.GILDED_GLASS_PANE);
        blockStateModelGenerator.createTrivialBlock(SanctuaryBlocks.REUSED_BEACON, TexturedModel.createDefault(TextureMapping::cube,REFORGED_BEACON));
        blockStateModelGenerator.createTrivialBlock(SanctuaryBlocks.MODIFIED_BEACON, TexturedModel.createDefault(TextureMapping::cube,REFORGED_BEACON));
        createGlintTable(SanctuaryBlocks.GLINT_TABLE, SanctuaryModelProvider::glint_table, blockStateModelGenerator);
    }



    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        itemModelGenerator.generateBooleanDispatch(
                SanctuaryItems.EMBLEM,
                ItemModelUtils.hasComponent(SanctuaryDataComponents.EMBLEM_OWNER),
                ItemModelUtils.plainModel(itemModelGenerator.createFlatItemModel(SanctuaryItems.EMBLEM, "_signed", ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.plainModel(itemModelGenerator.createFlatItemModel(SanctuaryItems.EMBLEM, "_not_signed", ModelTemplates.FLAT_ITEM))
        );

        this.generateSwordItem(SanctuaryItems.RITUAL_SWORD,itemModelGenerator);
        itemModelGenerator.generateFlatItem(SanctuaryItems.KILLSTREAK_KIT,ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(SanctuaryItems.STRANGIFIER,ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(SanctuaryItems.BOOK_OF_DOMINATION,ModelTemplates.FLAT_ITEM);
    }
}
