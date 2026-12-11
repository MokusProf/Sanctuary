package net.mokus.sanctuary.glint;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.*;
import net.minecraft.resources.Identifier;
import net.mokus.sanctuary.Sanctuary;

public class SanctuaryGlint {
    private static final Identifier BASE = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/misc/glint_base.png");
    private static final Identifier GLINT_1 = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/misc/glint_1.png");
    private static final Identifier GLINT_2 = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/misc/glint_2.png");
    private static final Identifier GLINT_3 = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/misc/glint_3.png");
    private static final Identifier GLINT_4 = Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "textures/misc/glint_4.png");

    public static int marker;

    private static RenderPipeline pipeline(String name, String fragment, DepthTestFunction depth) {
        return RenderPipelines.register(
                RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET, RenderPipelines.FOG_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
                        .withLocation(Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "pipeline/" + name))
                        .withVertexShader(Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "core/sheen_glint"))
                        .withFragmentShader(Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "core/" + fragment))
                        .withSampler("Sampler0")
                        .withDepthWrite(false)
                        .withCull(false)
                        .withDepthTestFunction(depth)
                        .withBlend(BlendFunction.GLINT)
                        .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
                        .build());
    }

    public static final RenderPipeline PIPELINE = pipeline("sheen_glint", "sheen_glint", DepthTestFunction.EQUAL_DEPTH_TEST);
    public static final RenderPipeline PIPELINE_LEQUAL = pipeline("sheen_glint_lequal", "sheen_glint", DepthTestFunction.LEQUAL_DEPTH_TEST);

    private static RenderType type(String name, RenderPipeline pipeline, Identifier texture, TextureTransform transform) {
        return RenderType.create(
                name,
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", texture)
                        .setTextureTransform(transform)
                        .sortOnUpload()
                        .createRenderSetup());
    }

    private static RenderType armour(String name, RenderPipeline pipeline, Identifier texture, TextureTransform transform) {
        return RenderType.create(
                name,
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", texture)
                        .setTextureTransform(transform)
                        .sortOnUpload()
                        .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                        .createRenderSetup());
    }

    public static final RenderType SHEEN = type("sheen_glint", PIPELINE, BASE, TextureTransform.GLINT_TEXTURING);
    public static final RenderType SHEEN_1 = type("sheen_1_glint", PIPELINE, GLINT_1, TextureTransform.GLINT_TEXTURING);
    public static final RenderType SHEEN_2 = type("sheen_2_glint", PIPELINE, GLINT_2, TextureTransform.GLINT_TEXTURING);
    public static final RenderType SHEEN_3 = type("sheen_3_glint", PIPELINE, GLINT_3, TextureTransform.GLINT_TEXTURING);
    public static final RenderType SHEEN_4 = type("sheen_4_glint", PIPELINE, GLINT_4, TextureTransform.GLINT_TEXTURING);

    private static final RenderType[] TYPES = {SHEEN, SHEEN_1, SHEEN_2, SHEEN_3, SHEEN_4};

    private static final RenderType[] ENTITY_TYPES = {
            type("sheen_entity", PIPELINE_LEQUAL, BASE, TextureTransform.ENTITY_GLINT_TEXTURING),
            type("sheen_1_entity", PIPELINE_LEQUAL, GLINT_1, TextureTransform.ENTITY_GLINT_TEXTURING),
            type("sheen_2_entity", PIPELINE_LEQUAL, GLINT_2, TextureTransform.ENTITY_GLINT_TEXTURING),
            type("sheen_3_entity", PIPELINE_LEQUAL, GLINT_3, TextureTransform.ENTITY_GLINT_TEXTURING),
            type("sheen_4_entity", PIPELINE_LEQUAL, GLINT_4, TextureTransform.ENTITY_GLINT_TEXTURING)
    };

    private static final RenderType[] ARMOR_TYPES = {
            armour("sheen_armor", PIPELINE, BASE, TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING),
            armour("sheen_1_armor", PIPELINE, GLINT_1, TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING),
            armour("sheen_2_armor", PIPELINE, GLINT_2, TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING),
            armour("sheen_3_armor", PIPELINE, GLINT_3, TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING),
            armour("sheen_4_armor", PIPELINE, GLINT_4, TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
    };

    public static RenderType get(int type) {
        return TYPES[type];
    }

    public static RenderType getEntity(int type) {
        return ENTITY_TYPES[type > 4 ? 0 : type];
    }

    public static RenderType getArmor(int type) {
        return ARMOR_TYPES[type > 4 ? 0 : type];
    }

    public static void init() {
    }

    public record Tint(VertexConsumer delegate, int argb) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            delegate.setColor(argb);
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            delegate.setColor(argb);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float f) {
            delegate.setLineWidth(f);
            return this;
        }
    }
}