package org.mirror.relicgoety.mixin;

import com.Polarice3.Goety.utils.MiscCapHelper;
import net.minecraft.world.entity.LivingEntity;
import org.mirror.relicgoety.ProtectiveBelt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MiscCapHelper.class, remap = false)
abstract class GoetyBulwarkMixin {
    @Inject(method = "setShields", at = @At("HEAD"))
    private static void relicgoety$replaceShields(LivingEntity entity, int amount, CallbackInfo callback) {
        ProtectiveBelt.onShieldsReplaced(entity);
    }
}
