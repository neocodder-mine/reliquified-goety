package org.mirror.relicgoety;

import it.hurts.octostudios.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

final class BootsOfSwiftnessStyle extends RelicStyle {
    private static final OctoColor TOP = new OctoColor(0xFF5288D9);
    private static final OctoColor BOTTOM = new OctoColor(0xFF3A66AD);
    private static final OctoColor BACKGROUND = new OctoColor(0xF00B1022);
    private static final List<OctoColor> NAME = List.of(
            new OctoColor(0xFFB7DCFF), new OctoColor(0xFFE6F9FF), new OctoColor(0xFFB6EAFF),
            new OctoColor(0xFF92D7FF), new OctoColor(0xFF79BAFF));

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
