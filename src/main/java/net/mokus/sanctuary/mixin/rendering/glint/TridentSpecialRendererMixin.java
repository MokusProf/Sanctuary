package net.mokus.sanctuary.mixin.rendering.glint;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemDisplayContext;
import net.mokus.sanctuary.glint.SanctuaryGlint;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentSpecialRenderer.class)
public abstract class TridentSpecialRendererMixin {
    @Shadow
    @Final
    private TridentModel model;

    @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void sanctuary$sheen(ItemDisplayContext itemDisplayContext, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                 int light, int overlay, boolean hasFoil, int outlineColor, CallbackInfo ci) {
        int alpha = SanctuaryGlint.marker >>> 24;
        if (alpha < 1 || alpha > 7) return;

        RenderType sheen = SanctuaryGlint.getEntity(alpha - 1);
        int argb = 0xFF000000 | (SanctuaryGlint.marker & 0xFFFFFF);

        submitNodeCollector.order(2).submitModel(this.model, Unit.INSTANCE, poseStack, sheen, light, overlay, argb, null, 0, null);
    }
}