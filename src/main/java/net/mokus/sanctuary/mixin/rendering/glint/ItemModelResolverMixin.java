package net.mokus.sanctuary.mixin.rendering.glint;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.mokus.sanctuary.glint.GlintData;
import net.mokus.sanctuary.mixin.accessor.ItemStackRenderStateAccessor;
import net.mokus.sanctuary.mixin.accessor.LayerRenderStateAccessor;
import net.mokus.sanctuary.util.SanctuaryDataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
    @Inject(method = "updateForTopItem", at = @At("TAIL"))
    private void sanctuary$glintColor(ItemStackRenderState itemStackRenderState, ItemStack itemStack,
                                      ItemDisplayContext itemDisplayContext, Level level, ItemOwner itemOwner,
                                      int i, CallbackInfo ci) {
        GlintData data = itemStack.get(SanctuaryDataComponents.GLINT_COLOR);
        if (data == null) return;

        LayerRenderStateAccessor layer = (LayerRenderStateAccessor) ((ItemStackRenderStateAccessor) itemStackRenderState).sanctuary$firstLayer();
        int[] old = layer.sanctuary$getTintLayers();
        int[] tints = Arrays.copyOf(old, old.length + 1);
        tints[old.length] = ((1 + data.type()) << 24) | (data.rgb() & 0xFFFFFF);
        layer.sanctuary$setTintLayers(tints);

        itemStackRenderState.appendModelIdentityElement(data);
        itemStackRenderState.setAnimated();
    }
}