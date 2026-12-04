package dev.mcsplit;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;
import net.minecraft.server.world.ServerWorld;

/** A server-owned player body, with no socket and no Mojang session. */
public final class IdlePlayer extends ServerPlayerEntity {
    public IdlePlayer(MinecraftServer server, ServerWorld world, GameProfile profile) {
        super(server, world, profile, SyncedClientOptions.createDefault());
        networkHandler = new ServerPlayNetworkHandler(server, new SilentConnection(), this,
            ConnectedClientData.createDefault(profile, false)) {
                @Override public void tick() {} // No keep-alive or movement acknowledgements for idle bodies.
                @Override public void sendPacket(Packet<?> packet) {}
            };
    }
    public static final class SilentConnection extends ClientConnection {
        public SilentConnection() { super(NetworkSide.SERVERBOUND); }
        @Override public boolean isOpen() { return true; }
        @Override public void flush() {}
        @Override public void send(Packet<?> packet) {}
        @Override public void send(Packet<?> packet, PacketCallbacks callbacks) {}
        @Override public void send(Packet<?> packet, PacketCallbacks callbacks, boolean flush) {}
    }
}
