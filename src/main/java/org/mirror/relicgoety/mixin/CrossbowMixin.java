package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import org.mirror.relicgoety.FlamingQuiver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CrossbowItem.class)
abstract class CrossbowMixin {
    @Unique
    private static final ThreadLocal<Boolean> relicgoety$volley = new ThreadLocal<>();

    @WrapMethod(method = "performShooting")
    private static void relicgoety$beginVolley(Level level, LivingEntity shooter, InteractionHand hand,
            ItemStack weapon, float velocity, float accuracy, Operation<Void> original) {
        Boolean previous = relicgoety$volley.get();
        relicgoety$volley.remove();
        try {
            original.call(level, shooter, hand, weapon, velocity, accuracy);
        } finally {
            if (previous == null) relicgoety$volley.remove();
            else relicgoety$volley.set(previous);
        }
    }

    @WrapOperation(method = "shootProjectile", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean relicgoety$igniteShot(Level level, Entity projectile, Operation<Boolean> spawn) {
        boolean spawned = spawn.call(level, projectile);
        if (spawned && projectile instanceof AbstractArrow arrow && arrow.getOwner() instanceof ServerPlayer player) {
            if (relicgoety$volley.get() == null) relicgoety$volley.set(FlamingQuiver.spendShot(player, arrow, true));
            if (relicgoety$volley.get()) arrow.setSecondsOnFire(100);
        }
        return spawned;
    }
}
