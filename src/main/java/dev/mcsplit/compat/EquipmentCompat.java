package dev.mcsplit.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public final class EquipmentCompat {
    private static final String KEY = "MCSplitEquipment";
    private static final boolean CURIOS = FabricLoader.getInstance().isModLoaded("curiosfabric");
    private static final boolean ACCESSORIES = FabricLoader.getInstance().isModLoaded("accessories");
    private static final boolean TRINKETS = !CURIOS && FabricLoader.getInstance().isModLoaded("trinkets") && !FabricLoader.getInstance().isModLoaded("tclayer");
    private EquipmentCompat() {}

    public static void capture(ServerPlayerEntity player, NbtCompound body) {
        NbtCompound equipment = new NbtCompound();
        if (CURIOS) equipment.put("curiosfabric", CuriosCompat.capture(player));
        else if (ACCESSORIES) equipment.put("accessories", AccessoriesCompat.capture(player));
        if (TRINKETS) equipment.put("trinkets", TrinketsCompat.capture(player));
        body.put(KEY, equipment);
    }

    public static void beforeApply(ServerPlayerEntity player) {
        if (CURIOS) CuriosCompat.unequip(player);
        else if (ACCESSORIES) AccessoriesCompat.unequip(player);
        if (TRINKETS) TrinketsCompat.unequip(player);
    }

    public static void restore(ServerPlayerEntity player, NbtCompound body) {
        NbtCompound equipment = body.getCompound(KEY);
        if (CURIOS) CuriosCompat.restore(player, equipment.contains("curiosfabric")
            ? equipment.getCompound("curiosfabric") : CuriosCompat.legacy(body));
        else if (ACCESSORIES) AccessoriesCompat.restore(player, equipment.contains("accessories")
            ? equipment.getCompound("accessories") : body.getCompound("fabric:attachments").getCompound("accessories:inventory_holder"));
        if (TRINKETS) TrinketsCompat.restore(player, equipment.contains("trinkets")
            ? equipment.getCompound("trinkets") : body.getCompound("cardinal_components").getCompound("trinkets:trinkets"));
    }
}
