package dev.mcsplit;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public final class Protocol {
    private Protocol() {}
    public record Request(int action, int value, boolean vulnerable) {
        public static final Identifier ID = new Identifier("mcsplit", "request");
        public PacketByteBuf buffer() {
            var buffer = PacketByteBufs.create();
            buffer.writeVarInt(action); buffer.writeVarInt(value); buffer.writeBoolean(vulnerable);
            return buffer;
        }
        public static Request read(PacketByteBuf buffer) {
            return new Request(buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
        }
    }
    public record Status(String json) {
        public static final Identifier ID = new Identifier("mcsplit", "status");
        public PacketByteBuf buffer() { return PacketByteBufs.create().writeString(json, 16384); }
    }
}
