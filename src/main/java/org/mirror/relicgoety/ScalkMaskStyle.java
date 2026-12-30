package org.mirror.relicgoety;

import it.hurts.octostudios.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

final class ScalkMaskStyle extends RelicStyle {
    private static final OctoColor TOP = new OctoColor(0xFF208B91);
    private static final OctoColor BOTTOM = new OctoColor(0xFF155062);
    private static final OctoColor BACKGROUND = new OctoColor(0xF0060F20);
    private static final List<OctoColor> NAME = List.of(
            new OctoColor(0xFFCBFFF1), new OctoColor(0xFF8BFFEF), new OctoColor(0xFF43F5E1),
            new OctoColor(0xFF24DCD9), new OctoColor(0xFF15BCCC));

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
