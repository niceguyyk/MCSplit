package dev.mcsplit;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MCSplit implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("mcsplit");
    private static SplitManager manager;
    public static SplitManager manager() { return manager; }
    @Override public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> manager = new SplitManager(server));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> manager.saveAll());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> manager = null);
        ServerTickEvents.END_SERVER_TICK.register(server -> manager.tick());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> manager.join(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> manager.leave(handler.player));
        ServerPlayNetworking.registerGlobalReceiver(Protocol.Request.ID,
            (server, player, handler, buffer, sender) -> {
                Protocol.Request request = Protocol.Request.read(buffer);
                server.execute(() -> manager.request(player, request));
            });
    }
}
