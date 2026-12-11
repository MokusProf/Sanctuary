package net.mokus.sanctuary.mixin.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.mokus.sanctuary.glint.SanctuaryGlint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class LayerRenderStateMixin {
    @Shadow
    private int[] tintLayers;

    @Inject(method = "submit", at = @At("HEAD"))
    private void sanctuary$begin(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int j, int k, CallbackInfo ci) {
        SanctuaryGlint.marker = tintLayers.length > 0 ? tintLayers[tintLayers.length - 1] : 0;
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void sanctuary$end(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int j, int k, CallbackInfo ci) {
        SanctuaryGlint.marker = 0;
    }
}