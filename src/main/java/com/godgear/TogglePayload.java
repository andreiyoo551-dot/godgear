package com.godgear;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TogglePayload() implements CustomPacketPayload {
    public static final TogglePayload INSTANCE = new TogglePayload();
    public static final CustomPacketPayload.Type<TogglePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("godgear", "toggle"));
    public static final StreamCodec<FriendlyByteBuf, TogglePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
