package dev.mcsplit.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;

@Mixin(value = LivingEntity.class, priority = 900)
public interface TrinketsCacheAccessor {
    @Accessor(value = "lastEquippedTrinkets", remap = false)
    Map<String, ItemStack> mcsplit$getTrinketsCache();
}
