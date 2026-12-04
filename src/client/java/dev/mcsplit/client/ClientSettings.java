package dev.mcsplit.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

final class ClientSettings {
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("mcsplit-client.json"); }
    static void load() {
        if (!Files.exists(file())) return;
        try {
            var json = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            if (json.has("requireLeftAlt")) MCSplitClient.requireLeftAlt = json.get("requireLeftAlt").getAsBoolean();
            if (json.has("showHud")) MCSplitClient.showHud = json.get("showHud").getAsBoolean();
            if (json.has("switchKey")) MCSplitClient.switchKey = Math.clamp(json.get("switchKey").getAsInt(), 32, 348);
            // Upgrade the old default AltGr + S to Right Alt alone; retain custom keys.
            if (!json.has("requireLeftAlt") && json.has("requireAltGr")) {
                if (json.get("requireAltGr").getAsBoolean() && MCSplitClient.switchKey == org.lwjgl.glfw.GLFW.GLFW_KEY_S)
                    MCSplitClient.switchKey = org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_ALT;
                save();
            }
        } catch (Exception e) { dev.mcsplit.MCSplit.LOGGER.warn("Cannot load client settings", e); }
    }
    static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("requireLeftAlt", MCSplitClient.requireLeftAlt); json.addProperty("showHud", MCSplitClient.showHud);
        json.addProperty("switchKey", MCSplitClient.switchKey);
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), json.toString()); }
        catch (Exception e) { dev.mcsplit.MCSplit.LOGGER.warn("Cannot save client settings", e); }
    }
}
