package org.mirror.relicgoety;

import it.hurts.octostudios.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class MissingFrameStyle extends RelicStyle {
    private static final String PATH = "textures/gui/tooltip/frame/wip/";
    private static final ResourceLocation FRAME = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, PATH + "frame.png");
    private static final ResourceLocation STAR = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, PATH + "star.png");
    private static final OctoColor TOP = new OctoColor(0xFFA61936);
    private static final OctoColor BOTTOM = new OctoColor(0xFF67132A);
    private static final OctoColor BACKGROUND = new OctoColor(0xF00D0313);
    private static final Optional<RelicStyle> WIP = Optional.of(new MissingFrameStyle());
    private static final Optional<RelicStyle> DEFAULT = Optional.of(new RelicStyle());
    private static final Map<ResourceLocation, Boolean> TEXTURES = new HashMap<>();

    private MissingFrameStyle() {}

    static void clearCache() {
        TEXTURES.clear();
    }

    private static boolean hasTexture(ResourceLocation id) {
        if (id == null) return false;

        var client = Minecraft.getInstance();
        if (client.getTextureManager().getTexture(id, null) instanceof DynamicTexture texture)
            return texture != MissingTextureAtlasSprite.getTexture();

        return TEXTURES.computeIfAbsent(id, path -> client.getResourceManager().getResource(path).isPresent());
    }

    public static Optional<RelicStyle> resolve(Optional<RelicStyle> style, ItemStack stack) {
        var player = Minecraft.getInstance().player;
        if (player == null) return style;

        if (style.isPresent() && hasTexture(style.get().getTooltipFrameTexture(player, stack)))
            return style;

        // A pack may provide the standard frame even if an addon's custom texture is missing.
        if (style.isEmpty() || style.get().getClass() != RelicStyle.class) {
            if (hasTexture(DEFAULT.get().getTooltipFrameTexture(player, stack))) return DEFAULT;
        }
        return WIP;
    }

    public static ResourceLocation resolveStar(ResourceLocation star) {
        return hasTexture(star) ? star : STAR;
    }

    @Override
    public ResourceLocation getTooltipFrameTexture(LivingEntity entity, ItemStack stack) {
        return FRAME;
    }

    @Override
    public ResourceLocation getTooltipStarTexture(LivingEntity entity, ItemStack stack) {
        return STAR;
    }

    @Override
    public OctoColor getTopTooltipBorderColor(LivingEntity entity, ItemStack stack) {
        return TOP;
    }

    @Override
    public OctoColor getBottomTooltipBorderColor(LivingEntity entity, ItemStack stack) {
        return BOTTOM;
    }

    @Override
    public OctoColor getTopTooltipBackgroundColor(LivingEntity entity, ItemStack stack) {
        return BACKGROUND;
    }

    @Override
    public OctoColor getBottomTooltipBackgroundColor(LivingEntity entity, ItemStack stack) {
        return BACKGROUND;
    }
}
