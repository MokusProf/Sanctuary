package net.mokus.sanctuary.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.mokus.sanctuary.block.SanctuaryBlocks;
import net.mokus.sanctuary.item.SanctuaryItems;

import java.util.concurrent.CompletableFuture;

public class SanctuaryItemTagProvider extends FabricTagProvider.ItemTagProvider {
    public SanctuaryItemTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        valueLookupBuilder(ItemTags.SWORDS)
                .add(SanctuaryItems.RITUAL_SWORD);
        valueLookupBuilder(ItemTags.DURABILITY_ENCHANTABLE)
                .add(SanctuaryItems.RITUAL_SWORD);
        valueLookupBuilder(ItemTags.MELEE_WEAPON_ENCHANTABLE)
                .add(SanctuaryItems.RITUAL_SWORD);
        valueLookupBuilder(ItemTags.FIRE_ASPECT_ENCHANTABLE)
                .add(SanctuaryItems.RITUAL_SWORD);
        valueLookupBuilder(ItemTags.SWEEPING_ENCHANTABLE)
                .add(SanctuaryItems.RITUAL_SWORD);

    }
}
