package org.mirror.relicgoety.mixin;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.mirror.relicgoety.SoulMending;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
abstract class ItemStackBreakMixin {
    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", remap = false, target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"), cancellable = true)
    private void relicgoety$repairBeforeBreaking(int damage, LivingEntity entity,
            Consumer<LivingEntity> onBreak, CallbackInfo callback) {
        if (entity instanceof ServerPlayer player && SoulMending.repair(player, (ItemStack) (Object) this)) {
            callback.cancel();
        }
    }
}
