package org.mirror.relicgoety.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.mirror.relicgoety.ScalkMaskView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class EcholocationMixin {
    @ModifyReturnValue(method = "shouldEntityAppearGlowing", at = @At("RETURN"))
    private boolean relicgoety$echolocation(boolean glowing, Entity entity) {
        return glowing || ScalkMaskView.outlined(entity);
    }
}
