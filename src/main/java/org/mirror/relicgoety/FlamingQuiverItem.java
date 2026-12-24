package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;

final class FlamingQuiverItem extends ResearchRelicItem {
    static final String COOLDOWN = "cooldown";
    static final String SHOTS = "shots";
    static final String CROSSBOW = "crossbow";
    static final String DOUBLE_SHOT = "double_shot";

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(SHOTS, 7, 8, 14));
    }

    @Override
    StatData createStatTemplate() {
        return stat(COOLDOWN, 17, 13, 10);
    }
}
