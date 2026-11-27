package org.mirror.relicgoety.mixin;

import com.Polarice3.Goety.utils.SEHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.mirror.relicgoety.AbsorptionRing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SEHelper.class, remap = false)
abstract class GoetySoulRewardMixin {
    @WrapOperation(method = "rawHandleKill", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/utils/SEHelper;increaseSouls(Lnet/minecraft/world/entity/player/Player;I)V"))
    private static void relicgoety$absorbBonus(Player recipient, int amount, Operation<Void> gain,
                                              LivingEntity killer, LivingEntity victim, int multiplier, DamageSource source) {
        if (recipient instanceof ServerPlayer player && killer == player && !(victim instanceof Player)) {
            AbsorptionRing.gainKillSouls(player, amount, gain);
        } else {
            gain.call(recipient, amount);
        }
    }
}
