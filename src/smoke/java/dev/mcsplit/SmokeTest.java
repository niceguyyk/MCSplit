package dev.mcsplit;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;
import java.util.UUID;
import java.nio.file.Files;

public final class SmokeTest implements ModInitializer {
    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    @Override public void onInitialize() {
        if (!Boolean.getBoolean("mcsplit.smoke")) return;
        EquipmentTest.initialize();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.execute(() -> run(server)));
    }
    private void run(MinecraftServer server) {
        try {
            var profile = new GameProfile(UUID.randomUUID(), "SmokeOwner");
            ServerPlayerEntity owner = new ServerPlayerEntity(server, server.getOverworld(), profile);
            owner.networkHandler = new ServerPlayNetworkHandler(server, new IdlePlayer.SilentConnection(), owner) {
                @Override public void tick() {}
                @Override public void sendPacket(Packet<?> packet) {}
            };
            owner.refreshPositionAndAngles(0.5, 100, 0.5, 0, 0);
            server.getPlayerManager().getPlayerList().add(owner);
            ((dev.mcsplit.smoke.PlayerManagerAccessor) server.getPlayerManager()).mcsplit$getPlayers().put(owner.getUuid(), owner);
            server.getOverworld().onPlayerConnected(owner);
            SplitManager manager = MCSplit.manager();
            owner.getInventory().setStack(0, new ItemStack(Items.DIAMOND, 7));
            owner.getEnderChestInventory().setStack(0, new ItemStack(Items.EMERALD, 4));
            owner.setHealth(13);
            owner.getHungerManager().setFoodLevel(9);
            owner.setExperienceLevel(12);
            EquipmentTest.equip(owner, Items.DIAMOND, Items.EMERALD);
            EquipmentTest.check(owner, Items.DIAMOND, Items.EMERALD);
            NbtCompound legacy = BodyState.capture(owner);
            if (!EquipmentTest.curios()) legacy.remove("MCSplitEquipment");
            BodyState.apply(owner, legacy);
            EquipmentTest.check(owner, Items.DIAMOND, Items.EMERALD);
            manager.join(owner);
            manager.request(owner, new Protocol.Request(1, 3, false));
            check(server.getOverworld().getPlayers().size() == 3, "three world players");
            next(server, () -> {
                manager.request(owner, new Protocol.Request(3, 1, false));
                check(owner.getInventory().getStack(0).isEmpty(), "new inventory must be empty");
                check(owner.getEnderChestInventory().getStack(0).isEmpty(), "new ender chest must be empty");
                EquipmentTest.check(owner, Items.AIR, Items.AIR);
                EquipmentTest.equip(owner, Items.GOLD_INGOT, Items.IRON_INGOT);
                owner.getInventory().setStack(0, new ItemStack(Items.APPLE, 3));
                owner.teleport(server.getWorld(World.NETHER), 10, 90, 10, 90, 0);
                owner.onTeleportationDone();
                next(server, () -> {
                    manager.request(owner, new Protocol.Request(3, 0, false));
                    check(owner.getInventory().getStack(0).isOf(Items.DIAMOND) && owner.getInventory().getStack(0).getCount() == 7, "original inventory restored without duplication");
                    check(owner.getEnderChestInventory().getStack(0).isOf(Items.EMERALD), "original ender chest restored");
                    check(owner.experienceLevel == 12, "experience restored");
                    check(owner.getHealth() == 13 && owner.getHungerManager().getFoodLevel() == 9, "health and hunger restored");
                    check(owner.getServerWorld() == server.getOverworld(), "dimension restored");
                    EquipmentTest.check(owner, Items.DIAMOND, Items.EMERALD);
                    owner.onTeleportationDone();
                    manager.leave(owner);
                    check(server.getWorld(World.NETHER).getPlayers().isEmpty(), "no orphan in other dimension");
                    check(server.getOverworld().getPlayers().size() == 1, "logout cleans idle bodies");
                    manager.join(owner);
                    check(server.getWorld(World.NETHER).getPlayers().size() == 1, "saved extra body restored across reload");
                    next(server, () -> {
                        manager.request(owner, new Protocol.Request(3, 1, false));
                        check(owner.getInventory().getStack(0).isOf(Items.APPLE) && owner.getInventory().getStack(0).getCount() == 3, "second body inventory persisted");
                        check(owner.getServerWorld() == server.getWorld(World.NETHER), "second body dimension persisted");
                        EquipmentTest.check(owner, Items.GOLD_INGOT, Items.IRON_INGOT);
                        owner.onTeleportationDone();
                        var idle = server.getOverworld().getPlayers().stream().filter(p -> p instanceof IdlePlayer).findFirst().orElseThrow();
                        int oldId = idle.getId();
                        var respawnBlock = new net.minecraft.util.math.BlockPos(4, 100, 4);
                        server.getOverworld().setBlockState(respawnBlock.down(), net.minecraft.block.Blocks.STONE.getDefaultState());
                        server.getOverworld().setBlockState(respawnBlock, net.minecraft.block.Blocks.AIR.getDefaultState());
                        server.getOverworld().setBlockState(respawnBlock.up(), net.minecraft.block.Blocks.AIR.getDefaultState());
                        idle.setSpawnPoint(World.OVERWORLD, new net.minecraft.util.math.BlockPos(4, 100, 4), 45, true, false);
                        idle.getInventory().setStack(5, new ItemStack(Items.REDSTONE, 2));
                        idle.getEnderChestInventory().setStack(5, new ItemStack(Items.LAPIS_LAZULI, 3));
                        server.getOverworld().getGameRules().get(net.minecraft.world.GameRules.KEEP_INVENTORY).set(true, server);
                        idle.setHealth(0); idle.deathTime = 19;
                        next(server, () -> {
                        var respawned = server.getOverworld().getPlayers().stream().filter(p -> p instanceof IdlePlayer && p.getUuid().equals(idle.getUuid())).findFirst().orElseThrow();
                        check(respawned.getId() != oldId && respawned.isAlive(), "idle body respawned");
                        check(respawned.getInventory().getStack(5).isOf(Items.REDSTONE), "respawn honors keepInventory");
                        check(respawned.getEnderChestInventory().getStack(5).getCount() == 3, "respawn keeps ender chest");
                        check(respawned.getSpawnPointPosition().equals(new net.minecraft.util.math.BlockPos(4, 100, 4)), "respawn point preserved");
                        server.getOverworld().getGameRules().get(net.minecraft.world.GameRules.KEEP_INVENTORY).set(false, server);
                        manager.leave(owner);
                        ((dev.mcsplit.smoke.PlayerManagerAccessor) server.getPlayerManager()).mcsplit$getPlayers().remove(owner.getUuid());
                        server.getPlayerManager().getPlayerList().remove(owner);
                        owner.getServerWorld().removePlayer(owner, net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                        Files.writeString(java.nio.file.Path.of("smoke-result.txt"), "PASS: world entities, inventory isolation, ender chests, health, hunger, experience, dimension switching, persistence, idle respawn, keepInventory, respawn points, logout cleanup; equipment backend=" + (EquipmentTest.curios() ? "Curios Fabric" : EquipmentTest.accessories() ? "Accessories" : "none") + (EquipmentTest.trinkets() ? " + Trinkets" : "") + " (functional/cosmetic slots, item NBT, render flags, empty bodies, save/reload)\n");
                        System.out.println("MCSPLIT_SMOKE_PASS");
                        server.stop(false);
                        });
                    });
                });
            });
        } catch (Throwable e) { failed(server, e); }
    }
    private static void next(MinecraftServer server, Throwing task) {
        final int start = server.getTicks();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (s == server && s.getTicks() == start + 8) try { task.run(); } catch (Throwable e) { failed(server, e); }
        });
    }
    @FunctionalInterface interface Throwing { void run() throws Exception; }
    private static void failed(MinecraftServer server, Throwable e) {
        e.printStackTrace();
        try { Files.writeString(java.nio.file.Path.of("smoke-result.txt"), "FAIL: " + e); } catch (Exception ignored) {}
        server.stop(false);
    }
}
