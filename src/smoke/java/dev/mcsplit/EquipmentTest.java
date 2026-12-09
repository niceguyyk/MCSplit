package dev.mcsplit;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

final class EquipmentTest {
    static boolean curios() { return FabricLoader.getInstance().isModLoaded("curios"); }
    static boolean accessories() { return FabricLoader.getInstance().isModLoaded("accessories"); }
    static boolean trinkets() { return FabricLoader.getInstance().isModLoaded("trinkets") && !FabricLoader.getInstance().isModLoaded("tclayer"); }
    static void initialize() { if (trinkets()) TrinketsTest.initialize(); }
    static ItemStack marked(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.setCustomName(Text.literal("MCSplit equipment persistence test"));
        stack.getOrCreateNbt().putString("MCSplitMarker", "preserved");
        return stack;
    }
    static void equip(ServerPlayerEntity player, Item functional, Item cosmetic) {
        if (trinkets()) {
            var inventory = dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player).orElseThrow().getInventory().get("mcsplit_test").get("equipment");
            inventory.setStack(0, marked(functional));
            inventory.setStack(1, marked(cosmetic));
            dev.mcsplit.compat.TrinketsCompat.restore(player, dev.mcsplit.compat.TrinketsCompat.capture(player));
        }
        if (accessories()) {
            var container = io.wispforest.accessories.api.AccessoriesCapability.get(player).getContainers().get("mcsplit_test");
            if (container == null) throw new AssertionError("Missing Accessories test slot");
            container.getAccessories().setStack(0, marked(functional));
            container.getCosmeticAccessories().setStack(0, marked(cosmetic));
            container.renderOptions().set(0, false);
            io.wispforest.accessories.impl.AccessoriesEventHandler.onLivingEntityTick(player);
        }
        if (curios()) CuriosTest.equip(player, cosmetic);
    }
    static void check(ServerPlayerEntity player, Item functional, Item cosmetic) {
        if (trinkets()) {
            var inventory = dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player).orElseThrow().getInventory().get("mcsplit_test").get("equipment");
            checkStack(inventory.getStack(0), functional);
            checkStack(inventory.getStack(1), cosmetic);
            if (inventory.size() != (functional == Items.DIAMOND ? 3 : 2)) throw new AssertionError("Trinkets slot modifier leaked or missing");
            if (player.getMaxHealth() != (functional == Items.DIAMOND ? 24 : 20)) throw new AssertionError("Trinkets attribute leaked or missing");
        }
        if (accessories()) {
            var container = io.wispforest.accessories.api.AccessoriesCapability.get(player).getContainers().get("mcsplit_test");
            checkStack(container.getAccessories().getStack(0), functional);
            checkStack(container.getCosmeticAccessories().getStack(0), cosmetic);
            if (functional != Items.AIR && container.renderOptions().get(0)) throw new AssertionError("Equipment render flag leaked between bodies");
        }
        if (curios()) CuriosTest.check(player, cosmetic);
    }
    static void checkStack(ItemStack stack, Item item) {
        if (item == Items.AIR) {
            if (!stack.isEmpty()) throw new AssertionError("Equipment leaked into an empty body: " + stack);
        } else if (!stack.isOf(item) || stack.getCount() != 1 || !stack.hasCustomName() || !stack.hasNbt() || !stack.getNbt().getString("MCSplitMarker").equals("preserved")) {
            throw new AssertionError("Wrong equipment or lost item NBT: " + stack);
        }
    }
}
