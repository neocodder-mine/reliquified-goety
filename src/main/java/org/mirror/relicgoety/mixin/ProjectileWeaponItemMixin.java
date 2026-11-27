package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.mirror.relicgoety.FlamingQuiver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileWeaponItem.class)
abstract class ProjectileWeaponItemMixin {
    @WrapOperation(method = "shoot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean relicgoety$igniteShot(ServerLevel level, Entity projectile, Operation<Boolean> spawn,
            @Share("quiverChecked") LocalBooleanRef quiverChecked,
            @Share("quiverShot") LocalBooleanRef quiverShot) {
        boolean spawned = spawn.call(level, projectile);
        boolean crossbow = (Object) this instanceof CrossbowItem;
        if (spawned && (crossbow || (Object) this instanceof BowItem) && projectile instanceof AbstractArrow arrow
                && arrow.getOwner() instanceof ServerPlayer player) {
            if (!quiverChecked.get()) {
                quiverChecked.set(true);
                quiverShot.set(FlamingQuiver.spendShot(player, arrow, crossbow));
            }
            if (quiverShot.get()) {
                arrow.igniteForSeconds(100);
            }
        }
        return spawned;
    }
}
