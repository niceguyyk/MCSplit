package dev.mcsplit.compat;

import com.google.common.collect.HashMultimap;
import dev.emi.trinkets.TrinketPlayerScreenHandler;
import dev.emi.trinkets.api.SlotAttributes;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketsApi;
import dev.mcsplit.mixin.TrinketsCacheAccessor;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public final class TrinketsCompat {
    private record Equipped(SlotReference reference, ItemStack stack) {}

    public static NbtCompound capture(ServerPlayerEntity player) {
        NbtCompound data = new NbtCompound();
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> component.writeToNbt(data));
        return data;
    }

    public static void unequip(ServerPlayerEntity player) {
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            var equipped = new ArrayList<Equipped>();
            component.forEach((ref, stack) -> {
                if (!stack.isEmpty()) equipped.add(new Equipped(ref, stack.copy()));
                ref.inventory().setStack(ref.index(), ItemStack.EMPTY);
            });
            ((TrinketsCacheAccessor) player).mcsplit$getTrinketsCache().clear();
            for (Equipped entry : equipped) {
                TrinketsApi.getTrinket(entry.stack().getItem()).onUnequip(entry.stack(), entry.reference(), player);
                attributes(player, component, entry.reference(), entry.stack(), false);
            }
            component.clearModifiers();
            component.update();
            ((TrinketPlayerScreenHandler) player.playerScreenHandler).trinkets$updateTrinketSlots(false);
        });
    }

    public static void restore(ServerPlayerEntity player, NbtCompound data) {
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            component.readFromNbt(data.copy());
            var equipped = new ArrayList<Equipped>();
            component.forEach((ref, stack) -> {
                if (!stack.isEmpty()) equipped.add(new Equipped(ref, stack.copy()));
            });
            for (Equipped entry : equipped) {
                TrinketsApi.getTrinket(entry.stack().getItem()).onEquip(entry.stack(), entry.reference(), player);
                attributes(player, component, entry.reference(), entry.stack(), true);
            }
            var cache = ((TrinketsCacheAccessor) player).mcsplit$getTrinketsCache();
            cache.clear();
            NbtCompound contents = new NbtCompound();
            NbtCompound inventories = new NbtCompound();
            component.forEach((ref, stack) -> {
                String key = slotId(ref) + "/" + ref.index();
                cache.put(key, stack.copy());
                contents.put(key, stack.writeNbt(new NbtCompound()));
                inventories.put(slotId(ref), ref.inventory().getSyncTag());
            });
            ((TrinketPlayerScreenHandler) player.playerScreenHandler).trinkets$updateTrinketSlots(false);
            for (ServerPlayerEntity recipient : PlayerLookup.tracking(player)) send(recipient, player.getId(), contents, inventories);
            send(player, player.getId(), contents, inventories);
            component.getTrackingUpdates().clear();
        });
    }

    private static void attributes(ServerPlayerEntity player, TrinketComponent component, SlotReference ref, ItemStack stack, boolean equip) {
        var modifiers = TrinketsApi.getTrinket(stack.getItem()).getModifiers(stack, ref, player, SlotAttributes.getUuid(ref));
        var slots = HashMultimap.<String, EntityAttributeModifier>create();
        modifiers.asMap().forEach((attribute, entries) -> {
            if (attribute instanceof SlotAttributes.SlotEntityAttribute slot) {
                slots.putAll(slot.slot, entries);
            } else {
                var instance = player.getAttributes().getCustomInstance(attribute);
                if (instance != null) for (var modifier : entries) {
                    instance.removeModifier(modifier.getId());
                    if (equip) instance.addTemporaryModifier(modifier);
                }
            }
        });
        if (equip) component.addTemporaryModifiers(slots);
        else component.removeModifiers(slots);
    }

    private static String slotId(SlotReference ref) {
        return ref.inventory().getSlotType().getGroup() + "/" + ref.inventory().getSlotType().getName();
    }

    private static void send(ServerPlayerEntity recipient, int entityId, NbtCompound contents, NbtCompound inventories) {
        var channel = dev.emi.trinkets.TrinketsNetwork.SYNC_INVENTORY;
        if (!ServerPlayNetworking.canSend(recipient, channel)) return;
        var buffer = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        buffer.writeInt(entityId); buffer.writeNbt(inventories); buffer.writeNbt(contents);
        ServerPlayNetworking.send(recipient, channel, buffer);
    }
}
