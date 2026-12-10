package org.mirror.relicgoety.mixin;

import com.Polarice3.Goety.common.events.ModEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.mirror.relicgoety.ProtectiveBelt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ModEvents.class, remap = false)
abstract class GoetyBulwarkDamageMixin {
    @WrapOperation(method = "AttackEvent", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/utils/MiscCapHelper;decreaseShields(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void relicgoety$breakShield(LivingEntity entity, Operation<Void> original,
                                              LivingIncomingDamageEvent event) {
        original.call(entity);
        ProtectiveBelt.onShieldBroken(entity, event.getSource());
    }

    @ModifyExpressionValue(method = "AttackEvent", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;floor(D)I"))
    private static int relicgoety$reinforceShields(int extra, LivingIncomingDamageEvent event) {
        return ProtectiveBelt.extraShieldBreaks(event, extra);
    }
}
