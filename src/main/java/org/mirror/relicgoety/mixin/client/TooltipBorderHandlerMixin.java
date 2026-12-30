package org.mirror.relicgoety.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import it.hurts.sskirillss.relics.api.events.utility.TooltipDisplayEvent;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import it.hurts.sskirillss.relics.client.tooltip.TooltipBorderHandler;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import org.mirror.relicgoety.MissingFrameStyle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TooltipBorderHandler.class, remap = false)
abstract class TooltipBorderHandlerMixin {
    private static final String GET_STYLE = "Lit/hurts/sskirillss/relics/init/RelicsRelicStyles;getStyle(Lnet/minecraft/world/item/Item;)Ljava/util/Optional;";

    @ModifyExpressionValue(method = "onTooltipDisplay", at = @At(value = "INVOKE", target = GET_STYLE))
    private static Optional<RelicStyle> relicgoety$frame(Optional<RelicStyle> style, TooltipDisplayEvent event) {
        return MissingFrameStyle.resolve(style, event.getStack());
    }

    @ModifyExpressionValue(method = "onTooltipColorEvent", at = @At(value = "INVOKE", target = GET_STYLE))
    private static Optional<RelicStyle> relicgoety$colors(Optional<RelicStyle> style, RenderTooltipEvent.Color event) {
        return MissingFrameStyle.resolve(style, event.getItemStack());
    }

    @ModifyExpressionValue(method = "onTooltipDisplay", at = @At(value = "INVOKE",
            target = "Lit/hurts/sskirillss/relics/client/style/base/RelicStyle;getTooltipStarTexture(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation relicgoety$star(ResourceLocation texture) {
        return MissingFrameStyle.resolveStar(texture);
    }
}
