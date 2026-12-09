package dev.mcsplit;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import top.theillusivec4.curios.common.slot.CosmeticStore;

final class CuriosTest {
    static void equip(ServerPlayerEntity player, Item cosmetic) {
        var store = CosmeticStore.get(player.getServer());
        store.setCosmetic(player.getUuid(), "mcsplit_test/equipment", 0, EquipmentTest.marked(cosmetic), 3);
        store.setRender(player.getUuid(), "mcsplit_test/equipment", 0, false, 3);
    }
    static void check(ServerPlayerEntity player, Item cosmetic) {
        var store = CosmeticStore.get(player.getServer());
        EquipmentTest.checkStack(store.cosmetics(player.getUuid(), "mcsplit_test/equipment", 3).get(0), cosmetic);
        if (cosmetic != Items.AIR && store.render(player.getUuid(), "mcsplit_test/equipment", 0, 3)) throw new AssertionError("Curios render flag lost");
    }
}
