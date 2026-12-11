package net.mokus.sanctuary.mixin.rendering.glint;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.mokus.sanctuary.glint.SanctuaryGlint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Shadow
    private static void renderQuadList(PoseStack poseStack, VertexConsumer vertexConsumer, List<BakedQuad> list, int[] is, int i, int j) {
        throw new AssertionError();
    }

    @Inject(method = "getLayerColorSafe", at = @At("RETURN"), cancellable = true)
    private static void sanctuary$ignoreMarker(int[] is, int i, CallbackInfoReturnable<Integer> cir) {
        if (i >= 0 && i < is.length && (is[i] >>> 24) >= 1 && (is[i] >>> 24) <= 5) cir.setReturnValue(-1);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private static void sanctuary$sheen(ItemDisplayContext itemDisplayContext, PoseStack poseStack, MultiBufferSource multiBufferSource,
                                        int i, int j, int[] is, List<BakedQuad> list, RenderType renderType,
                                        ItemStackRenderState.FoilType foilType, CallbackInfo ci) {
        if (is.length == 0) return;
        int marker = is[is.length - 1];
        int alpha = marker >>> 24;
        if (alpha < 1 || alpha > 5) return;

        if (multiBufferSource instanceof OutlineBufferSource) return;

        if (multiBufferSource instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(renderType);
        }

        RenderType sheen = SanctuaryGlint.get(alpha - 1);
        int argb = 0xFF000000 | (marker & 0xFFFFFF);
        renderQuadList(poseStack, new SanctuaryGlint.Tint(multiBufferSource.getBuffer(sheen), argb), list, is, i, j);

        if (multiBufferSource instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(sheen);
        }
    }
}