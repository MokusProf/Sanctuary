package net.mokus.sanctuary.networking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.mokus.sanctuary.Sanctuary;

public record BookAttackPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BookAttackPayload> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "book_attack"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BookAttackPayload> CODEC = StreamCodec.unit(new BookAttackPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}