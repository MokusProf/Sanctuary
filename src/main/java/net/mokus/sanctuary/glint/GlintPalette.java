package net.mokus.sanctuary.glint;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum GlintPalette implements StringRepresentable {
    NONE("none"),
    RAINBOW("rainbow", 0xFF0000, 0xFF7F00, 0xFFFF00, 0x00FF00, 0x0000FF, 0x4B0082, 0x9400D3),
    BI("bi", 0xD60270, 0x9B4F96, 0x0038A8),
    TRANS("trans", 0x5BCEFA, 0xF5A9B8, 0xFFFFFF),
    PAN("pan", 0xFF218C, 0xFFD800, 0x21B1FF),
    LESBIAN("lesbian", 0xD52D00, 0xEF7627, 0xFF9A56, 0xFFFFFF, 0xD162A4, 0xB55690, 0xA50062),
    NONBINARY("nonbinary", 0xFCF434, 0xFFFFFF, 0x9C59D1, 0x2C2C2C),
    ASEXUAL("asexual", 0x000000, 0xA3A3A3, 0xFFFFFF, 0x800080),
    GAY("gay", 0x078D70, 0x26CEAA, 0x98E8C1, 0xFFFFFF, 0x7BADE2, 0x5050CC, 0x3D1A78);

    public static final Codec<GlintPalette> CODEC = StringRepresentable.fromEnum(GlintPalette::values);
    public static final StreamCodec<ByteBuf, GlintPalette> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], GlintPalette::ordinal);

    private final String name;
    private final int[] colors;

    GlintPalette(String name, int... colors) {
        this.name = name;
        this.colors = colors;
    }

    public static GlintPalette fromItem(ItemStack stack) {
        if (stack.is(Items.NETHERITE_INGOT)) return RAINBOW;
        if (stack.is(Items.COPPER_INGOT)) return BI;
        if (stack.is(Items.IRON_INGOT)) return TRANS;
        if (stack.is(Items.GOLD_INGOT)) return PAN;
        if (stack.is(Items.DIAMOND)) return LESBIAN;
        if (stack.is(Items.EMERALD)) return NONBINARY;
        if (stack.is(Items.COAL)) return ASEXUAL;
        if (stack.is(Items.LAPIS_LAZULI)) return GAY;
        return NONE;
    }

    public int[] colors() {
        return colors;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}