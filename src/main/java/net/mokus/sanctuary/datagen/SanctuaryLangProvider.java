package net.mokus.sanctuary.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.mokus.sanctuary.block.SanctuaryBlocks;
import net.mokus.sanctuary.item.SanctuaryItems;

import java.util.concurrent.CompletableFuture;

public class SanctuaryLangProvider extends FabricLanguageProvider {
    protected SanctuaryLangProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder translationBuilder) {

        translationBuilder.add(SanctuaryBlocks.REUSED_BEACON.asItem(),"Runic Beacon");
        translationBuilder.add(SanctuaryBlocks.GILDED_GLASS.asItem(),"Gilded Glass");
        translationBuilder.add(SanctuaryBlocks.GILDED_GLASS_PANE.asItem(),"Gilded Glass Pane");
        translationBuilder.add(SanctuaryBlocks.GILDED_OBSIDIAN.asItem(),"Gilded Obsidian");
        translationBuilder.add(SanctuaryBlocks.GLINT_TABLE.asItem(),"Glint Table");

        translationBuilder.add(SanctuaryItems.EMBLEM,"Emblem");
        translationBuilder.add(SanctuaryItems.RITUAL_SWORD,"Ritual Sword");
        translationBuilder.add(SanctuaryItems.BOOK_OF_DOMINATION,"Haven's Book");

        translationBuilder.add(SanctuaryBlocks.MODIFIED_BEACON.asItem(),"Modified Beacon");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_DIRT.asItem(),"Modified Dirt");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_LEAVES.asItem(),"Modified Leaves");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_LOG.asItem(),"Modified Log");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_WOOD.asItem(),"Modified Wood");

        translationBuilder.add(SanctuaryBlocks.MODIFIED_PLANKS.asItem(),"Modified Planks");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_PLANKS_SLAB.asItem(),"Modified Planks Slab");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_PLANKS_STAIRS.asItem(),"Modified Planks Stairs");

        translationBuilder.add(SanctuaryBlocks.MODIFIED_STONE.asItem(),"Modified Stone");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_STONE_SLAB.asItem(),"Modified Stone Slab");
        translationBuilder.add(SanctuaryBlocks.MODIFIED_STONE_STAIRS.asItem(),"Modified Stone Stairs");

        translationBuilder.add(SanctuaryItems.STRANGIFIER,"Strangifier");
        translationBuilder.add(SanctuaryItems.KILLSTREAK_KIT,"Killstreak Kit");


        translationBuilder.add("death.attack.sanctuary_damage","%s was absorbed by the Sanctuary");
        translationBuilder.add("container.sanctuary.glint_table","Glint Table");
        translationBuilder.add("buildGroup.sanctuary_items","Sanctuary");
    }
}
