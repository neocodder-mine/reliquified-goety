package org.mirror.relicgoety.mixin.client;

import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.general.widgets.DiscordWidget;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import org.mirror.relicgoety.ReliquifiedGoety;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DiscordWidget.class, remap = false)
abstract class DiscordWidgetMixin {
    @Shadow
    @Final
    private DescriptionScreen screen;

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void relicgoety$openDiscord(CallbackInfo callback) {
        if (BuiltInRegistries.ITEM.getKey(screen.getStack().getItem()).getNamespace()
                .equals(ReliquifiedGoety.MOD_ID)) {
            Util.getPlatform().openUri("https://discord.gg/v9sXaDhdB2");
            callback.cancel();
        }
    }
}
