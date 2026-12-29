package com.godgear.mixin;

import com.godgear.GodGear;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Holding the god trident counts as being wet, so riptide works anywhere. */
@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "isInWaterOrRain", at = @At("HEAD"), cancellable = true)
    private void godgear$alwaysWet(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player p
                && (GodGear.isGod(p.getMainHandItem(), "trident") || GodGear.isGod(p.getOffhandItem(), "trident"))) {
            cir.setReturnValue(true);
        }
    }
}
