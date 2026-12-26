package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.mirror.relicgoety.GhostForm;
import org.mirror.relicgoety.SkyWalking;
import org.mirror.relicgoety.SwiftnessBoots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "canBeSeenByAnyone", at = @At("HEAD"), cancellable = true)
    private void relicgoety$hideGhostFromTargeting(
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof Player player && GhostForm.active(player)) {
            result.setReturnValue(false);
        }
    }

    @ModifyReturnValue(method = "getBlockSpeedFactor", at = @At("RETURN"))
    private float relicgoety$lightStep(float factor) {
        return (Object) this instanceof Player player ? SwiftnessBoots.speedFactor(player, factor) : factor;
    }

    @Shadow protected boolean jumping;

    @Inject(method = "travel", at = @At("HEAD"))
    private void relicgoety$tickSkyWalking(Vec3 input, CallbackInfo callback) {
        SkyWalking.tick((LivingEntity) (Object) this, jumping);
    }

    @Redirect(method = "handleRelativeFrictionAndCalculateMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
    private void relicgoety$moveOnAir(LivingEntity entity, MoverType type, Vec3 movement) {
        if (entity instanceof Player player && GhostForm.active(player)) {
            player.noPhysics = true;
            movement = GhostForm.movement(player, movement, jumping);
            player.setDeltaMovement(movement);
        } else if (SkyWalking.active(entity)) {
            movement = new Vec3(movement.x, SkyWalking.verticalSpeed(entity, movement.y), movement.z);
            entity.setDeltaMovement(movement);
            entity.resetFallDistance();
        } else if (SkyWalking.isSteppingOff(entity) && movement.y < 0
                && (movement.x != 0 || movement.z != 0)
                && !entity.level().getBlockCollisions(entity,
                        entity.getBoundingBox().move(movement.x, -1.0E-5, movement.z)).iterator().hasNext()) {
            // Preserve the ledge height on the tick before sky walking starts.
            movement = new Vec3(movement.x, 0, movement.z);
            entity.setDeltaMovement(movement);
        }
        entity.move(type, movement);
    }

    @Redirect(method = {"travel", "aiStep"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z",
            ordinal = 0), require = 2)
    private boolean relicgoety$hasSlowFalling(LivingEntity entity, Holder<MobEffect> effect) {
        return entity.hasEffect(effect) || (effect.equals(MobEffects.SLOW_FALLING) && SkyWalking.slowFalling(entity));
    }
}
