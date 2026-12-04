package dev.mcsplit;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class Protocol {
    private Protocol() {}
    // One bounded request format. All authority and validation remain on the server.
    public record Request(int action, int value, boolean vulnerable) implements CustomPayload {
        public static final Id<Request> ID = new Id<>(Identifier.of("mcsplit", "request"));
        public static final PacketCodec<RegistryByteBuf, Request> CODEC = PacketCodec.of(
            (p, b) -> { b.writeVarInt(p.action); b.writeVarInt(p.value); b.writeBoolean(p.vulnerable); },
            b -> new Request(b.readVarInt(), b.readVarInt(), b.readBoolean()));
        public Id<? extends CustomPayload> getId() { return ID; }
    }
    public record Status(String json) implements CustomPayload {
        public static final Id<Status> ID = new Id<>(Identifier.of("mcsplit", "status"));
        public static final PacketCodec<RegistryByteBuf, Status> CODEC = PacketCodec.of(
            (p, b) -> b.writeString(p.json, 16384), b -> new Status(b.readString(16384)));
        public Id<? extends CustomPayload> getId() { return ID; }
    }
}
