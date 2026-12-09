package dev.mcsplit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.*;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import java.nio.file.*;
import java.util.*;

public final class SplitManager {
    public static final int MAX_BODIES = 8;
    private final MinecraftServer server;
    private final Map<UUID, Group> groups = new HashMap<>();
    private final Map<UUID, Long> lastRequest = new HashMap<>();
    private int ticks;
    public SplitManager(MinecraftServer server) { this.server = server; }
    static final class Slot {
        String name;
        NbtCompound state;
        IdlePlayer entity;
        Slot(String name, NbtCompound state) { this.name = name; this.state = state; }
    }
    static final class Group {
        final List<Slot> slots = new ArrayList<>();
        int active;
        int count = 1;
        boolean vulnerable;
    }
    private Path file(UUID owner) { return server.getSavePath(WorldSavePath.ROOT).resolve("mcsplit").resolve(owner + ".dat"); }
    private Group group(ServerPlayerEntity owner) {
        return groups.computeIfAbsent(owner.getUuid(), id -> {
            Group g = new Group();
            Path file = file(id);
            if (Files.exists(file)) {
                try {
                    NbtCompound data;
                    try (var input = new java.io.DataInputStream(new java.io.BufferedInputStream(new java.util.zip.GZIPInputStream(Files.newInputStream(file))))) {
                        data = NbtIo.read(input, new NbtTagSizeTracker(16L * 1024 * 1024));
                    }
                    NbtList list = data.getList("Bodies", NbtElement.COMPOUND_TYPE);
                    for (int i = 0; i < Math.min(list.size(), MAX_BODIES); i++) {
                        NbtCompound s = list.getCompound(i);
                        g.slots.add(new Slot(s.getString("Name"), s.getCompound("State")));
                    }
                    g.count = net.minecraft.util.math.MathHelper.clamp(data.getInt("Count"), 1, Math.max(1, g.slots.size()));
                    g.active = net.minecraft.util.math.MathHelper.clamp(data.getInt("Active"), 0, g.count - 1);
                    g.vulnerable = data.getBoolean("Vulnerable");
                } catch (Exception e) { throw new IllegalStateException("Cannot read MCSplit data; original file preserved", e); }
            }
            if (g.slots.isEmpty()) g.slots.add(new Slot(owner.getGameProfile().getName(), BodyState.capture(owner)));
            g.slots.get(g.active).state = BodyState.capture(owner);
            return g;
        });
    }
    public void join(ServerPlayerEntity owner) {
        if (owner instanceof IdlePlayer) return;
        try {
            for (Group existing : groups.values()) for (Slot slot : existing.slots)
                if (slot.entity != null) owner.networkHandler.sendPacket(PlayerListS2CPacket.entryFromPlayer(List.of(slot.entity)));
            Group g = group(owner);
            for (int i = 0; i < g.count; i++) if (i != g.active) spawn(owner, g, i);
            status(owner, "Ready");
        } catch (Exception e) { fail(owner, e); }
    }
    public void request(ServerPlayerEntity owner, Protocol.Request request) {
        if (owner instanceof IdlePlayer) return;
        long now = server.getTicks();
        if (request.action() != 0 && now - lastRequest.getOrDefault(owner.getUuid(), -100L) < 6) return;
        if (request.action() != 0) lastRequest.put(owner.getUuid(), now);
        try {
            Group g = group(owner);
            switch (request.action()) {
                case 0 -> { status(owner, "Ready"); return; }
                case 1 -> configure(owner, g, request.value(), request.vulnerable());
                case 2 -> switchTo(owner, g, (g.active + 1) % g.count);
                case 3 -> switchTo(owner, g, request.value());
                default -> throw new IllegalArgumentException("Unknown request");
            }
            save(owner, g);
            status(owner, "Ready");
        } catch (IllegalArgumentException | IllegalStateException e) {
            status(owner, e.getMessage());
        } catch (Exception e) { fail(owner, e); }
    }
    private void configure(ServerPlayerEntity owner, Group g, int count, boolean vulnerable) {
        if (count < 1 || count > MAX_BODIES) throw new IllegalArgumentException("Choose 1 to 8 players");
        if (!owner.isAlive() || owner.hasVehicle() || owner.isSleeping()) throw new IllegalStateException("Stand up and leave your vehicle first");
        long total = groups.values().stream().mapToLong(x -> x.count - 1).sum();
        if (total - (g.count - 1) + (count - 1) > 32) throw new IllegalStateException("Server limit: 32 extra bodies");
        if (g.active >= count) switchTo(owner, g, 0);
        while (g.slots.size() < count) {
            int index = g.slots.size();
            IdlePlayer empty = new IdlePlayer(server, owner.getServerWorld(), profile(owner, index, randomName()));
            empty.refreshPositionAndAngles(owner.getX(), owner.getY(), owner.getZ(), owner.getYaw(), owner.getPitch());
            empty.changeGameMode(owner.interactionManager.getGameMode());
            g.slots.add(new Slot(empty.getGameProfile().getName(), BodyState.capture(empty)));
        }
        for (int i = count; i < g.count; i++) remove(g.slots.get(i));
        g.count = count;
        g.vulnerable = vulnerable;
        for (int i = 0; i < count; i++) if (i != g.active) {
            spawn(owner, g, i);
            g.slots.get(i).entity.setInvulnerable(!vulnerable);
        }
    }
    private static String randomName() { return "Split_" + UUID.randomUUID().toString().substring(0, 8); }
    private GameProfile profile(ServerPlayerEntity owner, int index, String name) {
        UUID uuid = UUID.nameUUIDFromBytes(("MCSplit:" + owner.getUuid() + ":" + index).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new GameProfile(uuid, name);
    }
    private void spawn(ServerPlayerEntity owner, Group g, int index) {
        Slot slot = g.slots.get(index);
        if (slot.entity != null) return;
        var id = net.minecraft.util.Identifier.tryParse(slot.state.getString("Dimension"));
        ServerWorld world = id == null ? null : server.getWorld(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, id));
        if (world == null) throw new IllegalStateException("A saved body dimension is unavailable");
        IdlePlayer body = new IdlePlayer(server, world, profile(owner, index, slot.name));
        body.changeGameMode(owner.interactionManager.getGameMode());
        BodyState.apply(body, slot.state);
        body.setInvulnerable(!g.vulnerable);
        body.getHungerManager().setExhaustion(0);
        broadcast(PlayerListS2CPacket.entryFromPlayer(List.of(body)));
        world.onPlayerConnected(body);
        slot.entity = body;
    }
    private void remove(Slot slot) {
        if (slot.entity == null) return;
        slot.state = BodyState.capture(slot.entity);
        slot.entity.getServerWorld().removePlayer(slot.entity, Entity.RemovalReason.DISCARDED);
        broadcast(new PlayerRemoveS2CPacket(List.of(slot.entity.getUuid())));
        slot.entity = null;
    }
    private void broadcast(net.minecraft.network.packet.Packet<?> packet) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) player.networkHandler.sendPacket(packet);
    }
    private void switchTo(ServerPlayerEntity owner, Group g, int next) {
        if (next < 0 || next >= g.count) throw new IllegalArgumentException("Unknown body");
        if (next == g.active) return;
        if (!owner.isAlive() || owner.hasVehicle() || owner.isSleeping() || owner.isInTeleportationState())
            throw new IllegalStateException("You must be alive, awake and outside a vehicle to switch");
        Slot target = g.slots.get(next);
        if (target.entity != null && !target.entity.isAlive()) throw new IllegalStateException("That body is respawning; try again shortly");
        owner.closeHandledScreen();
        Slot previous = g.slots.get(g.active);
        NbtCompound outgoing = BodyState.capture(owner);
        remove(target);
        try { BodyState.apply(owner, target.state); }
        catch (RuntimeException e) { BodyState.apply(owner, outgoing); spawn(owner, g, next); throw e; }
        int old = g.active;
        previous.state = outgoing;
        g.active = next;
        spawn(owner, g, old);
        owner.sendMessage(Text.literal("MCSplit: " + target.name + " (" + (next + 1) + "/" + g.count + ")"), true);
    }
    public void tick() {
        ticks++;
        for (var entry : groups.entrySet()) {
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(entry.getKey());
            if (owner == null) continue;
            Group g = entry.getValue();
            for (int i = 0; i < g.count; i++) {
                Slot slot = g.slots.get(i);
                IdlePlayer body = slot.entity;
                if (body == null) continue;
                body.playerTick();
                if (!body.isAlive() && body.deathTime >= 20) {
                    ServerWorld respawnWorld = server.getWorld(body.getSpawnPointDimension());
                    var spawnPos = body.getSpawnPointPosition();
                    var respawn = respawnWorld == null || spawnPos == null ? Optional.<net.minecraft.util.math.Vec3d>empty()
                        : net.minecraft.entity.player.PlayerEntity.findRespawnPosition(respawnWorld, spawnPos, body.getSpawnAngle(), body.isSpawnForced(), false);
                    boolean validSpawn = respawn.isPresent();
                    if (!validSpawn) respawnWorld = server.getOverworld();
                    var pos = respawn.orElseGet(() -> net.minecraft.util.math.Vec3d.ofBottomCenter(server.getOverworld().getSpawnPos()).add(0, 0.1, 0));
                    IdlePlayer fresh = new IdlePlayer(server, respawnWorld, profile(owner, i, slot.name));
                    fresh.copyFrom(body, false);
                    if (validSpawn) fresh.setSpawnPoint(respawnWorld.getRegistryKey(), spawnPos, body.getSpawnAngle(), body.isSpawnForced(), false);
                    fresh.refreshPositionAndAngles(pos.x, pos.y, pos.z, body.getSpawnAngle(), 0);
                    remove(slot);
                    slot.state = BodyState.capture(fresh);
                    spawn(owner, g, i);
                }
            }
            if (ticks % 200 == 0) save(owner, g);
        }
    }
    public void leave(ServerPlayerEntity owner) {
        Group g = groups.get(owner.getUuid());
        if (g == null) return;
        for (Slot slot : g.slots) remove(slot);
        save(owner, g);
        groups.remove(owner.getUuid());
        lastRequest.remove(owner.getUuid());
    }
    public void saveAll() {
        for (var entry : groups.entrySet()) {
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(entry.getKey());
            if (owner != null) save(owner, entry.getValue());
        }
    }
    private void save(ServerPlayerEntity owner, Group g) {
        g.slots.get(g.active).state = BodyState.capture(owner);
        NbtCompound data = new NbtCompound();
        data.putInt("Version", 1); data.putInt("Count", g.count); data.putInt("Active", g.active);
        data.putBoolean("Vulnerable", g.vulnerable);
        NbtList list = new NbtList();
        for (Slot slot : g.slots) {
            if (slot.entity != null) slot.state = BodyState.capture(slot.entity);
            NbtCompound s = new NbtCompound(); s.putString("Name", slot.name); s.put("State", slot.state.copy()); list.add(s);
        }
        data.put("Bodies", list);
        try {
            Path path = file(owner.getUuid()); Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            NbtIo.writeCompressed(data, temp.toFile());
            if (Files.exists(path)) Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            try { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING); }
        } catch (Exception e) { fail(owner, e); }
    }
    private void fail(ServerPlayerEntity owner, Exception e) {
        MCSplit.LOGGER.error("MCSplit operation failed for {}", owner.getUuid(), e);
        owner.sendMessage(Text.literal("MCSplit failed. Check the server log; saved backups are preserved."), false);
    }
    public void status(ServerPlayerEntity owner, String message) {
        if (!ServerPlayNetworking.canSend(owner, Protocol.Status.ID)) return;
        Group g = groups.get(owner.getUuid());
        if (g == null) return;
        JsonObject json = new JsonObject();
        json.addProperty("count", g.count); json.addProperty("active", g.active);
        json.addProperty("vulnerable", g.vulnerable); json.addProperty("message", message);
        JsonArray names = new JsonArray();
        for (int i = 0; i < g.count; i++) names.add(g.slots.get(i).name);
        json.add("names", names);
        ServerPlayNetworking.send(owner, Protocol.Status.ID, new Protocol.Status(json.toString()).buffer());
    }
}
