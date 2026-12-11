package net.mokus.sanctuary.mixin.rendering.glint;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemDisplayContext;
import net.mokus.sanctuary.glint.GlintData;
import net.mokus.sanctuary.glint.SanctuaryGlint;
import net.mokus.sanctuary.util.SanctuaryDataComponents;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShieldSpecialRenderer.class)
public abstract class ShieldSpecialRendererMixin {
    @Shadow
    @Final
    private ShieldModel model;

    @Inject(method = "submit", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void sanctuary$sheen(@Nullable DataComponentMap dataComponentMap, ItemDisplayContext itemDisplayContext, PoseStack poseStack,
                                 SubmitNodeCollector submitNodeCollector, int i, int j, boolean bl, int k, CallbackInfo ci) {
        GlintData data = dataComponentMap == null ? null : dataComponentMap.get(SanctuaryDataComponents.GLINT_COLOR);
        if (data == null) return;

        RenderType sheen = SanctuaryGlint.getEntity(data.type());
        int argb = 0xFF000000 | (data.rgb() & 0xFFFFFF);

        submitNodeCollector.order(1).submitModelPart(this.model.plate(), poseStack, sheen, i, j, null, false, false, argb, null, 0);
    }
}