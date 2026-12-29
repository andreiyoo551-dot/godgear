package com.godgear.mixin;

import com.godgear.GodGear;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Riptide spin damage: 10 (5 hearts) instead of 8. */
@Mixin(TridentItem.class)
public class TridentItemMixin {
    @ModifyConstant(method = "releaseUsing", constant = @Constant(floatValue = 8.0F))
    private float godgear$spinDamage(float original, ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        return GodGear.isGod(stack, "trident") ? 10.0F : original;
    }
}
