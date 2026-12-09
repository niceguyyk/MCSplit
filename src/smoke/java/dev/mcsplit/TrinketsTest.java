package dev.mcsplit;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;

final class TrinketsTest {
    static void initialize() {
        for (Item item : java.util.List.of(Items.EMERALD, Items.GOLD_INGOT, Items.IRON_INGOT)) dev.emi.trinkets.api.TrinketsApi.registerTrinket(item, new dev.emi.trinkets.api.Trinket() {});
        dev.emi.trinkets.api.TrinketsApi.registerTrinket(Items.DIAMOND, new dev.emi.trinkets.api.Trinket() {
            @Override public com.google.common.collect.Multimap<net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute>, net.minecraft.entity.attribute.EntityAttributeModifier> getModifiers(ItemStack stack, dev.emi.trinkets.api.SlotReference slot, net.minecraft.entity.LivingEntity entity, net.minecraft.util.Identifier id) {
                var result = com.google.common.collect.HashMultimap.<net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute>, net.minecraft.entity.attribute.EntityAttributeModifier>create();
                result.put(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH, new net.minecraft.entity.attribute.EntityAttributeModifier(id, 4, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE));
                dev.emi.trinkets.api.SlotAttributes.addSlotModifier(result, "mcsplit_test/equipment", id, 1, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE);
                return result;
            }
        });
    }
}
