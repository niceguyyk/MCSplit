package dev.mcsplit.compat;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.server.network.ServerPlayerEntity;
import top.theillusivec4.curios.common.slot.CosmeticStore;
import top.theillusivec4.curios.common.slot.CosmeticSync;
import top.theillusivec4.curios.common.network.CuriosNetwork;

final class CuriosCompat {
    static NbtCompound capture(ServerPlayerEntity player) {
        NbtCompound data = new NbtCompound();
        var slots = CosmeticStore.get(player.getServer()).view().get(player.getUuid());
        if (slots != null) slots.forEach((key, slot) -> {
            NbtCompound tag = new NbtCompound();
            NbtList cosmetics = new NbtList(), renders = new NbtList();
            slot.cosmetics.forEach(stack -> cosmetics.add(stack.writeNbt(new NbtCompound())));
            slot.renders.forEach(render -> renders.add(NbtByte.of(render)));
            tag.put("Cosmetics", cosmetics); tag.put("Renders", renders); data.put(key, tag);
        });
        return data;
    }

    static void unequip(ServerPlayerEntity player) {
        var store = CosmeticStore.get(player.getServer());
        var slots = store.view().get(player.getUuid());
        if (slots != null) slots.values().forEach(slot -> slot.resize(0));
        store.markDirty();
    }

    static void restore(ServerPlayerEntity player, NbtCompound data) {
        var store = CosmeticStore.get(player.getServer());
        for (String key : data.getKeys()) {
            var tag = data.getCompound(key);
            var cosmetics = tag.getList("Cosmetics", NbtElement.COMPOUND_TYPE);
            var renders = tag.getList("Renders", NbtElement.BYTE_TYPE);
            int size = Math.max(cosmetics.size(), renders.size());
            var slot = store.slot(player.getUuid(), key, size);
            for (int i = 0; i < size; i++) {
                slot.cosmetics.set(i, i < cosmetics.size() ? ItemStack.fromNbt(cosmetics.getCompound(i)) : ItemStack.EMPTY);
                slot.renders.set(i, i >= renders.size() || ((NbtByte) renders.get(i)).byteValue() != 0);
            }
        }
        store.markDirty();
        NbtCompound root = store.writeNbt(new NbtCompound());
        for (var recipient : player.getServer().getPlayerManager().getPlayerList()) {
            if (ServerPlayNetworking.canSend(recipient, CosmeticSync.CHANNEL))
                ServerPlayNetworking.send(recipient, CosmeticSync.CHANNEL, PacketByteBufs.create().writeNbt(root));
        }
        if (ServerPlayNetworking.canSend(player, CuriosNetwork.RENDER_STATES)) CuriosNetwork.sendRenderStates(player);
    }
}
