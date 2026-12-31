package org.mirror.relicgoety.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.mirror.relicgoety.ScalkMaskView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
abstract class EchoSectionMixin {
    // Vanilla can skip a hidden section before it checks the entity outline.
    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;isSectionCompiled(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean relicgoety$echoSection(boolean compiled, @Local Entity entity) {
        return compiled || ScalkMaskView.outlined(entity);
    }
}
