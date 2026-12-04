package dev.mcsplit;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

final class EquipmentTest {
    static boolean curios() { return FabricLoader.getInstance().isModLoaded("curiosfabric"); }
    static boolean accessories() { return FabricLoader.getInstance().isModLoaded("accessories"); }
    static ItemStack marked(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("MCSplit equipment persistence test"));
        return stack;
    }
    static void equip(ServerPlayerEntity player, Item functional, Item cosmetic) {
        if (curios()) {
            var handler = dev.arakiel.curiosfabric.api.CuriosApi.getCuriosInventory(player).orElseThrow();
            if (handler.getCurios().isEmpty()) handler.reset(); // The synthetic test player has no join handshake.
            var container = handler.getStacksHandler("mcsplit_test").orElseThrow();
            container.getStacks().setStackInSlot(0, marked(functional));
            container.getCosmeticStacks().setStackInSlot(0, marked(cosmetic));
            container.getRenders().set(0, false);
            if (accessories()) {
                var bridge = handler.getStacksHandler("accessories_mcsplit_test").orElseThrow();
                bridge.getStacks().setStackInSlot(0, marked(functional));
                bridge.getCosmeticStacks().setStackInSlot(0, marked(cosmetic));
                bridge.getRenders().set(0, false);
            }
            dev.arakiel.curiosfabric.common.event.CuriosFabricEventHandler.tick(player);
        } else if (accessories()) {
            var container = io.wispforest.accessories.api.AccessoriesCapability.get(player).getContainers().get("mcsplit_test");
            if (container == null) throw new AssertionError("Missing Accessories test slot");
            container.getAccessories().setStack(0, marked(functional));
            container.getCosmeticAccessories().setStack(0, marked(cosmetic));
            container.renderOptions().set(0, false);
            io.wispforest.accessories.impl.AccessoriesEventHandler.onLivingEntityTick(player);
        }
    }
    static void check(ServerPlayerEntity player, Item functional, Item cosmetic) {
        ItemStack real, visual;
        boolean render;
        if (curios()) {
            var c = dev.arakiel.curiosfabric.api.CuriosApi.getCuriosInventory(player).orElseThrow().getStacksHandler("mcsplit_test").orElseThrow();
            real = c.getStacks().getStackInSlot(0); visual = c.getCosmeticStacks().getStackInSlot(0); render = c.getRenders().get(0);
            if (accessories()) {
                var bridge = dev.arakiel.curiosfabric.api.CuriosApi.getCuriosInventory(player).orElseThrow().getStacksHandler("accessories_mcsplit_test").orElseThrow();
                checkStack(bridge.getStacks().getStackInSlot(0), functional);
                checkStack(bridge.getCosmeticStacks().getStackInSlot(0), cosmetic);
                if (functional != Items.AIR && bridge.getRenders().get(0)) throw new AssertionError("Bridged render flag lost");
            }
        } else if (accessories()) {
            var c = io.wispforest.accessories.api.AccessoriesCapability.get(player).getContainers().get("mcsplit_test");
            real = c.getAccessories().getStack(0); visual = c.getCosmeticAccessories().getStack(0); render = c.renderOptions().get(0);
        } else return;
        checkStack(real, functional); checkStack(visual, cosmetic);
        if (functional != Items.AIR && render) throw new AssertionError("Equipment render flag leaked between bodies");
    }
    static void checkStack(ItemStack stack, Item item) {
        if (item == Items.AIR) {
            if (!stack.isEmpty()) throw new AssertionError("Equipment leaked into an empty body: " + stack);
        } else {
            if (!stack.isOf(item) || stack.getCount() != 1 || !stack.contains(DataComponentTypes.CUSTOM_NAME))
                throw new AssertionError("Wrong equipment or lost item components: " + stack);
        }
    }
}
