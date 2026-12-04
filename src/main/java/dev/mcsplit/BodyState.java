package dev.mcsplit;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Player-owned body data; authentication, UUID, permissions and advancements never move. */
public final class BodyState {
    private static final String[] KEYS = {"Inventory", "EnderItems", "SelectedItemSlot", "Health",
        "AbsorptionAmount", "foodLevel", "foodTickTimer", "foodSaturationLevel", "foodExhaustionLevel",
        "XpP", "XpLevel", "XpTotal", "XpSeed", "active_effects", "Fire", "Air", "FallDistance",
        "HurtTime", "DeathTime", "HurtByTimestamp", "attributes",
        "SpawnX", "SpawnY", "SpawnZ", "SpawnAngle", "SpawnDimension", "SpawnForced"};
    public static NbtCompound capture(ServerPlayerEntity player) {
        NbtCompound nbt = new NbtCompound();
        player.writeNbt(nbt);
        dev.mcsplit.compat.EquipmentCompat.capture(player, nbt);
        return nbt;
    }
    public static void apply(ServerPlayerEntity player, NbtCompound body) {
        player.stopUsingItem();
        player.stopFallFlying();
        player.setSprinting(false);
        player.setSneaking(false);
        NbtCompound merged = capture(player);
        for (String key : KEYS) {
            merged.remove(key);
            if (body.contains(key)) merged.put(key, body.get(key).copy());
        }
        player.clearStatusEffects();
        dev.mcsplit.compat.EquipmentCompat.beforeApply(player);
        player.getEnderChestInventory().clear();
        player.setSpawnPoint(net.minecraft.world.World.OVERWORLD, null, 0, false, false);
        player.readCustomDataFromNbt(merged);
        player.fallDistance = body.getFloat("FallDistance");
        player.setFireTicks(body.getShort("Fire"));
        player.setAir(body.getShort("Air"));
        player.setVelocity(Vec3d.ZERO);
        var pos = body.getList("Pos", NbtElement.DOUBLE_TYPE);
        var rot = body.getList("Rotation", NbtElement.FLOAT_TYPE);
        MinecraftServer server = player.getServer();
        Identifier dimension = Identifier.tryParse(body.getString("Dimension"));
        ServerWorld world = dimension == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, dimension));
        if (world == null) throw new IllegalStateException("Body dimension is unavailable");
        player.teleport(world, pos.getDouble(0), pos.getDouble(1), pos.getDouble(2), rot.getFloat(0), rot.getFloat(1));
        player.setHeadYaw(rot.getFloat(0));
        dev.mcsplit.compat.EquipmentCompat.restore(player, body);
        // Equipment may raise maximum health; restore health after its modifiers are installed.
        player.setHealth(body.getFloat("Health"));
        player.currentScreenHandler.sendContentUpdates();
        player.playerScreenHandler.syncState();
        player.networkHandler.sendPacket(new EntityAttributesS2CPacket(player.getId(), player.getAttributes().getAttributesToSend()));
        player.networkHandler.sendPacket(new HealthUpdateS2CPacket(player.getHealth(), player.getHungerManager().getFoodLevel(), player.getHungerManager().getSaturationLevel()));
        player.networkHandler.sendPacket(new ExperienceBarUpdateS2CPacket(player.experienceProgress, player.totalExperience, player.experienceLevel));
        player.networkHandler.sendPacket(new UpdateSelectedSlotS2CPacket(player.getInventory().selectedSlot));
        for (var effect : player.getStatusEffects())
            player.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(player.getId(), effect, false));
    }
}
