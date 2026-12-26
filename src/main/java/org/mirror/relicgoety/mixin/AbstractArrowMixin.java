package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.mirror.relicgoety.FlamingQuiver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
abstract class AbstractArrowMixin {
    // Vanilla ignites the target before it calls hurt.
    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void relicgoety$checkFire(EntityHitResult hit, CallbackInfo ci,
            @Share("burning") LocalBooleanRef burning) {
        burning.set(hit.getEntity().isOnFire() && ((AbstractArrow) (Object) this).isOnFire());
    }

    @WrapOperation(method = "onHitEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean relicgoety$soulFlame(Entity target, DamageSource source, float damage, Operation<Boolean> hurt,
            @Share("burning") LocalBooleanRef burning) {
        boolean hit = hurt.call(target, source, damage);
        if (hit && burning.get() && target instanceof LivingEntity living) {
            FlamingQuiver.onBurningHit((AbstractArrow) (Object) this, living);
        }
        return hit;
    }
}
