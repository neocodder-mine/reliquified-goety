package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import org.mirror.relicgoety.FlamingQuiver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.Level;

@Mixin(BowItem.class)
abstract class ProjectileWeaponItemMixin {
    @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean relicgoety$igniteShot(Level level, Entity projectile, Operation<Boolean> spawn) {
        boolean spawned = spawn.call(level, projectile);
        if (spawned && projectile instanceof AbstractArrow arrow && arrow.getOwner() instanceof ServerPlayer player
                && FlamingQuiver.spendShot(player, arrow, false)) {
            arrow.setSecondsOnFire(100);
        }
        return spawned;
    }
}
