package com.godgear.mixin;

import com.godgear.GodGear;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Thrown damage: 10 (5 hearts) instead of 8. */
@Mixin(ThrownTrident.class)
public class ThrownTridentMixin {
    @ModifyConstant(method = "onHitEntity", constant = @Constant(floatValue = 8.0F))
    private float godgear$damage(float original, EntityHitResult hit) {
        return GodGear.isGod(((ThrownTrident) (Object) this).getWeaponItem(), "trident") ? 10.0F : original;
    }
}
