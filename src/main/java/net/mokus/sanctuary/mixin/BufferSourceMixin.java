package net.mokus.sanctuary.mixin;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.mokus.sanctuary.mixin.accessor.BufferSourceAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiBufferSource.BufferSource.class)
public class BufferSourceMixin {
    @Inject(method = "getBuffer", at = @At("HEAD"))
    private void sanctuary$registerSheen(RenderType renderType, CallbackInfoReturnable<VertexConsumer> cir) {
        if (!renderType.toString().contains("sheen")) return;
        ((BufferSourceAccessor) (Object) this).sanctuary$getFixedBuffers().computeIfAbsent(renderType, key -> new ByteBufferBuilder(1536));
    }
}