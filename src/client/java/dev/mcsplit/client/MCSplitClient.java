package dev.mcsplit.client;

import com.google.gson.JsonParser;
import dev.mcsplit.Protocol;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public final class MCSplitClient implements ClientModInitializer {
    public static int count = 1, active;
    public static boolean vulnerable;
    public static List<String> names = List.of("Player");
    public static String message = "Waiting for the server...";
    public static boolean requireLeftAlt = false;
    public static boolean showHud = true;
    public static int switchKey = GLFW.GLFW_KEY_RIGHT_ALT;
    @Override public void onInitializeClient() {
        ClientSettings.load();
        ClientPlayNetworking.registerGlobalReceiver(Protocol.Status.ID, (client, handler, buffer, sender) -> {
            String payload = buffer.readString(16384);
            client.execute(() -> {
            var json = JsonParser.parseString(payload).getAsJsonObject();
            count = json.get("count").getAsInt(); active = json.get("active").getAsInt();
            vulnerable = json.get("vulnerable").getAsBoolean(); message = json.get("message").getAsString();
            List<String> received = new ArrayList<>();
            json.getAsJsonArray("names").forEach(n -> received.add(n.getAsString())); names = List.copyOf(received);
            if (client.currentScreen instanceof SplitScreen screen) screen.received();
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> { count = 1; active = 0; names = List.of("Player"); message = "Waiting for the server..."; });
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((draw, tick) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (showHud && client.player != null && !client.options.hudHidden && count > 1) {
                String name = active < names.size() ? names.get(active) : "Player";
                draw.drawTextWithShadow(client.textRenderer, "MCSplit  " + (active + 1) + "/" + count + "  " + name, 8, 8, 0x80EDAE);
            }
        });
    }
    public static boolean supported() { return MinecraftClient.getInstance().getNetworkHandler() != null && ClientPlayNetworking.canSend(Protocol.Request.ID); }
    public static boolean usesLeftAltModifier() { return requireLeftAlt && switchKey != GLFW.GLFW_KEY_LEFT_ALT; }
    public static String keyName() {
        if (switchKey == GLFW.GLFW_KEY_RIGHT_ALT) return "Right Alt";
        if (switchKey == GLFW.GLFW_KEY_LEFT_ALT) return "Left Alt";
        return InputUtil.fromKeyCode(switchKey, 0).getLocalizedText().getString();
    }
    public static void send(int action, int value, boolean damage) { if (supported()) ClientPlayNetworking.send(Protocol.Request.ID, new Protocol.Request(action, value, damage).buffer()); }
}
