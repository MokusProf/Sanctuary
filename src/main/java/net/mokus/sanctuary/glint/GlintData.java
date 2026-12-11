package net.mokus.sanctuary.glint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.mokus.sanctuary.util.SimpleText;

import java.util.List;

public record GlintData(DyeColor color, int type, GlintPalette palette, List<DyeColor> extra) {
    public static final Codec<GlintData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                    DyeColor.CODEC.fieldOf("color").forGetter(GlintData::color),
                    Codec.intRange(0, 4).optionalFieldOf("type", 0).forGetter(GlintData::type),
                    GlintPalette.CODEC.optionalFieldOf("palette", GlintPalette.NONE).forGetter(GlintData::palette),
                    DyeColor.CODEC.listOf(0, 2).optionalFieldOf("extra", List.of()).forGetter(GlintData::extra))
            .apply(inst, GlintData::new));

    public static final StreamCodec<ByteBuf, GlintData> STREAM_CODEC = StreamCodec.composite(
            DyeColor.STREAM_CODEC, GlintData::color,
            ByteBufCodecs.VAR_INT, GlintData::type,
            GlintPalette.STREAM_CODEC, GlintData::palette,
            DyeColor.STREAM_CODEC.apply(ByteBufCodecs.list(2)), GlintData::extra,
            GlintData::new);

    public GlintData(DyeColor color, int type) {
        this(color, type, GlintPalette.NONE, List.of());
    }

    public GlintData(DyeColor color, int type, GlintPalette palette) {
        this(color, type, palette, List.of());
    }

    public int rgb() {
        if (palette != GlintPalette.NONE) {
            return SimpleText.getMovingColor(palette.colors());
        }
        int first = color.getTextureDiffuseColor() & 0xFFFFFF;
        if (extra.isEmpty()) {
            return first;
        }
        int[] colors = new int[extra.size() + 1];
        colors[0] = first;
        for (int i = 0; i < extra.size(); i++) {
            colors[i + 1] = extra.get(i).getTextureDiffuseColor() & 0xFFFFFF;
        }
        return SimpleText.getMovingColor(colors);
    }
}