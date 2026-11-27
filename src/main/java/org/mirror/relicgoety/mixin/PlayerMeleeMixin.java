package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.mirror.relicgoety.AbsorptionRing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class PlayerMeleeMixin {
    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean relicgoety$absorbOnMainHit(Entity target, DamageSource source, float damage, Operation<Boolean> hurt) {
        if ((Object) this instanceof ServerPlayer player && target instanceof LivingEntity living) {
            return AbsorptionRing.attack(player, living, source, damage, hurt);
        }
        return hurt.call(target, source, damage);
    }
}
