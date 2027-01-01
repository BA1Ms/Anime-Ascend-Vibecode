package com.example.animeascend;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server request. kind is "hero", "unlock" or "use". */
public record Action(String kind, String id) implements CustomPacketPayload {
    public static final Type<Action> TYPE = new Type<>(Identifier.fromNamespaceAndPath(AnimeAscend.ID, "action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, Action::kind,
        ByteBufCodecs.STRING_UTF8, Action::id,
        Action::new);

    @Override
    public Type<Action> type() { return TYPE; }
}
