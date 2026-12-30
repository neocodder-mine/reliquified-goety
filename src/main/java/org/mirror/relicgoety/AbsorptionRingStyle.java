package org.mirror.relicgoety;

import it.hurts.octostudios.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

final class AbsorptionRingStyle extends RelicStyle {
    private static final OctoColor TOP = new OctoColor(0xFFD69D42);
    private static final OctoColor BOTTOM = new OctoColor(0xFF926128);
    private static final OctoColor BACKGROUND = new OctoColor(0xF0090E20);
    private static final List<OctoColor> NAME = List.of(
            new OctoColor(0xFFFFF2AC), new OctoColor(0xFFFFEA95), new OctoColor(0xFFFFDA6D),
            new OctoColor(0xFFFFC258), new OctoColor(0xFFFFA840));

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

    @Override
    public List<OctoColor> getItemNameColors(LivingEntity entity, ItemStack stack) {
        return NAME;
    }
}
