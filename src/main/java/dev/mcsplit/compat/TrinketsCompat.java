package dev.mcsplit.compat;

import com.google.common.collect.HashMultimap;
import dev.emi.trinkets.TrinketModifiers;
import dev.emi.trinkets.TrinketPlayerScreenHandler;
import dev.emi.trinkets.api.SlotAttributes;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketsApi;
import dev.emi.trinkets.api.event.TrinketEquipCallback;
import dev.emi.trinkets.api.event.TrinketUnequipCallback;
import dev.emi.trinkets.payload.SyncInventoryPayload;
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
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> component.writeToNbt(data, player.getRegistryManager()));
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
                TrinketUnequipCallback.EVENT.invoker().onUnequip(entry.stack(), entry.reference(), player);
                attributes(player, component, entry.reference(), entry.stack(), false);
            }
            component.clearModifiers();
            component.update();
            ((TrinketPlayerScreenHandler) player.playerScreenHandler).trinkets$updateTrinketSlots(false);
        });
    }

    public static void restore(ServerPlayerEntity player, NbtCompound data) {
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            component.readFromNbt(data.copy(), player.getRegistryManager());
            var equipped = new ArrayList<Equipped>();
            component.forEach((ref, stack) -> {
                if (!stack.isEmpty()) equipped.add(new Equipped(ref, stack.copy()));
            });
            for (Equipped entry : equipped) {
                TrinketsApi.getTrinket(entry.stack().getItem()).onEquip(entry.stack(), entry.reference(), player);
                TrinketEquipCallback.EVENT.invoker().onEquip(entry.stack(), entry.reference(), player);
                attributes(player, component, entry.reference(), entry.stack(), true);
            }
            var cache = ((TrinketsCacheAccessor) player).mcsplit$getTrinketsCache();
            cache.clear();
            Map<String, ItemStack> contents = new HashMap<>();
            Map<String, NbtCompound> inventories = new HashMap<>();
            component.forEach((ref, stack) -> {
                String key = ref.inventory().getSlotType().getId() + "/" + ref.index();
                cache.put(key, stack.copy());
                contents.put(key, stack.copy());
                inventories.put(ref.inventory().getSlotType().getId(), ref.inventory().getSyncTag());
            });
            ((TrinketPlayerScreenHandler) player.playerScreenHandler).trinkets$updateTrinketSlots(false);
            var packet = new SyncInventoryPayload(player.getId(), contents, inventories);
            for (ServerPlayerEntity recipient : PlayerLookup.tracking(player)) send(recipient, packet);
            send(player, packet);
            component.getTrackingUpdates().clear();
        });
    }

    private static void attributes(ServerPlayerEntity player, TrinketComponent component, SlotReference ref, ItemStack stack, boolean equip) {
        var modifiers = TrinketModifiers.get(stack, ref, player);
        var slots = HashMultimap.<String, EntityAttributeModifier>create();
        modifiers.asMap().forEach((attribute, entries) -> {
            if (attribute.value() instanceof SlotAttributes.SlotEntityAttribute slot) {
                slots.putAll(slot.slot, entries);
            } else {
                var instance = player.getAttributes().getCustomInstance(attribute);
                if (instance != null) for (var modifier : entries) {
                    instance.removeModifier(modifier.id());
                    if (equip) instance.addTemporaryModifier(modifier);
                }
            }
        });
        if (equip) component.addTemporaryModifiers(slots);
        else component.removeModifiers(slots);
    }

    private static void send(ServerPlayerEntity player, SyncInventoryPayload packet) {
        if (ServerPlayNetworking.canSend(player, packet.getId())) ServerPlayNetworking.send(player, packet);
    }
}
