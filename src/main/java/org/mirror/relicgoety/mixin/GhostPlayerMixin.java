package org.mirror.relicgoety.mixin;

import net.minecraft.world.entity.player.Player;
import org.mirror.relicgoety.GhostForm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
abstract class GhostPlayerMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;isSpectator()Z", ordinal = 0))
    private boolean relicgoety$phaseLikeSpectator(Player player) {
        return player.isSpectator() || GhostForm.active(player);
    }
}
