package net.mokus.sanctuary.mixin.accessor;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface LayerRenderStateAccessor {
    @Accessor("tintLayers")
    int[] sanctuary$getTintLayers();

    @Accessor("tintLayers")
    void sanctuary$setTintLayers(int[] tintLayers);
}