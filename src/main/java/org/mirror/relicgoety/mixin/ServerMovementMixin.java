package org.mirror.relicgoety.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.mirror.relicgoety.SkyWalking;
import org.mirror.relicgoety.GhostForm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.Entity;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerMovementMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "noBlocksAround", at = @At("HEAD"), cancellable = true)
    private void relicgoety$allowSkyWalking(Entity entity, CallbackInfoReturnable<Boolean> result) {
        if (entity == player && (SkyWalking.active(player) || GhostForm.active(player))) {
            result.setReturnValue(false);
        }
    }
}
