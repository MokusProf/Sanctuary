package net.mokus.sanctuary;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mokus.sanctuary.block.beacons.ModifiedBeaconRenderer;
import net.mokus.sanctuary.block.SanctuaryBlockEntities;
import net.mokus.sanctuary.block.SanctuaryBlocks;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;
import net.mokus.sanctuary.entity.DefenseEntityRenderer;
import net.mokus.sanctuary.entity.SanctuaryEntities;
import net.mokus.sanctuary.events.StrangeEvents;
import net.mokus.sanctuary.glint.SanctuaryGlint;
import net.mokus.sanctuary.item.BookOfDomination;
import net.mokus.sanctuary.menu.GlintTableScreen;
import net.mokus.sanctuary.menu.SanctuaryMenus;
import net.mokus.sanctuary.networking.BookAttackPayload;
import net.mokus.sanctuary.networking.ScreenShakePacket;
import net.mokus.sanctuary.particle.ColoredEnchantParticle;
import net.mokus.sanctuary.particle.ShockwaveParticle;
import net.mokus.sanctuary.particle.ShockwaveParticleOS;
import net.mokus.sanctuary.sanctuary.SanctuaryRegion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mokus.sanctuary.sanctuary.render.SanctuaryRenderer;

public class SanctuaryClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        SanctuaryGlint.init();

        WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> {
            PoseStack matrices = context.matrices();
            Camera camera = context.gameRenderer().getMainCamera();
            Level level = context.gameRenderer().getMinecraft().level;
            LocalPlayer player = context.gameRenderer().getMinecraft().player;

            int renderDistanceChunks = Minecraft.getInstance().options.renderDistance().get();
            double maxDistance = renderDistanceChunks * 16.0;
            double maxDistanceSq = maxDistance * maxDistance;

            Vec3 camPos = camera.position();

            SanctuaryRegion region = SanctuaryCComponents.PRISON.get(level).getRegion();
            if (region == null) return;

            AABB box = region.toBox();

            double dx = Math.max(0, Math.max(box.minX - camPos.x, camPos.x - box.maxX));
            double dy = Math.max(0, Math.max(box.minY - camPos.y, camPos.y - box.maxY));
            double dz = Math.max(0, Math.max(box.minZ - camPos.z, camPos.z - box.maxZ));
            double distSq = dx * dx + dy * dy + dz * dz;

            if (distSq > maxDistanceSq) return;

            matrices.pushPose();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);
            SanctuaryRenderer.render(region, matrices, context.consumers(), SanctuaryCComponents.PRISON.get(level).getStartTick(), (long) Minecraft.getInstance().gui.getGuiTicks(), SanctuaryCComponents.PRISON.get(level), player);
            matrices.popPose();
        });

        EntityRendererRegistry.register(SanctuaryEntities.DEFENSE_ENTITY, DefenseEntityRenderer::new);

        BlockRenderLayerMap.putBlocks(ChunkSectionLayer.CUTOUT,
                SanctuaryBlocks.REUSED_BEACON,
                SanctuaryBlocks.GILDED_GLASS,
                SanctuaryBlocks.GILDED_GLASS_PANE,
                SanctuaryBlocks.MODIFIED_BEACON,
                SanctuaryBlocks.MODIFIED_LEAVES);

        BlockEntityRenderers.register(SanctuaryBlockEntities.MODIFIED_BEACON_ENTITY, ModifiedBeaconRenderer::new);

        ParticleFactoryRegistry.getInstance().register(Sanctuary.SHOCKWAVE, ShockwaveParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(Sanctuary.SHOCKWAVEOS, ShockwaveParticleOS.Provider::new);
        ParticleFactoryRegistry.getInstance().register(Sanctuary.COLORED_ENCHANT, ColoredEnchantParticle.Provider::new);

        ScreenShakePacket.registerClientReceiver();

        StrangeEvents.clientEvents();
        MenuScreens.register(SanctuaryMenus.GLINT_TABLE, GlintTableScreen::new);

        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (player.getMainHandItem().getItem() instanceof BookOfDomination) {
                ClientPlayNetworking.send(new BookAttackPayload());
            }
            return false;
        });
    }
}
