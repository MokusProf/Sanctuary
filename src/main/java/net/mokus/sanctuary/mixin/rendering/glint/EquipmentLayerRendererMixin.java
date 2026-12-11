package net.mokus.sanctuary.mixin.rendering.glint;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.mokus.sanctuary.glint.GlintData;
import net.mokus.sanctuary.glint.SanctuaryGlint;
import net.mokus.sanctuary.util.SanctuaryDataComponents;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    @Inject(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At("TAIL"))
    private <S> void sanctuary$sheen(EquipmentClientInfo.LayerType layerType, ResourceKey<?> assetKey, Model<? super S> model, S state,
                                     ItemStack stack, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light,
                                     @Nullable Identifier identifier, int outlineColor, int order, CallbackInfo ci) {
        GlintData data = stack.get(SanctuaryDataComponents.GLINT_COLOR);
        if (data == null) return;

        RenderType sheen = SanctuaryGlint.getArmor(data.type());
        int argb = 0xFF000000 | (data.rgb() & 0xFFFFFF);

        submitNodeCollector.order(order + 20).submitModel(model, state, poseStack, sheen, light, OverlayTexture.NO_OVERLAY, argb, null, 0, null);
    }
}