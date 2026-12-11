package net.mokus.sanctuary.mixin.accessor;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemStackRenderState.class)
public interface ItemStackRenderStateAccessor {
    @Invoker("firstLayer")
    ItemStackRenderState.LayerRenderState sanctuary$firstLayer();
}