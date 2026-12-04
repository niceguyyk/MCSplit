package dev.mcsplit.compat;

import io.wispforest.accessories.AccessoriesInternals;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.endec.NbtMapCarrier;
import io.wispforest.accessories.impl.AccessoriesEventHandler;
import io.wispforest.accessories.impl.AccessoriesHolderImpl;
import io.wispforest.accessories.networking.client.SyncEntireContainer;
import io.wispforest.endec.SerializationContext;
import io.wispforest.owo.serialization.RegistriesAttribute;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

final class AccessoriesCompat {
    private static SerializationContext context(ServerPlayerEntity player) {
        return SerializationContext.attributes(RegistriesAttribute.of(player.getRegistryManager()));
    }

    static NbtCompound capture(ServerPlayerEntity player) {
        var capability = AccessoriesCapability.get(player);
        var carrier = NbtMapCarrier.of();
        if (capability != null) ((AccessoriesHolderImpl) capability.getHolder()).write(carrier, context(player));
        return carrier.compoundTag().copy();
    }

    static void unequip(ServerPlayerEntity player) {
        var capability = AccessoriesCapability.get(player);
        if (capability == null) return;
        for (var container : capability.getContainers().values()) {
            var actual = container.getAccessories();
            var cosmetic = container.getCosmeticAccessories();
            for (int i = 0; i < actual.size(); i++) {
                actual.setPreviousItem(i, actual.getStack(i).copy());
                actual.setStack(i, ItemStack.EMPTY);
                cosmetic.setPreviousItem(i, cosmetic.getStack(i).copy());
                cosmetic.setStack(i, ItemStack.EMPTY);
            }
        }
        // Run the mod's real lifecycle, including nested accessories, events and attribute removal.
        AccessoriesEventHandler.onLivingEntityTick(player);
    }

    static void restore(ServerPlayerEntity player, NbtCompound data) {
        // A fresh holder prevents absent slots, cosmetics and invalid-item queues leaking across bodies.
        AccessoriesInternals.modifyHolder(player, previous -> new AccessoriesHolderImpl());
        var capability = AccessoriesCapability.get(player);
        if (capability == null) return;
        var holder = (AccessoriesHolderImpl) capability.getHolder();
        holder.init(capability);
        holder.read(new NbtMapCarrier(data.copy()), context(player));
        holder.init(capability);
        AccessoriesEventHandler.onLivingEntityTick(player);
        SyncEntireContainer.syncToAllTrackingAndSelf(player);
    }
}
