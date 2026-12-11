package net.mokus.sanctuary.sanctuary.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mokus.sanctuary.Sanctuary;
import net.mokus.sanctuary.cardinalComponents.PrisonComponent;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;
import net.mokus.sanctuary.sanctuary.SanctuaryRegion;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SanctuaryRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/border/border.png");
    private static final float M = 2.0f;
    private static final int GROW_DURATION_TICKS = 20;
    private static final float BREATHE_AMPLITUDE = 0.25f;
    private static final int MODE_FADE_TICKS = 20;

    private static final Vector3f COLOR_1 = new Vector3f(0.39f,0.0f,1.0f);
    private static final Vector3f COLOR_2 = new Vector3f(1.0f,0.00f,0.55f);

    private static final Vector3f COLOR_3 = new Vector3f(1.0f, 0.0f, 0.0f);



    public static void render(SanctuaryRegion region, PoseStack matrices, MultiBufferSource consumers, Long startTick, Long time, PrisonComponent component, LocalPlayer player) {
        AABB fullBox = region.toBox();

        long elapsed = time - startTick;
        float progress = smoothstep(Mth.clamp((float) elapsed / GROW_DURATION_TICKS, 0f, 1f));

        int mode = component.getMode();

        Vec3 center = fullBox.getCenter();
        double halfX = (fullBox.getXsize() / 2.0) * progress;
        double halfY = (fullBox.getYsize() / 2.0) * progress;
        double halfZ = (fullBox.getZsize() / 2.0) * progress;

        AABB box = new AABB(
                center.x - halfX, center.y - halfY, center.z - halfZ,
                center.x + halfX, center.y + halfY, center.z + halfZ
        );

        VertexConsumer buffer = consumers.getBuffer(RenderTypes.entityTranslucent(TEXTURE, true));
        Matrix4f mat = matrices.last().pose();

        float dx = (float) box.getXsize();
        float dy = (float) box.getYsize();
        float dz = (float) box.getZsize();

        float t = (float) (0.5 + 0.5 * Math.sin(2 * Math.PI * (time / 20.0 * 0.25)));
        Vector3f color = new Vector3f(COLOR_1).lerp(mode == 2 ? COLOR_3 : COLOR_2, t);
        float fade = smoothstep(Mth.clamp((float) (time - component.getModeChangeTick()) / MODE_FADE_TICKS, 0f, 1f));
        float alpha = Mth.lerp(fade, modeAlpha(component.getPrevMode(), box, player), modeAlpha(mode, box, player));

        if (alpha <= 0f) return;

        Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);

        face(buffer, mat, 0, new Vec3(box.minX, box.minY, box.minZ), Z, Y, new Vec3(-1, 0, 0), dz, dy, color, alpha, time);
        face(buffer, mat, 1, new Vec3(box.maxX, box.minY, box.minZ), Z, Y, new Vec3( 1, 0, 0), dz, dy, color, alpha, time);
        face(buffer, mat, 2, new Vec3(box.minX, box.minY, box.minZ), X, Y, new Vec3(0, 0, -1), dx, dy, color, alpha, time);
        face(buffer, mat, 3, new Vec3(box.minX, box.minY, box.maxZ), X, Y, new Vec3(0, 0,  1), dx, dy, color, alpha, time);
        face(buffer, mat, 4, new Vec3(box.minX, box.maxY, box.minZ), X, Z, new Vec3(0,  1, 0), dx, dz, color, alpha, time);
        face(buffer, mat, 5, new Vec3(box.minX, box.minY, box.minZ), X, Z, new Vec3(0, -1, 0), dx, dz, color, alpha, time);
    }

    private static void face(VertexConsumer b, Matrix4f m, int faceId, Vec3 origin, Vec3 axisA, Vec3 axisB, Vec3 normal, float lenA, float lenB, Vector3f color, float alpha, long time) {
        int cellsA = (int) Math.ceil(lenA / M);
        int cellsB = (int) Math.ceil(lenB / M);

        for (int i = 0; i < cellsA; i++) {
            float a0 = i * M;
            float a1 = Math.min(a0 + M, lenA);

            for (int j = 0; j < cellsB; j++) {
                float b0 = j * M;
                float b1 = Math.min(b0 + M, lenB);

                float phase = hash(faceId, i, j) * Mth.TWO_PI;
                float speed = 0.04f + hash(i, j, faceId + 17) * 0.06f;
                float offset = BREATHE_AMPLITUDE * (0.5f + 0.5f * (float) Math.sin(time * speed + phase));

                vertex(b, m, origin, axisA, axisB, normal, a0, b0, offset, a0 / M, b0 / M, color, alpha);
                vertex(b, m, origin, axisA, axisB, normal, a0, b1, offset, a0 / M, b1 / M, color, alpha);
                vertex(b, m, origin, axisA, axisB, normal, a1, b1, offset, a1 / M, b1 / M, color, alpha);
                vertex(b, m, origin, axisA, axisB, normal, a1, b0, offset, a1 / M, b0 / M, color, alpha);
            }
        }
    }

    private static void vertex(VertexConsumer b, Matrix4f m,
                               Vec3 o, Vec3 ax, Vec3 bx, Vec3 n,
                               float a, float bb, float off, float u, float v, Vector3f color, float alpha) {
        float x = (float) (o.x + ax.x * a + bx.x * bb + n.x * off);
        float y = (float) (o.y + ax.y * a + bx.y * bb + n.y * off);
        float z = (float) (o.z + ax.z * a + bx.z * bb + n.z * off);

        b.addVertex(m, x, y, z).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0, 0, 1)
                .setColor(color.x, color.y, color.z, alpha);
    }

    private static float smoothstep(float t) {
        return t * t * (3f - 2f * t);
    }

    private static float hash(int a, int b, int c) {
        int h = (a * 73856093) ^ (b * 19349663) ^ (c * 83492791);
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return (h & 0xFFFF) / 65535f;
    }

    private static float modeAlpha(int mode, AABB box, LocalPlayer player) {
        return mode == 0 ? distanceAlpha(box, player.position()) : 1f;
    }

    public static float distanceAlpha(AABB box, Vec3 pos) {
        double outside = box.distanceToSqr(pos);
        double wallDist = outside > 0 ? Math.sqrt(outside) : Math.min(
                Math.min(pos.x - box.minX, box.maxX - pos.x),
                Math.min(Math.min(pos.y - box.minY, box.maxY - pos.y), Math.min(pos.z - box.minZ, box.maxZ - pos.z)));
        return Mth.clamp(1f - (float) ((wallDist - 5f) / 5f), 0f, 1f);
    }
}