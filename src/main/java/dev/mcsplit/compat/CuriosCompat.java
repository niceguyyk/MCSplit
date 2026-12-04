package dev.mcsplit.compat;

import dev.arakiel.curiosfabric.api.CuriosApi;
import dev.arakiel.curiosfabric.common.event.CuriosFabricEventHandler;
import dev.arakiel.curiosfabric.common.network.NetworkHandler;
import dev.arakiel.curiosfabric.common.network.server.sync.SPacketSyncCurios;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

final class CuriosCompat {
    static NbtCompound capture(ServerPlayerEntity player) {
        return CuriosApi.getCuriosInventory(player)
            .map(handler -> (NbtCompound) handler.writeTag().copy()).orElseGet(NbtCompound::new);
    }

    static void unequip(ServerPlayerEntity player) {
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            for (var container : handler.getCurios().values()) {
                for (var stacks : java.util.List.of(container.getStacks(), container.getCosmeticStacks())) {
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        stacks.setPreviousStackInSlot(i, stacks.getStackInSlot(i).copy());
                        stacks.setStackInSlot(i, ItemStack.EMPTY);
                    }
                }
            }
            CuriosFabricEventHandler.tick(player);
        });
    }

    static void restore(ServerPlayerEntity player, NbtCompound data) {
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            handler.readTag(data.copy());
            handler.reset();
            CuriosFabricEventHandler.tick(player);
            NetworkHandler.sendToTrackingAndSelf(player, new SPacketSyncCurios(player.getId(), handler.getCurios()));
        });
    }

    static NbtCompound legacy(NbtCompound body) {
        return body.getCompound("gemini_components").getCompound("curiosfabric:inventory");
    }
}
